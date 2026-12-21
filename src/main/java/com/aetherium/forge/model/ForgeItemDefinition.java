package com.aetherium.forge.model;

import java.util.Set;

public record ForgeItemDefinition(
        String id,
        String name,
        String material,
        String family,
        String rarity,
        double damage,
        double defense,
        Set<String> preferredClasses,
        String description
) {
    public ForgeItemDefinition {
        preferredClasses = Set.copyOf(preferredClasses);
    }
}
