package com.aetherium.forge.model;

import java.util.Locale;

/** Limits and progression multipliers for the eight AETHERIUM rarity tiers. */
public enum ForgeRarity {
    COMMON(3, 0, 1.00),
    UNCOMMON(5, 1, 1.03),
    RARE(7, 2, 1.06),
    EPIC(10, 2, 1.10),
    LEGENDARY(12, 3, 1.15),
    MYTHIC(15, 3, 1.20),
    DIVINE(20, 4, 1.27),
    ANCESTRAL(25, 5, 1.35);

    private final int maxLevel;
    private final int enchantmentSlots;
    private final double statMultiplier;

    ForgeRarity(int maxLevel, int enchantmentSlots, double statMultiplier) {
        this.maxLevel = maxLevel;
        this.enchantmentSlots = enchantmentSlots;
        this.statMultiplier = statMultiplier;
    }

    public int maxLevel() { return maxLevel; }
    public int enchantmentSlots() { return enchantmentSlots; }
    public double statMultiplier() { return statMultiplier; }

    public static ForgeRarity from(String value) {
        if (value == null) return COMMON;
        try { return valueOf(value.toUpperCase(Locale.ROOT)); }
        catch (IllegalArgumentException ignored) { return COMMON; }
    }
}
