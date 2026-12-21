package com.aetherium.forge.model;

import java.util.Set;

/**
 * Logical equipment positions. These are backend data slots, not Bukkit inventory GUI slots.
 * AETHERIUM-VISUALS is responsible for presenting and editing the loadout.
 */
public enum EquipmentSlot {
    MAIN_HAND(Set.of("SWORD", "DAGGER", "AXE", "SPEAR", "SCYTHE", "HAMMER", "GREATSWORD",
            "STAFF", "WAND", "GRIMOIRE", "SCEPTER", "ORB", "KATANA", "KUNAI", "SHURIKEN",
            "TANTO", "KUSARIGAMA", "BOW", "CROSSBOW", "THROWING", "COMBAT_FAN", "DUAL_BLADE")),
    OFF_HAND(Set.of("SHIELD", "TALISMAN", "AMULET", "SEAL", "SCROLL", "RELIC", "ORB", "COMBAT_FAN", "DUAL_BLADE")),
    HEAD(Set.of("HELMET", "HEADGEAR")),
    CHEST(Set.of("CHESTPLATE", "ARMOR_CHEST")),
    LEGS(Set.of("LEGGINGS", "ARMOR_LEGS")),
    FEET(Set.of("BOOTS", "ARMOR_FEET")),
    ACCESSORY_1(Set.of("RING", "NECKLACE", "BRACELET", "TALISMAN", "AMULET", "SEAL", "SCROLL", "RELIC", "ARTIFACT")),
    ACCESSORY_2(Set.of("RING", "NECKLACE", "BRACELET", "TALISMAN", "AMULET", "SEAL", "SCROLL", "RELIC", "ARTIFACT")),
    ACCESSORY_3(Set.of("RING", "NECKLACE", "BRACELET", "TALISMAN", "AMULET", "SEAL", "SCROLL", "RELIC", "ARTIFACT")),
    ACCESSORY_4(Set.of("RING", "NECKLACE", "BRACELET", "TALISMAN", "AMULET", "SEAL", "SCROLL", "RELIC", "ARTIFACT"));

    private final Set<String> acceptedFamilies;

    EquipmentSlot(Set<String> acceptedFamilies) {
        this.acceptedFamilies = Set.copyOf(acceptedFamilies);
    }

    public boolean accepts(String family) {
        return family != null && acceptedFamilies.contains(family.toUpperCase());
    }

    public Set<String> acceptedFamilies() {
        return acceptedFamilies;
    }
}
