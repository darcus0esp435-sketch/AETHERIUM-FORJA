package com.aetherium.forge.catalog;

import com.aetherium.forge.model.ForgeRecipe;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.*;

public final class RecipeCatalog {
    private final Map<String, ForgeRecipe> recipes = new LinkedHashMap<>();

    public void load(JavaPlugin plugin, ItemCatalog itemCatalog) {
        File file = new File(plugin.getDataFolder(), "recipes.yml");
        if (!file.exists()) plugin.saveResource("recipes.yml", false);
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection root = yaml.getConfigurationSection("recipes");
        recipes.clear();
        if (root == null) {
            plugin.getLogger().warning("recipes.yml no contiene la sección 'recipes'.");
            return;
        }

        for (String id : root.getKeys(false)) {
            ConfigurationSection section = root.getConfigurationSection(id);
            if (section == null) continue;
            String result = section.getString("result", "").toLowerCase(Locale.ROOT);
            if (itemCatalog.find(result).isEmpty()) {
                plugin.getLogger().warning("Receta '" + id + "' ignorada: resultado inexistente '" + result + "'.");
                continue;
            }
            ConfigurationSection ingredientsSection = section.getConfigurationSection("ingredients");
            if (ingredientsSection == null) {
                plugin.getLogger().warning("Receta '" + id + "' ignorada: no tiene ingredientes.");
                continue;
            }

            Map<Material, Integer> ingredients = new LinkedHashMap<>();
            boolean valid = true;
            for (String key : ingredientsSection.getKeys(false)) {
                Material material = Material.matchMaterial(key);
                int amount = ingredientsSection.getInt(key, 0);
                if (material == null || amount <= 0) {
                    plugin.getLogger().warning("Receta '" + id + "' contiene ingrediente inválido: " + key);
                    valid = false;
                    break;
                }
                ingredients.merge(material, amount, Integer::sum);
            }
            if (valid && !ingredients.isEmpty()) {
                recipes.put(id.toLowerCase(Locale.ROOT), new ForgeRecipe(id.toLowerCase(Locale.ROOT), result, ingredients));
            }
        }
        plugin.getLogger().info("Recetas de Forja cargadas: " + recipes.size() + ".");
    }

    public Optional<ForgeRecipe> find(String id) {
        return Optional.ofNullable(recipes.get(id.toLowerCase(Locale.ROOT)));
    }

    public Collection<ForgeRecipe> all() {
        return Collections.unmodifiableCollection(recipes.values());
    }
}
