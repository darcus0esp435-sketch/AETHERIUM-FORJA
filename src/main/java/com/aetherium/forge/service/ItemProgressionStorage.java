package com.aetherium.forge.service;

import com.aetherium.forge.catalog.ItemCatalog;
import com.aetherium.forge.model.ForgeEnchantment;
import com.aetherium.forge.model.ForgeItemDefinition;
import com.aetherium.forge.model.ForgeRarity;
import com.aetherium.forge.model.ItemProgressionState;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/** Persists progression by player UUID and stable catalog item ID. */
public final class ItemProgressionStorage {
    private final JavaPlugin plugin;
    private final ItemCatalog catalog;
    private final File directory;

    public ItemProgressionStorage(JavaPlugin plugin, ItemCatalog catalog) {
        this.plugin = plugin;
        this.catalog = catalog;
        this.directory = new File(plugin.getDataFolder(), "item-progression");
    }

    public Map<String, ItemProgressionState> load(UUID playerId) {
        File file = fileFor(playerId);
        Map<String, ItemProgressionState> result = new LinkedHashMap<>();
        if (!file.isFile()) return result;
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection items = yaml.getConfigurationSection("items");
        if (items == null) return result;
        for (String id : items.getKeys(false)) {
            if (catalog.find(id).isEmpty()) {
                plugin.getLogger().warning("Progresión ignorada para objeto inexistente '" + id + "'.");
                continue;
            }
            ConfigurationSection section = items.getConfigurationSection(id);
            if (section == null) continue;
            EnumSet<ForgeEnchantment> enchantments = EnumSet.noneOf(ForgeEnchantment.class);
            for (String raw : section.getStringList("enchantments")) {
                try { enchantments.add(ForgeEnchantment.valueOf(raw)); }
                catch (IllegalArgumentException ignored) {
                    plugin.getLogger().warning("Encantamiento desconocido '" + raw + "' para " + id + ".");
                }
            }
            ForgeItemDefinition definition = catalog.find(id).orElseThrow();
            int level = Math.max(0, Math.min(ForgeRarity.from(definition.rarity()).maxLevel(),
                    section.getInt("level", 0)));
            int evolution = Math.max(0, Math.min(3, section.getInt("evolution", 0)));
            int enchantmentSlots = ForgeRarity.from(definition.rarity()).enchantmentSlots();
            while (enchantments.size() > enchantmentSlots) {
                enchantments.remove(enchantments.iterator().next());
            }
            result.put(id, new ItemProgressionState(level, evolution, enchantments));
        }
        return result;
    }

    public boolean save(UUID playerId, Map<String, ItemProgressionState> progressions) {
        if (!directory.exists() && !directory.mkdirs()) {
            plugin.getLogger().severe("No se pudo crear el directorio de progresión.");
            return false;
        }
        YamlConfiguration yaml = new YamlConfiguration();
        for (var entry : progressions.entrySet()) {
            if (catalog.find(entry.getKey()).isEmpty() || entry.getValue() == null) continue;
            String path = "items." + entry.getKey();
            yaml.set(path + ".level", entry.getValue().level());
            yaml.set(path + ".evolution", entry.getValue().evolutionStage());
            yaml.set(path + ".enchantments", entry.getValue().enchantments().stream()
                    .map(Enum::name).sorted().toList());
        }
        File target = fileFor(playerId);
        File temporary = new File(directory, playerId + ".yml.tmp");
        try {
            yaml.save(temporary);
            try {
                Files.move(temporary.toPath(), target.toPath(),
                        StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException atomicMoveUnsupported) {
                Files.move(temporary.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
            return true;
        } catch (IOException ex) {
            plugin.getLogger().severe("No se pudo guardar la progresión de " + playerId + ": " + ex.getMessage());
            try { Files.deleteIfExists(temporary.toPath()); } catch (IOException ignored) { }
            return false;
        }
    }

    private File fileFor(UUID playerId) {
        return new File(directory, playerId + ".yml");
    }
}
