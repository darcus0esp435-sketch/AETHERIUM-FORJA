package com.aetherium.forge;

import com.aetherium.forge.catalog.ItemCatalog;
import com.aetherium.forge.command.ForgeCommand;
import com.aetherium.forge.service.ForgeItemFactory;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class AetheriumForgePlugin extends JavaPlugin {
    private final ItemCatalog catalog = new ItemCatalog();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        catalog.load(this);
        ForgeItemFactory itemFactory = new ForgeItemFactory(this);
        ForgeCommand executor = new ForgeCommand(catalog, itemFactory);
        PluginCommand command = getCommand("forja");
        if (command == null) {
            getLogger().severe("El comando /forja no está declarado en plugin.yml.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        command.setExecutor(executor);
        command.setTabCompleter(executor);
        getLogger().info("AETHERIUM-FORJA 0.1.0 iniciado. Objetos: " + catalog.all().size());
    }

    public ItemCatalog getCatalog() {
        return catalog;
    }
}
