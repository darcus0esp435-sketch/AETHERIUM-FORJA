package com.aetherium.forge.service;

import com.aetherium.forge.model.ForgeItemDefinition;
import org.junit.jupiter.api.Test;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.assertEquals;

class AffinityServiceTest {
    private final AffinityService service = new AffinityService();
    private final ForgeItemDefinition sword = new ForgeItemDefinition(
            "katana", "Katana", "DIAMOND_SWORD", "KATANA", "EPIC",
            8.0, 0.0, Set.of("NINJA", "SAMURAI"), "Test item");

    @Test
    void specialistGetsSmallDamageBonus() {
        var result = service.evaluate("NINJA", sword);
        assertEquals(AffinityService.Affinity.SPECIALIST, result.affinity());
        assertEquals(1.05, result.damageMultiplier(), 0.0001);
    }

    @Test
    void otherClassesCanStillUseTheItemWithOnlySmallPenalty() {
        var result = service.evaluate("MAGO", sword);
        assertEquals(AffinityService.Affinity.OFF_AFFINITY, result.affinity());
        assertEquals(0.97, result.damageMultiplier(), 0.0001);
        assertEquals(1.0, result.defenseMultiplier(), 0.0001);
    }

    @Test
    void missingClassDoesNotApplyPenalty() {
        var result = service.evaluate(null, sword);
        assertEquals(AffinityService.Affinity.NEUTRAL, result.affinity());
        assertEquals(1.0, result.damageMultiplier(), 0.0001);
    }
}
