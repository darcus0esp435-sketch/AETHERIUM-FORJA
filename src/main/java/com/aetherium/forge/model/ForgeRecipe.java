package com.aetherium.forge.model;

import org.bukkit.Material;

import java.util.Map;

public record ForgeRecipe(String id, String resultItemId, Map<Material, Integer> ingredients) {
    public ForgeRecipe {
        ingredients = Map.copyOf(ingredients);
    }
}
