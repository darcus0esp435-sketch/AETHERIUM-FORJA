package com.aetherium.forge.model;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

public record EquipmentLoadout(Map<EquipmentSlot, ForgeItemDefinition> equipped) {
    public EquipmentLoadout {
        EnumMap<EquipmentSlot, ForgeItemDefinition> copy = new EnumMap<>(EquipmentSlot.class);
        if (equipped != null) copy.putAll(equipped);
        equipped = Collections.unmodifiableMap(copy);
    }

    public static EquipmentLoadout empty() {
        return new EquipmentLoadout(Map.of());
    }
}
