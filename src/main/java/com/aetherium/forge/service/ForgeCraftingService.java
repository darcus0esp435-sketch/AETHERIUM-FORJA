package com.aetherium.forge.service;

import com.aetherium.forge.catalog.ItemCatalog;
import com.aetherium.forge.model.ForgeItemDefinition;
import com.aetherium.forge.model.ForgeRecipe;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Map;
import java.util.Optional;

public final class ForgeCraftingService {
    private final ItemCatalog items;
    private final ForgeItemFactory itemFactory;

    public ForgeCraftingService(ItemCatalog items, ForgeItemFactory itemFactory) {
        this.items = items;
        this.itemFactory = itemFactory;
    }

    public CraftResult craft(Player player, ForgeRecipe recipe) {
        if (player == null || recipe == null) return CraftResult.failure(Status.INVALID_REQUEST, "Solicitud inválida.");

        Optional<ForgeItemDefinition> definition = items.find(recipe.resultItemId());
        if (definition.isEmpty()) return CraftResult.failure(Status.INVALID_RECIPE, "El objeto resultante no existe.");

        for (Map.Entry<Material, Integer> ingredient : recipe.ingredients().entrySet()) {
            int available = count(player, ingredient.getKey());
            if (available < ingredient.getValue()) {
                return CraftResult.failure(Status.MISSING_MATERIALS,
                        "Faltan " + (ingredient.getValue() - available) + " unidades de " + ingredient.getKey() + ".");
            }
        }

        // La validación completa ocurre antes de retirar cualquier material.
        for (Map.Entry<Material, Integer> ingredient : recipe.ingredients().entrySet()) {
            remove(player, ingredient.getKey(), ingredient.getValue());
        }

        ItemStack result = itemFactory.create(definition.get());
        Map<Integer, ItemStack> overflow = player.getInventory().addItem(result);
        overflow.values().forEach(leftover ->
                player.getWorld().dropItemNaturally(player.getLocation(), leftover));

        return CraftResult.success(definition.get().id(), "Fabricación completada.");
    }

    private int count(Player player, Material material) {
        int total = 0;
        for (ItemStack stack : player.getInventory().getStorageContents()) {
            if (stack != null && stack.getType() == material) total += stack.getAmount();
        }
        return total;
    }

    private void remove(Player player, Material material, int amount) {
        int remaining = amount;
        for (ItemStack stack : player.getInventory().getStorageContents()) {
            if (stack == null || stack.getType() != material || remaining <= 0) continue;
            int taken = Math.min(stack.getAmount(), remaining);
            stack.setAmount(stack.getAmount() - taken);
            remaining -= taken;
            if (stack.getAmount() <= 0) stack.setAmount(0);
        }
    }

    public enum Status { SUCCESS, INVALID_REQUEST, INVALID_RECIPE, MISSING_MATERIALS }

    public record CraftResult(Status status, String itemId, String message) {
        public boolean successful() { return status == Status.SUCCESS; }
        public static CraftResult success(String itemId, String message) {
            return new CraftResult(Status.SUCCESS, itemId, message);
        }
        public static CraftResult failure(Status status, String message) {
            return new CraftResult(status, null, message);
        }
    }
}
