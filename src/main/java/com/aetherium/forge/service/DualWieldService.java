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
 public static final String CHANNEL="aetherium:dual_wield_state";
 private final JavaPlugin plugin;
 private final NamespacedKey familyKey;
 private final Map<UUID,Byte> lastSent=new ConcurrentHashMap<>();
 public DualWieldService(JavaPlugin plugin){
  this.plugin=plugin; familyKey=new NamespacedKey(plugin,"forge_family");
  plugin.getServer().getMessenger().registerOutgoingPluginChannel(plugin,CHANNEL);
 }
 @EventHandler public void onJoin(PlayerJoinEvent e){scheduleSync(e.getPlayer());}
 @EventHandler public void onQuit(PlayerQuitEvent e){
  lastSent.remove(e.getPlayer().getUniqueId());
  displacedOffHands.remove(e.getPlayer().getUniqueId());
 }
 @EventHandler(priority=EventPriority.HIGHEST,ignoreCancelled=true)
 public void onHotbarChange(PlayerItemHeldEvent e){
  Player p=e.getPlayer(); ItemStack next=p.getInventory().getItem(e.getNewSlot());
  if(isDual(next)&&!empty(p.getInventory().getItemInOffHand())&&!stashOffHand(p)){
   e.setCancelled(true);
   p.sendMessage("§cNo puedes activar las Hojas Gemelas: libera un espacio para guardar el objeto de la mano secundaria.");
   return;
  }
  scheduleSync(p);
 }
 @EventHandler(priority=EventPriority.HIGHEST,ignoreCancelled=true)
 public void onClick(InventoryClickEvent e){
  if(!(e.getWhoClicked() instanceof Player p))return;
  if(isDual(p.getInventory().getItemInMainHand())&&e.getClickedInventory()==p.getInventory()&&e.getSlot()==40){
   e.setCancelled(true);p.sendMessage("§cLa mano secundaria está reservada mientras usas las Hojas Gemelas.");return;
  }
  scheduleSync(p);
 }
 @EventHandler(priority=EventPriority.HIGHEST,ignoreCancelled=true)
 public void onDrag(InventoryDragEvent e){
  if(!(e.getWhoClicked() instanceof Player p))return;
  if(isDual(p.getInventory().getItemInMainHand())&&e.getRawSlots().contains(45)){
   e.setCancelled(true);p.sendMessage("§cLa mano secundaria está reservada mientras usas las Hojas Gemelas.");return;
  }
  scheduleSync(p);
 }
 @EventHandler(priority=EventPriority.HIGHEST,ignoreCancelled=true)
 public void onSwap(PlayerSwapHandItemsEvent e){
  Player p=e.getPlayer();
  if(isDual(e.getOffHandItem())&&!empty(e.getMainHandItem())){
   e.setCancelled(true);p.sendMessage("§cPara activar la doble empuñadura, deja libre la mano principal.");return;
  }
  if(isDual(e.getMainHandItem())){
   e.setCancelled(true);p.sendMessage("§cLa mano secundaria está reservada mientras usas las Hojas Gemelas.");return;
  }
  scheduleSync(p);
 }
 public void sync(Player p){
  if(p==null||!p.isOnline())return;
  ItemStack main=p.getInventory().getItemInMainHand(),off=p.getInventory().getItemInOffHand();
  if(isDual(main)&&!empty(off)&&!stashOffHand(p)){
   Byte old=lastSent.put(p.getUniqueId(),DualWieldMode.NONE.protocolId());
   if(old==null||old!=DualWieldMode.NONE.protocolId())
    p.sendPluginMessage(plugin,CHANNEL,new byte[]{DualWieldMode.NONE.protocolId()});
   p.sendMessage("§cLas Hojas Gemelas no se activaron: libera un espacio para guardar el objeto de la mano secundaria.");
   return;
  }
  if(!isDual(main))restoreOffHand(p);
  main=p.getInventory().getItemInMainHand();off=p.getInventory().getItemInOffHand();
  byte state=isDual(main)?DualWieldMode.MAIN_HAND_PAIR.protocolId()
   :isDual(off)?(empty(main)?DualWieldMode.OFF_HAND_PAIR:DualWieldMode.OFF_HAND_SINGLE).protocolId()
   :DualWieldMode.NONE.protocolId();
  Byte old=lastSent.put(p.getUniqueId(),state);if(old!=null&&old==state)return;
  p.sendPluginMessage(plugin,CHANNEL,new byte[]{state});
 }
 private void scheduleSync(Player p){plugin.getServer().getScheduler().runTask(plugin,()->sync(p));}
 private boolean stashOffHand(Player p){
  if(displacedOffHands.containsKey(p.getUniqueId()))return true;
  ItemStack off=p.getInventory().getItemInOffHand();
  if(empty(off))return true;
  int free=firstEmpty(p.getInventory());if(free<0)return false;
  ItemStack copy=off.clone();
  p.getInventory().setItem(free,copy);
  p.getInventory().setItemInOffHand(new ItemStack(Material.AIR));
  displacedOffHands.put(p.getUniqueId(),new DisplacedOffHand(free,copy));
  return true;
 }
 private void restoreOffHand(Player p){
  DisplacedOffHand saved=displacedOffHands.remove(p.getUniqueId());
  if(saved==null||!empty(p.getInventory().getItemInOffHand()))return;
  ItemStack current=p.getInventory().getItem(saved.slot());
  if(current!=null&&current.isSimilar(saved.item())&&current.getAmount()==saved.item().getAmount()){
   p.getInventory().setItem(saved.slot(),new ItemStack(Material.AIR));
   p.getInventory().setItemInOffHand(saved.item().clone());
  }
 }
 private int firstEmpty(PlayerInventory inv){for(int i=0;i<36;i++)if(empty(inv.getItem(i)))return i;}
 private record DisplacedOffHand(int slot,ItemStack item) {}
 private boolean isDual(ItemStack s){
  if(empty(s)||!s.hasItemMeta())return false;
  String family=s.getItemMeta().getPersistentDataContainer().get(familyKey,PersistentDataType.STRING);
  return "DUAL_BLADE".equalsIgnoreCase(family);
 }
 private boolean empty(ItemStack s){return s==null||s.getType().isAir();}
}