package com.aetherium.forge.service;

import com.aetherium.forge.model.EquipmentLoadout;
import com.aetherium.forge.model.EquipmentSlot;
import com.aetherium.forge.model.ForgeItemDefinition;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Runtime owner of each player's logical loadout.
 * Loads on join, saves on quit, and exposes backend operations for future API consumers.
 */
public final class PlayerEquipmentService implements Listener {
    private final EquipmentLoadoutStorage storage;
    private final EquipmentStatsService statsService;
    private final PlayerItemProgressionService progressionService;
    private final Map<UUID, EquipmentLoadout> loaded = new ConcurrentHashMap<>();

    public PlayerEquipmentService(EquipmentLoadoutStorage storage,
                                  EquipmentStatsService statsService,
                                  PlayerItemProgressionService progressionService) {
        this.storage = storage;
        this.statsService = statsService;
        this.progressionService = progressionService;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        load(event.getPlayer().getUniqueId());
        progressionService.load(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        unload(event.getPlayer().getUniqueId());
        progressionService.unload(event.getPlayer().getUniqueId());
    }

    public EquipmentLoadout load(UUID playerId) {
        return loaded.computeIfAbsent(playerId, storage::load);
    }

    public EquipmentLoadout get(UUID playerId) {
        return load(playerId);
    }

    public EquipmentStatsService.EquipResult equip(UUID playerId, EquipmentSlot slot,
                                                    ForgeItemDefinition item) {
        EquipmentStatsService.EquipResult result =
                statsService.equip(load(playerId), slot, item);
        if (result.successful()) loaded.put(playerId, result.loadout());
        return result;
    }

    public EquipmentStatsService.EquipResult unequip(UUID playerId, EquipmentSlot slot) {
        EquipmentStatsService.EquipResult result =
                statsService.unequip(load(playerId), slot);
        if (result.successful()) loaded.put(playerId, result.loadout());
        return result;
    }

    public boolean save(UUID playerId) {
        EquipmentLoadout loadout = loaded.get(playerId);
        return loadout != null && storage.save(playerId, loadout);
    }

    public void unload(UUID playerId) {
        if (loaded.containsKey(playerId) && save(playerId)) {
            loaded.remove(playerId);
        }
    }

    public void saveAll() {
        for (UUID playerId : loaded.keySet()) save(playerId);
        progressionService.saveAll();
    }

    public boolean isLoaded(UUID playerId) {
        return loaded.containsKey(playerId);
    }
}
