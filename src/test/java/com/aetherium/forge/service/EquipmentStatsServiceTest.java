package com.aetherium.forge.service;

import com.aetherium.forge.model.EquipmentLoadout;
import com.aetherium.forge.model.EquipmentSlot;
import com.aetherium.forge.model.ForgeItemDefinition;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class EquipmentStatsServiceTest {
    private final EquipmentStatsService service =
            new EquipmentStatsService(new AffinityService());

    private final ForgeItemDefinition katana = new ForgeItemDefinition(
            "katana", "Katana", "DIAMOND_SWORD", "KATANA", "EPIC",
            8.0, 0.0, Set.of("NINJA"), "Test");
    private final ForgeItemDefinition shield = new ForgeItemDefinition(
            "shield", "Shield", "SHIELD", "SHIELD", "RARE",
            1.0, 4.0, Set.of("PALADIN"), "Test");

    @Test
    void acceptsAnyClassAndAppliesOnlySmallAffinityAdjustment() {
        var equipped = service.equip(EquipmentLoadout.empty(), EquipmentSlot.MAIN_HAND, katana);
        assertTrue(equipped.successful());

        var stats = service.calculate(equipped.loadout(), "MAGO");
        assertEquals(8.0, stats.baseDamage(), 0.0001);
        assertEquals(8.536, stats.adjustedDamage(), 0.0001); // EPIC 1.10 × fuera de afinidad 0.97
        assertEquals(1, stats.equippedCount());
    }

    @Test
    void slotRejectsIncompatibleFamilyWithoutChangingLoadout() {
        var result = service.equip(EquipmentLoadout.empty(), EquipmentSlot.HEAD, katana);
        assertFalse(result.successful());
        assertTrue(result.loadout().equipped().isEmpty());
    }

    @Test
    void defenseIsNotPenalizedOutsideAffinity() {
        var loadout = new EquipmentLoadout(Map.of(EquipmentSlot.OFF_HAND, shield));
        var stats = service.calculate(loadout, "MAGO");
        assertEquals(4.0, stats.baseDefense(), 0.0001);
        assertEquals(4.24, stats.adjustedDefense(), 0.0001); // RARE 1.06; sin penalización de afinidad
    }

    @Test
    void unequipReturnsNewLoadout() {
        var initial = new EquipmentLoadout(Map.of(EquipmentSlot.MAIN_HAND, katana));
        var result = service.unequip(initial, EquipmentSlot.MAIN_HAND);
        assertTrue(result.successful());
        assertTrue(result.loadout().equipped().isEmpty());
        assertEquals(1, initial.equipped().size());
    }
}
