package com.aetherium.forge.service;

import com.aetherium.forge.model.EquipmentLoadout;
import com.aetherium.forge.model.EquipmentSlot;
import com.aetherium.forge.model.ForgeItemDefinition;
import com.aetherium.forge.model.ItemProgressionState;

import java.util.Collections;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

/**
 * Backend-only loadout rules. Persistence and UI transport are deliberately separate concerns.
 */
public final class EquipmentStatsService {
    private final AffinityService affinityService;

    public EquipmentStatsService(AffinityService affinityService) {
        this.affinityService = affinityService;
    }

    public EquipResult equip(EquipmentLoadout current, EquipmentSlot slot,
                             ForgeItemDefinition item) {
        if (current == null || slot == null || item == null) {
            return new EquipResult(false, current, "Solicitud de equipamiento inválida.");
        }
        if (!slot.accepts(item.family())) {
            return new EquipResult(false, current,
                    "La familia " + item.family() + " no es compatible con " + slot + ".");
        }
        EnumMap<EquipmentSlot, ForgeItemDefinition> updated =
                new EnumMap<>(EquipmentSlot.class);
        updated.putAll(current.equipped());
        updated.put(slot, item);
        if ("DUAL_BLADE".equalsIgnoreCase(item.family())) {
            EquipmentSlot opposite = slot == EquipmentSlot.MAIN_HAND ? EquipmentSlot.OFF_HAND
                    : slot == EquipmentSlot.OFF_HAND ? EquipmentSlot.MAIN_HAND : null;
            if (opposite != null) {
                ForgeItemDefinition other = updated.get(opposite);
                if (other != null && other.id().equalsIgnoreCase(item.id())) updated.remove(opposite);
            }
        }
        return new EquipResult(true, new EquipmentLoadout(updated), "Objeto equipado.");
    }

    public EquipResult unequip(EquipmentLoadout current, EquipmentSlot slot) {
        if (current == null || slot == null) {
            return new EquipResult(false, current, "Solicitud de retirada inválida.");
        }
        EnumMap<EquipmentSlot, ForgeItemDefinition> updated =
                new EnumMap<>(EquipmentSlot.class);
        updated.putAll(current.equipped());
        updated.remove(slot);
        return new EquipResult(true, new EquipmentLoadout(updated), "Ranura liberada.");
    }

    public EquipmentStats calculate(EquipmentLoadout loadout, String playerClass) {
        return calculate(loadout, playerClass, Map.of(), new ItemProgressionService());
    }

    public EquipmentStats calculate(EquipmentLoadout loadout, String playerClass,
                                    Map<String, ItemProgressionState> progressions,
                                    ItemProgressionService progressionService) {
        Map<String, ItemProgressionState> actualProgressions = progressions == null
                ? Collections.emptyMap() : progressions;
        double baseDamage = 0;
        double baseDefense = 0;
        double adjustedDamage = 0;
        double adjustedDefense = 0;
        int equippedCount = 0;

        if (loadout != null) {
            for (Map.Entry<EquipmentSlot, ForgeItemDefinition> entry : loadout.equipped().entrySet()) {
                ForgeItemDefinition item = entry.getValue();
                if (item == null || !entry.getKey().accepts(item.family())) continue;
                equippedCount++;
                AffinityService.AffinityResult affinity = affinityService.evaluate(playerClass, item);
                baseDamage += item.damage();
                baseDefense += item.defense();
                ItemProgressionService.ProgressionStats progressed = progressionService.calculate(
                        item, actualProgressions.get(item.id()));
                adjustedDamage += progressed.damage() * affinity.damageMultiplier();
                adjustedDefense += progressed.defense() * affinity.defenseMultiplier();
            }
        }
        return new EquipmentStats(equippedCount, baseDamage, baseDefense,
                adjustedDamage, adjustedDefense);
    }

    public record EquipResult(boolean successful, EquipmentLoadout loadout, String message) { }

    public record EquipmentStats(int equippedCount, double baseDamage, double baseDefense,
                                 double adjustedDamage, double adjustedDefense) { }
}
