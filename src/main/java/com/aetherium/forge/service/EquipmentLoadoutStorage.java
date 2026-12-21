package com.aetherium.forge.service;

import com.aetherium.forge.catalog.ItemCatalog;
import com.aetherium.forge.model.EquipmentLoadout;
import com.aetherium.forge.model.EquipmentSlot;
import com.aetherium.forge.model.ForgeItemDefinition;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.EnumMap;
import java.util.Locale;
import java.util.UUID;

/**
 * Stores logical equipment by player UUID. Only catalog IDs are persisted;
 * Bukkit ItemStacks and GUI state are intentionally not stored here.
 */
public final class EquipmentLoadoutStorage {
    private final JavaPlugin plugin;
    private final ItemCatalog catalog;
    private final File directory;

    public EquipmentLoadoutStorage(JavaPlugin plugin, ItemCatalog catalog) {
        this.plugin = plugin;
        this.catalog = catalog;
        this.directory = new File(plugin.getDataFolder(), "player-equipment");
    }

    public EquipmentLoadout load(UUID playerId) {
        if (playerId == null) throw new IllegalArgumentException("playerId no puede ser null");
        File file = fileFor(playerId);
        if (!file.isFile()) return EquipmentLoadout.empty();

        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection section = yaml.getConfigurationSection("equipment");
        if (section == null) return EquipmentLoadout.empty();

        EnumMap<EquipmentSlot, ForgeItemDefinition> equipped =
                new EnumMap<>(EquipmentSlot.class);
        for (String rawSlot : section.getKeys(false)) {
            final EquipmentSlot slot;
            try {
                slot = EquipmentSlot.valueOf(rawSlot.toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException ex) {
                plugin.getLogger().warning("Ranura ignorada en " + file.getName() + ": " + rawSlot);
                continue;
            }

            String itemId = section.getString(rawSlot);
            if (itemId == null || itemId.isBlank()) continue;
            catalog.find(itemId).ifPresentOrElse(
                    item -> {
                        if (slot.accepts(item.family())) equipped.put(slot, item);
                        else plugin.getLogger().warning("Objeto '" + itemId
                                + "' incompatible con " + slot + "; se omitió al cargar.");
                    },
                    () -> plugin.getLogger().warning("Objeto inexistente '" + itemId
                            + "' en " + file.getName() + "; se omitió al cargar.")
            );
        }
        return new EquipmentLoadout(equipped);
    }

    /**
     * Writes to a temporary file first, then replaces the player's file to reduce
     * the chance of leaving a truncated YAML file after an interrupted save.
     */
    public boolean save(UUID playerId, EquipmentLoadout loadout) {
        if (playerId == null || loadout == null) {
            throw new IllegalArgumentException("playerId y loadout son obligatorios");
        }
        if (!directory.exists() && !directory.mkdirs()) {
            plugin.getLogger().severe("No se pudo crear el directorio de equipamiento.");
            return false;
        }

        YamlConfiguration yaml = new YamlConfiguration();
        for (var entry : loadout.equipped().entrySet()) {
            EquipmentSlot slot = entry.getKey();
            ForgeItemDefinition item = entry.getValue();
            if (slot != null && item != null && slot.accepts(item.family())) {
                yaml.set("equipment." + slot.name(), item.id());
            }
        }

        File target = fileFor(playerId);
        File temporary = new File(directory, playerId + ".yml.tmp");
        try {
            yaml.save(temporary);
            try {
                Files.move(temporary.toPath(), target.toPath(),
                        StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException atomicMoveUnsupported) {
                Files.move(temporary.toPath(), target.toPath(),
                        StandardCopyOption.REPLACE_EXISTING);
            }
            return true;
        } catch (IOException ex) {
            plugin.getLogger().severe("No se pudo guardar el equipamiento de "
                    + playerId + ": " + ex.getMessage());
            try { Files.deleteIfExists(temporary.toPath()); } catch (IOException ignored) { }
            return false;
        }
    }

    public boolean delete(UUID playerId) {
        if (playerId == null) throw new IllegalArgumentException("playerId no puede ser null");
        File file = fileFor(playerId);
        return !file.exists() || file.delete();
    }

    private File fileFor(UUID playerId) {
        return new File(directory, playerId + ".yml");
    }
}
