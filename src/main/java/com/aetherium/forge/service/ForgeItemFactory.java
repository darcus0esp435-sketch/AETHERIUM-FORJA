package com.aetherium.forge.service;

import com.aetherium.forge.model.ForgeItemDefinition;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import java.util.ArrayList;
import java.util.List;

public final class ForgeItemFactory {
    private final NamespacedKey itemIdKey;
    private final NamespacedKey familyKey;
    private final NamespacedKey rarityKey;

    public ForgeItemFactory(JavaPlugin plugin) {
        itemIdKey = new NamespacedKey(plugin, "forge_item_id");
        familyKey = new NamespacedKey(plugin, "forge_family");
        rarityKey = new NamespacedKey(plugin, "forge_rarity");
    }

    public ItemStack create(ForgeItemDefinition definition) {
        Material material = Material.matchMaterial(definition.material());
        if (material == null) material = Material.PAPER;
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) return stack;
        meta.setDisplayName(color(definition.name()));
        List<String> lore = new ArrayList<>();
        lore.add(color("&8AETHERIUM • " + definition.rarity()));
        lore.add(color("&7Familia: &f" + definition.family()));
        lore.add(color("&cDaño base: &f" + definition.damage()));
        lore.add(color("&bDefensa base: &f" + definition.defense()));
        lore.add(color("&7Afinidad: &f" + (definition.preferredClasses().isEmpty()
                ? "Universal" : String.join(", ", definition.preferredClasses()))));
        if (!definition.description().isBlank()) {
            lore.add("");
            lore.add(color("&7" + definition.description()));
        }
        if (definition.recommendedLevel() > 0) lore.add(color("&7Nivel recomendado: &f" + definition.recommendedLevel()));
        for (String bonus : definition.bonuses()) lore.add(color("&6✦ &e" + bonus));
        meta.setLore(lore);
        if (!definition.itemModel().isBlank()) {
            NamespacedKey model = NamespacedKey.fromString(definition.itemModel());
            if (model != null) meta.setItemModel(model);
        }
        meta.getPersistentDataContainer().set(itemIdKey, PersistentDataType.STRING, definition.id());
        meta.getPersistentDataContainer().set(familyKey, PersistentDataType.STRING, definition.family());
        meta.getPersistentDataContainer().set(rarityKey, PersistentDataType.STRING, definition.rarity());

        // Modelos del resource pack AETHERIUM (Minecraft 1.21.4, custom_model_data clásico).
        if ("aegida_celestial".equalsIgnoreCase(definition.id())) {
            meta.setCustomModelData(14301);
        } else if ("devorasombras".equalsIgnoreCase(definition.id())) {
            meta.setCustomModelData(14302);
        }
        stack.setItemMeta(meta);
        return stack;
    }

    private String color(String input) {
        return ChatColor.translateAlternateColorCodes('&', input);
    }
}
