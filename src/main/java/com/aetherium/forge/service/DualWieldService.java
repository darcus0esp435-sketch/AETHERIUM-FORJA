package com.aetherium.forge.service;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Enforces hand reservation and syncs hand presentation to the optional VISUALS client. */
public final class DualWieldService implements Listener {
    public static final String CHANNEL = "aetherium:dual_wield_state";

    private final JavaPlugin plugin;
    private final NamespacedKey familyKey;
    private final Map<UUID, Byte> lastSent = new ConcurrentHashMap<>();
    private final Map<UUID, DisplacedOffHand> displacedOffHands = new ConcurrentHashMap<>();

    public DualWieldService(JavaPlugin plugin) {
        this.plugin = plugin;
        this.familyKey = new NamespacedKey(plugin, "forge_family");
        plugin.getServer().getMessenger().registerOutgoingPluginChannel(plugin, CHANNEL);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player joining = event.getPlayer();
        scheduleSync(joining);
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            for (Player target : plugin.getServer().getOnlinePlayers()) {
                sendStateToViewer(joining, target, resolveMode(target));
            }
        });
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player leaving = event.getPlayer();
        for (Player viewer : plugin.getServer().getOnlinePlayers()) {
            sendStateToViewer(viewer, leaving, DualWieldMode.NONE);
        }
        lastSent.remove(leaving.getUniqueId());
        displacedOffHands.remove(leaving.getUniqueId());
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onHotbarChange(PlayerItemHeldEvent event) {
        Player player = event.getPlayer();
        ItemStack nextMainHand = player.getInventory().getItem(event.getNewSlot());
        if (isDualBlade(nextMainHand)
                && !empty(player.getInventory().getItemInOffHand())
                && !stashOffHand(player)) {
            event.setCancelled(true);
            player.sendMessage("§cNo puedes activar las Hojas Gemelas: libera un espacio para guardar el objeto de la mano secundaria.");
            return;
        }
        scheduleSync(player);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (isDualBlade(player.getInventory().getItemInMainHand())
                && event.getClickedInventory() == player.getInventory()
                && event.getSlot() == 40) {
            event.setCancelled(true);
            player.sendMessage("§cLa mano secundaria está reservada mientras usas las Hojas Gemelas.");
            return;
        }
        scheduleSync(player);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInventoryDrag(InventoryDragEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (isDualBlade(player.getInventory().getItemInMainHand())
                && event.getRawSlots().contains(45)) {
            event.setCancelled(true);
            player.sendMessage("§cLa mano secundaria está reservada mientras usas las Hojas Gemelas.");
            return;
        }
        scheduleSync(player);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onSwapHands(PlayerSwapHandItemsEvent event) {
        Player player = event.getPlayer();
        if (isDualBlade(event.getOffHandItem()) && !empty(event.getMainHandItem())) {
            event.setCancelled(true);
            player.sendMessage("§cPara activar la doble empuñadura, deja libre la mano principal.");
            return;
        }
        if (isDualBlade(event.getMainHandItem())) {
            event.setCancelled(true);
            player.sendMessage("§cLa mano secundaria está reservada mientras usas las Hojas Gemelas.");
            return;
        }
        scheduleSync(player);
    }

    public void sync(Player player) {
        if (player == null || !player.isOnline()) return;

        ItemStack main = player.getInventory().getItemInMainHand();
        ItemStack off = player.getInventory().getItemInOffHand();

        // Inventory clicks can put the selected weapon in the active slot without a hotbar event.
        if (isDualBlade(main) && !empty(off) && !stashOffHand(player)) {
            sendState(player, DualWieldMode.NONE);
            player.sendMessage("§cLas Hojas Gemelas no se activaron: libera un espacio para guardar el objeto de la mano secundaria.");
            return;
        }

        if (!isDualBlade(main)) restoreOffHand(player);

        main = player.getInventory().getItemInMainHand();
        off = player.getInventory().getItemInOffHand();
        DualWieldMode mode = isDualBlade(main)
                ? DualWieldMode.MAIN_HAND_PAIR
                : isDualBlade(off)
                    ? (empty(main) ? DualWieldMode.OFF_HAND_PAIR : DualWieldMode.OFF_HAND_SINGLE)
                    : DualWieldMode.NONE;
        sendState(player, mode);
    }

    private DualWieldMode resolveMode(Player player) {
        ItemStack main = player.getInventory().getItemInMainHand();
        ItemStack off = player.getInventory().getItemInOffHand();
        return isDualBlade(main) ? DualWieldMode.MAIN_HAND_PAIR
                : isDualBlade(off)
                    ? (empty(main) ? DualWieldMode.OFF_HAND_PAIR : DualWieldMode.OFF_HAND_SINGLE)
                    : DualWieldMode.NONE;
    }

    private void sendState(Player player, DualWieldMode mode) {
        byte state = mode.protocolId();
        Byte previous = lastSent.put(player.getUniqueId(), state);
        if (previous != null && previous == state) return;
        for (Player viewer : plugin.getServer().getOnlinePlayers()) {
            sendStateToViewer(viewer, player, mode);
        }
    }

    private void sendStateToViewer(Player viewer, Player target, DualWieldMode mode) {
        byte[] payload = java.nio.ByteBuffer.allocate(Integer.BYTES + 1)
                .putInt(target.getEntityId())
                .put(mode.protocolId())
                .array();
        viewer.sendPluginMessage(plugin, CHANNEL, payload);
    }

    private void scheduleSync(Player player) {
        plugin.getServer().getScheduler().runTask(plugin, () -> sync(player));
    }

    private boolean stashOffHand(Player player) {
        UUID playerId = player.getUniqueId();
        if (displacedOffHands.containsKey(playerId)) return true;

        ItemStack offHand = player.getInventory().getItemInOffHand();
        if (empty(offHand)) return true;

        int freeSlot = firstEmpty(player.getInventory());
        if (freeSlot < 0) return false;

        ItemStack saved = offHand.clone();
        player.getInventory().setItem(freeSlot, saved);
        player.getInventory().setItemInOffHand(new ItemStack(Material.AIR));
        displacedOffHands.put(playerId, new DisplacedOffHand(freeSlot, saved));
        return true;
    }

    private void restoreOffHand(Player player) {
        DisplacedOffHand saved = displacedOffHands.remove(player.getUniqueId());
        if (saved == null || !empty(player.getInventory().getItemInOffHand())) return;

        ItemStack current = player.getInventory().getItem(saved.slot());
        if (current != null && current.isSimilar(saved.item())
                && current.getAmount() == saved.item().getAmount()) {
            player.getInventory().setItem(saved.slot(), new ItemStack(Material.AIR));
            player.getInventory().setItemInOffHand(saved.item().clone());
        }
    }

    private int firstEmpty(PlayerInventory inventory) {
        for (int slot = 0; slot < 36; slot++) {
            if (empty(inventory.getItem(slot))) return slot;
        }
        return -1;
    }

    private boolean isDualBlade(ItemStack stack) {
        if (empty(stack) || !stack.hasItemMeta()) return false;
        String family = stack.getItemMeta().getPersistentDataContainer()
                .get(familyKey, PersistentDataType.STRING);
        return "DUAL_BLADE".equalsIgnoreCase(family);
    }

    private boolean empty(ItemStack stack) {
        return stack == null || stack.getType().isAir();
    }

    private record DisplacedOffHand(int slot, ItemStack item) { }
}
