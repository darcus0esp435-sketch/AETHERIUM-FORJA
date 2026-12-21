package com.aetherium.forge.model;

import java.util.List;
import java.util.Set;

public record ForgeItemDefinition(
        String id,
        String name,
        String material,
        String family,
        String rarity,
        double damage,
        double defense,
        Set<String> preferredClasses, String description, String itemModel, int recommendedLevel, List<String> bonuses
) {
    public ForgeItemDefinition {
        preferredClasses = Set.copyOf(preferredClasses);
        itemModel = itemModel == null ? "" : itemModel;
        recommendedLevel = Math.max(0, recommendedLevel);
        bonuses = bonuses == null ? List.of() : List.copyOf(bonuses);
    }
    public ForgeItemDefinition(String id, String name, String material, String family, String rarity,
                               double damage, double defense, Set<String> preferredClasses, String description) {
        this(id, name, material, family, rarity, damage, defense, preferredClasses, description, "", 0, List.of());
    }
}
