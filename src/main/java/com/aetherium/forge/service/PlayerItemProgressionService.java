package com.aetherium.forge.service;

import com.aetherium.forge.catalog.ItemCatalog;
import com.aetherium.forge.model.ForgeEnchantment;
import com.aetherium.forge.model.ForgeItemDefinition;
import com.aetherium.forge.model.ItemProgressionState;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Map;
import java.util.UUID;
import java.util.Collections;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;

/** Applies progression costs and keeps per-player item progression in sync with disk. */
public final class PlayerItemProgressionService {
    private final ItemCatalog catalog;
    private final ItemProgressionStorage storage;
    private final ItemProgressionService rules;
    private final Map<UUID, Map<String, ItemProgressionState>> loaded = new ConcurrentHashMap<>();

    public PlayerItemProgressionService(ItemCatalog catalog, ItemProgressionStorage storage,
                                        ItemProgressionService rules) {
        this.catalog = catalog;
        this.storage = storage;
        this.rules = rules;
    }

    public ItemProgressionState get(UUID playerId, String itemId) {
        return playerProgress(playerId).getOrDefault(itemId.toLowerCase(Locale.ROOT), ItemProgressionState.fresh());
    }

    public Map<String, ItemProgressionState> getAll(UUID playerId) {
        return Collections.unmodifiableMap(playerProgress(playerId));
    }

    public ItemProgressionService.ProgressionResult upgrade(Player player, String itemId) {
        ForgeItemDefinition item = findItem(itemId);
        if (item == null) return fail(null, "Objeto inexistente.");
        Map<String, ItemProgressionState> progress = playerProgress(player.getUniqueId());
        ItemProgressionState current = progress.getOrDefault(item.id(), ItemProgressionState.fresh());
        var result = rules.upgrade(item, current);
        if (!result.successful()) return result;
        int cost = current.level() + 1;
        if (!consume(player, Material.AMETHYST_SHARD, cost)) {
            return fail(current, "Necesitás " + cost + " fragmentos de amatista para mejorar.");
        }
        progress.put(item.id(), result.state());
        save(player.getUniqueId());
        return result;
    }

    public ItemProgressionService.ProgressionResult enchant(Player player, String itemId,
                                                              ForgeEnchantment enchantment) {
        ForgeItemDefinition item = findItem(itemId);
        if (item == null) return fail(null, "Objeto inexistente.");
        Map<String, ItemProgressionState> progress = playerProgress(player.getUniqueId());
        ItemProgressionState current = progress.getOrDefault(item.id(), ItemProgressionState.fresh());
        var result = rules.enchant(item, current, enchantment);
        if (!result.successful()) return result;
        if (!consume(player, Material.LAPIS_LAZULI, 3)) {
            return fail(current, "Necesitás 3 lapislázulis para encantar.");
        }
        progress.put(item.id(), result.state());
        save(player.getUniqueId());
        return result;
    }

    public ItemProgressionService.ProgressionResult evolve(Player player, String itemId) {
        ForgeItemDefinition item = findItem(itemId);
        if (item == null) return fail(null, "Objeto inexistente.");
        Map<String, ItemProgressionState> progress = playerProgress(player.getUniqueId());
        ItemProgressionState current = progress.getOrDefault(item.id(), ItemProgressionState.fresh());
        var result = rules.evolve(item, current);
        if (!result.successful()) return result;
        if (!player.getInventory().containsAtLeast(new ItemStack(Material.NETHER_STAR), 1)
                || !player.getInventory().containsAtLeast(new ItemStack(Material.DIAMOND), 8)) {
            return fail(current, "Necesitás 1 estrella del Nether y 8 diamantes para evolucionar.");
        }
        consume(player, Material.NETHER_STAR, 1);
        consume(player, Material.DIAMOND, 8);
        progress.put(item.id(), result.state());
        save(player.getUniqueId());
        return result;
    }

    public void load(UUID playerId) {
        loaded.computeIfAbsent(playerId, storage::load);
    }

    public boolean save(UUID playerId) {
        Map<String, ItemProgressionState> progress = loaded.get(playerId);
        return progress != null && storage.save(playerId, progress);
    }

    public void unload(UUID playerId) {
        if (loaded.containsKey(playerId) && save(playerId)) loaded.remove(playerId);
    }

    public void saveAll() {
        for (UUID playerId : loaded.keySet()) save(playerId);
    }

    private Map<String, ItemProgressionState> playerProgress(UUID playerId) {
        return loaded.computeIfAbsent(playerId, storage::load);
    }

    private ForgeItemDefinition findItem(String itemId) {
        if (itemId == null) return null;
        return catalog.find(itemId).orElse(null);
    }

    private boolean consume(Player player, Material material, int amount) {
        if (!player.getInventory().containsAtLeast(new ItemStack(material), amount)) return false;
        player.getInventory().removeItem(new ItemStack(material, amount));
        return true;
    }

    private ItemProgressionService.ProgressionResult fail(ItemProgressionState state, String message) {
        return new ItemProgressionService.ProgressionResult(false, state, message);
    }
}
