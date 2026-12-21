package com.aetherium.forge.service;

import com.aetherium.forge.model.ForgeEnchantment;
import com.aetherium.forge.model.ForgeItemDefinition;
import com.aetherium.forge.model.ItemProgressionState;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ItemProgressionServiceTest {
    private final ItemProgressionService service = new ItemProgressionService();
    private final ForgeItemDefinition rareSword = new ForgeItemDefinition(
            "rare_sword", "Rare Sword", "DIAMOND_SWORD", "SWORD", "RARE",
            10.0, 2.0, Set.of("GUERRERO"), "Test");

    @Test
    void upgradeIncreasesLevelUntilRarityCap() {
        ItemProgressionState state = ItemProgressionState.fresh();
        for (int i = 0; i < 7; i++) {
            var result = service.upgrade(rareSword, state);
            assertTrue(result.successful());
            state = result.state();
        }
        assertEquals(7, state.level());
        assertFalse(service.upgrade(rareSword, state).successful());
    }

    @Test
    void enchantmentSlotsAreLimitedByRarityAndDuplicatesAreRejected() {
        var first = service.enchant(rareSword, ItemProgressionState.fresh(), ForgeEnchantment.RAZOR);
        assertTrue(first.successful());
        var duplicate = service.enchant(rareSword, first.state(), ForgeEnchantment.RAZOR);
        assertFalse(duplicate.successful());
        var second = service.enchant(rareSword, first.state(), ForgeEnchantment.WARDING);
        assertTrue(second.successful());
        assertFalse(service.enchant(rareSword, second.state(), ForgeEnchantment.ARCANE).successful());
    }

    @Test
    void evolutionRequiresMaximumLevelAndResetsLevelForNextCycle() {
        var premature = service.evolve(rareSword, ItemProgressionState.fresh());
        assertFalse(premature.successful());

        ItemProgressionState maxed = new ItemProgressionState(7, 0, Set.of());
        var evolved = service.evolve(rareSword, maxed);
        assertTrue(evolved.successful());
        assertEquals(1, evolved.state().evolutionStage());
        assertEquals(0, evolved.state().level());
    }

    @Test
    void rarityLevelAndEvolutionAndEnchantmentsAffectStats() {
        var state = new ItemProgressionState(2, 1, Set.of(ForgeEnchantment.RAZOR));
        var stats = service.calculate(rareSword, state);
        assertTrue(stats.damage() > rareSword.damage());
        assertTrue(stats.defense() > rareSword.defense());
    }
}
