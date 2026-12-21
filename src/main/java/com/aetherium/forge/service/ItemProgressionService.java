package com.aetherium.forge.service;

import com.aetherium.forge.model.ForgeEnchantment;
import com.aetherium.forge.model.ForgeItemDefinition;
import com.aetherium.forge.model.ForgeRarity;
import com.aetherium.forge.model.ItemProgressionState;

import java.util.EnumSet;
import java.util.Set;

/** Pure rules for upgrades, custom enchantments, evolution and resulting stat bonuses. */
public final class ItemProgressionService {
    public ProgressionResult upgrade(ForgeItemDefinition item, ItemProgressionState state) {
        if (item == null || state == null) return fail(state, "Objeto o progreso inválido.");
        ForgeRarity rarity = ForgeRarity.from(item.rarity());
        if (state.level() >= rarity.maxLevel()) {
            return fail(state, "El objeto alcanzó el nivel máximo de su rareza (" + rarity.maxLevel() + ").");
        }
        return success(new ItemProgressionState(state.level() + 1, state.evolutionStage(),
                state.enchantments()), "Mejora aplicada: +" + (state.level() + 1) + ".");
    }

    public ProgressionResult enchant(ForgeItemDefinition item, ItemProgressionState state,
                                     ForgeEnchantment enchantment) {
        if (item == null || state == null || enchantment == null) {
            return fail(state, "Encantamiento inválido.");
        }
        int slots = ForgeRarity.from(item.rarity()).enchantmentSlots();
        if (slots == 0) return fail(state, "La rareza " + item.rarity() + " no admite encantamientos.");
        if (state.enchantments().contains(enchantment)) return fail(state, "Ese encantamiento ya está aplicado.");
        if (state.enchantments().size() >= slots) return fail(state, "El objeto no tiene ranuras de encantamiento libres.");
        EnumSet<ForgeEnchantment> updated = state.enchantments().isEmpty()
                ? EnumSet.noneOf(ForgeEnchantment.class) : EnumSet.copyOf(state.enchantments());
        updated.add(enchantment);
        return success(new ItemProgressionState(state.level(), state.evolutionStage(), updated),
                "Encantamiento aplicado: " + enchantment.name() + ".");
    }

    public ProgressionResult evolve(ForgeItemDefinition item, ItemProgressionState state) {
        if (item == null || state == null) return fail(state, "Objeto o progreso inválido.");
        ForgeRarity rarity = ForgeRarity.from(item.rarity());
        if (rarity.ordinal() < ForgeRarity.RARE.ordinal()) {
            return fail(state, "La evolución requiere rareza RARE o superior.");
        }
        if (state.level() < rarity.maxLevel()) {
            return fail(state, "Necesitás llevar el objeto al nivel máximo (" + rarity.maxLevel() + ") antes de evolucionarlo.");
        }
        if (state.evolutionStage() >= 3) return fail(state, "El objeto ya alcanzó su evolución máxima.");
        return success(new ItemProgressionState(0, state.evolutionStage() + 1,
                state.enchantments()), "Evolución completada: etapa " + (state.evolutionStage() + 1) + ".");
    }

    public ProgressionStats calculate(ForgeItemDefinition item, ItemProgressionState state) {
        if (item == null) return new ProgressionStats(0, 0, 1);
        ItemProgressionState actual = state == null ? ItemProgressionState.fresh() : state;
        ForgeRarity rarity = ForgeRarity.from(item.rarity());
        double damageBonus = 0;
        double defenseBonus = 0;
        for (ForgeEnchantment enchantment : actual.enchantments()) {
            damageBonus += enchantment.damageBonus();
            defenseBonus += enchantment.defenseBonus();
        }
        double damageMultiplier = rarity.statMultiplier()
                * (1.0 + actual.level() * 0.02 + actual.evolutionStage() * 0.10)
                * (1.0 + damageBonus);
        double defenseMultiplier = rarity.statMultiplier()
                * (1.0 + actual.level() * 0.01 + actual.evolutionStage() * 0.08)
                * (1.0 + defenseBonus);
        return new ProgressionStats(item.damage() * damageMultiplier,
                item.defense() * defenseMultiplier, damageMultiplier);
    }

    private ProgressionResult success(ItemProgressionState state, String message) {
        return new ProgressionResult(true, state, message);
    }

    private ProgressionResult fail(ItemProgressionState state, String message) {
        return new ProgressionResult(false, state, message);
    }

    public record ProgressionResult(boolean successful, ItemProgressionState state, String message) { }
    public record ProgressionStats(double damage, double defense, double damageMultiplier) { }
}
