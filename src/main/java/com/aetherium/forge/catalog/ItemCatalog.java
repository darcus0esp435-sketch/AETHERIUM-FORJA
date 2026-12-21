package com.aetherium.forge.catalog;

import com.aetherium.forge.model.ForgeItemDefinition;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.*;

public final class ItemCatalog {
    private final Map<String, ForgeItemDefinition> items = new LinkedHashMap<>();

    public void load(JavaPlugin plugin) {
        File file = new File(plugin.getDataFolder(), "items.yml");
        if (!file.exists()) plugin.saveResource("items.yml", false);
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection section = yaml.getConfigurationSection("items");
        if (section == null) {
            plugin.getLogger().warning("items.yml no contiene la sección 'items'.");
            return;
        }

        items.clear();
        for (String id : section.getKeys(false)) {
            ConfigurationSection item = section.getConfigurationSection(id);
            if (item == null) continue;
            String materialName = item.getString("material", "PAPER").toUpperCase(Locale.ROOT);
            if (Material.matchMaterial(materialName) == null) {
                plugin.getLogger().warning("Material inválido para '" + id + "': " + materialName);
                continue;
            }
            Set<String> preferred = new LinkedHashSet<>();
            for (String value : item.getStringList("preferred-classes")) {
                if (value != null && !value.isBlank()) preferred.add(value.toUpperCase(Locale.ROOT));
            }
            items.put(id.toLowerCase(Locale.ROOT), new ForgeItemDefinition(
                    id.toLowerCase(Locale.ROOT), item.getString("name", id), materialName,
                    item.getString("family", "MISC").toUpperCase(Locale.ROOT),
                    item.getString("rarity", "COMMON").toUpperCase(Locale.ROOT),
                    Math.max(0, item.getDouble("damage", 0)), Math.max(0, item.getDouble("defense", 0)),
                    preferred, item.getString("description", "")
            ));
        }
        plugin.getLogger().info("Catálogo de Forja cargado: " + items.size() + " objetos.");
    }

    public Optional<ForgeItemDefinition> find(String id) {
        return Optional.ofNullable(items.get(id.toLowerCase(Locale.ROOT)));
    }

    public Collection<ForgeItemDefinition> all() {
        return Collections.unmodifiableCollection(items.values());
    }
}
