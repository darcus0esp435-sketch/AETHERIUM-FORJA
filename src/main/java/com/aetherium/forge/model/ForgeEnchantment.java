package com.aetherium.forge.model;

/** Custom Forge enchantments are backend modifiers, independent from vanilla item lore/GUI. */
public enum ForgeEnchantment {
    RAZOR(0.04, 0.0, "Aumenta el daño un 4%."),
    DESTRUCTION(0.08, 0.0, "Aumenta el daño un 8%."),
    WARDING(0.0, 0.05, "Aumenta la defensa un 5%."),
    FORTITUDE(0.0, 0.10, "Aumenta la defensa un 10%."),
    ARCANE(0.03, 0.03, "Aumenta daño y defensa un 3%.");

    private final double damageBonus;
    private final double defenseBonus;
    private final String description;

    ForgeEnchantment(double damageBonus, double defenseBonus, String description) {
        this.damageBonus = damageBonus;
        this.defenseBonus = defenseBonus;
        this.description = description;
    }

    public double damageBonus() { return damageBonus; }
    public double defenseBonus() { return defenseBonus; }
    public String description() { return description; }
}
