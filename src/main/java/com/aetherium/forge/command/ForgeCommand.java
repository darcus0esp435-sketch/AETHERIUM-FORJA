package com.aetherium.forge.command;

import com.aetherium.forge.catalog.ItemCatalog;
import com.aetherium.forge.model.ForgeItemDefinition;
import com.aetherium.forge.service.ForgeItemFactory;
import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

public final class ForgeCommand implements CommandExecutor, TabCompleter {
    private final ItemCatalog catalog;
    private final ForgeItemFactory factory;

    public ForgeCommand(ItemCatalog catalog, ForgeItemFactory factory) {
        this.catalog = catalog;
        this.factory = factory;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("catalogo")) {
            sender.sendMessage("§6§lAETHERIUM FORJA §8» §fCatálogo (" + catalog.all().size() + " objetos)");
            catalog.all().forEach(item -> sender.sendMessage("§e• §f" + item.id()
                    + " §8[" + item.rarity() + "] §7" + item.family()));
            sender.sendMessage("§7Usá §f/forja info <id> §7para ver un objeto.");
            return true;
        }

        if (args[0].equalsIgnoreCase("info") && args.length >= 2) {
            Optional<ForgeItemDefinition> found = catalog.find(args[1]);
            if (found.isEmpty()) {
                sender.sendMessage("§cNo existe ese objeto en el catálogo.");
                return true;
            }
            ForgeItemDefinition item = found.get();
            sender.sendMessage("§6§l" + item.name());
            sender.sendMessage("§7Familia: §f" + item.family() + " §8| §7Rareza: §f" + item.rarity());
            sender.sendMessage("§7Daño: §c" + item.damage() + " §8| §7Defensa: §b" + item.defense());
            sender.sendMessage("§7Afinidad: §f" + (item.preferredClasses().isEmpty()
                    ? "Universal" : String.join(", ", item.preferredClasses())));
            sender.sendMessage("§7Uso: §aUniversal; la afinidad nunca bloquea el objeto.");
            return true;
        }

        if (args[0].equalsIgnoreCase("dar") && args.length >= 3) {
            if (!sender.hasPermission("aetherium.forge.admin")) {
                sender.sendMessage("§cNo tenés permiso para entregar objetos.");
                return true;
            }
            Player target = Bukkit.getPlayerExact(args[1]);
            if (target == null) {
                sender.sendMessage("§cEse jugador no está conectado.");
                return true;
            }
            Optional<ForgeItemDefinition> found = catalog.find(args[2]);
            if (found.isEmpty()) {
                sender.sendMessage("§cNo existe ese objeto en el catálogo.");
                return true;
            }
            ItemStack stack = factory.create(found.get());
            target.getInventory().addItem(stack).values().forEach(item ->
                    target.getWorld().dropItemNaturally(target.getLocation(), item));
            sender.sendMessage("§aObjeto entregado a " + target.getName() + ".");
            target.sendMessage("§aRecibiste §f" + found.get().name() + "§a.");
            return true;
        }

        sender.sendMessage("§e/forja catalogo §7- lista objetos");
        sender.sendMessage("§e/forja info <id> §7- inspecciona un objeto");
        sender.sendMessage("§e/forja dar <jugador> <id> §7- entrega de prueba (admin)");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) return List.of("catalogo", "info", "dar").stream()
                .filter(s -> s.startsWith(args[0].toLowerCase(Locale.ROOT))).collect(Collectors.toList());
        if (args.length == 2 && args[0].equalsIgnoreCase("info")) return catalog.all().stream()
                .map(ForgeItemDefinition::id).filter(s -> s.startsWith(args[1].toLowerCase(Locale.ROOT)))
                .collect(Collectors.toList());
        if (args.length == 3 && args[0].equalsIgnoreCase("dar")) return catalog.all().stream()
                .map(ForgeItemDefinition::id).filter(s -> s.startsWith(args[2].toLowerCase(Locale.ROOT)))
                .collect(Collectors.toList());
        return List.of();
    }
}
