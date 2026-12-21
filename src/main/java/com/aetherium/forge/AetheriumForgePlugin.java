package com.aetherium.forge;

import com.aetherium.forge.catalog.ItemCatalog;
import com.aetherium.forge.catalog.RecipeCatalog;
import com.aetherium.forge.command.ForgeCommand;
import com.aetherium.forge.service.AffinityService;
import com.aetherium.forge.service.EquipmentStatsService;
import com.aetherium.forge.service.EquipmentLoadoutStorage;
import com.aetherium.forge.service.PlayerEquipmentService;
import com.aetherium.forge.service.ItemProgressionService;
import com.aetherium.forge.service.ItemProgressionStorage;
import com.aetherium.forge.service.PlayerItemProgressionService;
import com.aetherium.forge.service.DualWieldService;
import com.aetherium.forge.service.ForgeCraftingService;
import com.aetherium.forge.service.ForgeItemFactory;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class AetheriumForgePlugin extends JavaPlugin {
    private final ItemCatalog catalog = new ItemCatalog();
    private final RecipeCatalog recipeCatalog = new RecipeCatalog();
    private final AffinityService affinityService = new AffinityService();
    private EquipmentStatsService equipmentStatsService;
    private EquipmentLoadoutStorage equipmentLoadoutStorage;
    private PlayerEquipmentService playerEquipmentService;
    private ItemProgressionService itemProgressionService;
    private ItemProgressionStorage itemProgressionStorage;
    private PlayerItemProgressionService playerItemProgressionService;
    private DualWieldService dualWieldService;
    private ForgeCraftingService craftingService;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        catalog.load(this);
        recipeCatalog.load(this, catalog);

        ForgeItemFactory itemFactory = new ForgeItemFactory(this);
        craftingService = new ForgeCraftingService(catalog, itemFactory);
        equipmentStatsService = new EquipmentStatsService(affinityService);
        equipmentLoadoutStorage = new EquipmentLoadoutStorage(this, catalog);
        itemProgressionService = new ItemProgressionService();
        itemProgressionStorage = new ItemProgressionStorage(this, catalog);
        playerItemProgressionService = new PlayerItemProgressionService(catalog, itemProgressionStorage, itemProgressionService);
        playerEquipmentService = new PlayerEquipmentService(equipmentLoadoutStorage, equipmentStatsService, playerItemProgressionService);
        getServer().getPluginManager().registerEvents(playerEquipmentService, this);
        dualWieldService = new DualWieldService(this);
        getServer().getPluginManager().registerEvents(dualWieldService, this);

        // Este comando solo ofrece inspección y herramientas administrativas.
        // No abre inventarios ni interfaces: la GUI pertenece a AETHERIUM-VISUALS.
        ForgeCommand executor = new ForgeCommand(catalog, itemFactory);
        PluginCommand command = getCommand("forja");
        if (command == null) {
            getLogger().severe("El comando /forja no está declarado en plugin.yml.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        command.setExecutor(executor);
        command.setTabCompleter(executor);
        getLogger().info("AETHERIUM-FORJA 0.1.0 iniciado. Objetos: "
                + catalog.all().size() + ", recetas: " + recipeCatalog.all().size() + ".");
    }

    @Override
    public void onDisable() {
        if (playerEquipmentService != null) playerEquipmentService.saveAll();
    }

    public ItemCatalog getCatalog() { return catalog; }
    public RecipeCatalog getRecipeCatalog() { return recipeCatalog; }
    public ForgeCraftingService getCraftingService() { return craftingService; }
    public AffinityService getAffinityService() { return affinityService; }
    public EquipmentStatsService getEquipmentStatsService() { return equipmentStatsService; }
    public EquipmentLoadoutStorage getEquipmentLoadoutStorage() { return equipmentLoadoutStorage; }
    public PlayerEquipmentService getPlayerEquipmentService() { return playerEquipmentService; }
    public ItemProgressionService getItemProgressionService() { return itemProgressionService; }
    public PlayerItemProgressionService getPlayerItemProgressionService() { return playerItemProgressionService; }
    public DualWieldService getDualWieldService() { return dualWieldService; }
}
