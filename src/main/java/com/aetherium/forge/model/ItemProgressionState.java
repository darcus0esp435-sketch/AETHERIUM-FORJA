package com.aetherium.forge.model;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/** Persistent progression attached to a catalog item ID owned by one player. */
public record ItemProgressionState(int level, int evolutionStage, Set<ForgeEnchantment> enchantments) {
    public ItemProgressionState {
        if (level < 0 || evolutionStage < 0) throw new IllegalArgumentException("Progresión negativa");
        EnumSet<ForgeEnchantment> copy = enchantments == null || enchantments.isEmpty()
                ? EnumSet.noneOf(ForgeEnchantment.class) : EnumSet.copyOf(enchantments);
        enchantments = Collections.unmodifiableSet(copy);
    }

    public static ItemProgressionState fresh() {
        return new ItemProgressionState(0, 0, Set.of());
    }
}
