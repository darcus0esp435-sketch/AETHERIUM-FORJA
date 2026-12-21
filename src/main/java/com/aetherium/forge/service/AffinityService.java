package com.aetherium.forge.service;

import com.aetherium.forge.model.ForgeItemDefinition;
import java.util.Locale;

public final class AffinityService {
    public static final double SPECIALIST_BONUS = 1.05;
    public static final double OFF_AFFINITY_FACTOR = 0.97;

    public AffinityResult evaluate(String playerClass, ForgeItemDefinition item) {
        if (playerClass == null || playerClass.isBlank() || item.preferredClasses().isEmpty()) {
            return new AffinityResult(Affinity.NEUTRAL, 1.0, 1.0);
        }
        boolean specialist = item.preferredClasses().contains(playerClass.toUpperCase(Locale.ROOT));
        return specialist
                ? new AffinityResult(Affinity.SPECIALIST, SPECIALIST_BONUS, 1.0)
                : new AffinityResult(Affinity.OFF_AFFINITY, OFF_AFFINITY_FACTOR, 1.0);
    }

    public enum Affinity { SPECIALIST, NEUTRAL, OFF_AFFINITY }
    public record AffinityResult(Affinity affinity, double damageMultiplier, double defenseMultiplier) { }
}
