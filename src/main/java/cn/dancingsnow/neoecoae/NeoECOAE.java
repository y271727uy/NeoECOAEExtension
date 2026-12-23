package cn.dancingsnow.neoecoae;

import appeng.api.IAEAddonEntrypoint;
import appeng.api.networking.IInWorldGridNodeHost;
import appeng.api.upgrades.Upgrades;
import appeng.core.definitions.AEItems;
import appeng.core.localization.GuiText;
import cn.dancingsnow.neoecoae.all.NEBlockEntities;
import cn.dancingsnow.neoecoae.all.NEBlocks;
import cn.dancingsnow.neoecoae.all.NECellTypes;
import cn.dancingsnow.neoecoae.all.NECreativeTabs;
import cn.dancingsnow.neoecoae.all.NEEcoTiers;
import cn.dancingsnow.neoecoae.all.NEFluids;
import cn.dancingsnow.neoecoae.all.NEGridServices;
import cn.dancingsnow.neoecoae.all.NEItems;
import cn.dancingsnow.neoecoae.all.NEMenus;
import cn.dancingsnow.neoecoae.all.NERecipeTypes;
import cn.dancingsnow.neoecoae.all.NERegistries;
import cn.dancingsnow.neoecoae.api.integration.IntegrationManager;
import cn.dancingsnow.neoecoae.api.multiblock.ECOMultiblockReplacement;
import cn.dancingsnow.neoecoae.api.storage.ECOStorageCells;
import cn.dancingsnow.neoecoae.blocks.entity.ECOLargeIntegratedWorkingStationCasingBlockEntity;
import cn.dancingsnow.neoecoae.command.NECommands;
import cn.dancingsnow.neoecoae.config.KeyReuseConfig;
import cn.dancingsnow.neoecoae.config.NEClientConfig;
import cn.dancingsnow.neoecoae.config.NEConfig;
import cn.dancingsnow.neoecoae.data.NEDataGen;
import cn.dancingsnow.neoecoae.data.worldgen.NEBiomeModifiers;
import cn.dancingsnow.neoecoae.dev.DevResourceGenerator;
import cn.dancingsnow.neoecoae.event.ECOStorageLifecycleEvents;
import cn.dancingsnow.neoecoae.grid.crafting.execution.worker.lifecycle.ECOCraftingJobLifecycle;
import cn.dancingsnow.neoecoae.grid.storage.bulk.ECOBulkConversionPattern;
import cn.dancingsnow.neoecoae.grid.storage.bulk.ECOBulkMarkingService;
import cn.dancingsnow.neoecoae.grid.storage.bulk.ECOCompressionService;
import cn.dancingsnow.neoecoae.grid.storage.cell.ECOCreativeCell;
import cn.dancingsnow.neoecoae.gui.computation.ECOCraftingStatusUI;
import cn.dancingsnow.neoecoae.integration.ECOPatternIntegrations;
import cn.dancingsnow.neoecoae.integration.StorageBulkMarkingIntegration;
import cn.dancingsnow.neoecoae.integration.ae2.AE2PatternIntrospection;
import cn.dancingsnow.neoecoae.integration.ae2.AE2PatternOptimizationIntegration;
import cn.dancingsnow.neoecoae.integration.ae2.keyreuse.KeyReuse;
import cn.dancingsnow.neoecoae.items.ECOStorageCellItem;
import cn.dancingsnow.neoecoae.network.ECONetwork;
import cn.dancingsnow.neoecoae.network.MenuDataTransport;
import cn.dancingsnow.neoecoae.platform.NEPlatform;
import cn.dancingsnow.neoecoae.platform.diagnostics.Legacy2042ServerProbe;
import cn.dancingsnow.neoecoae.platform.diagnostics.OptionalStorageServerProbe;
import cn.dancingsnow.neoecoae.platform.diagnostics.StorageSavedDataServerProbe;
import cn.dancingsnow.neoecoae.platform.sync.ManagedRpcNetwork;
import cn.dancingsnow.neoecoae.platform.ui.runtime.gui.factory.BlockUIMenuType;
import cn.dancingsnow.neoecoae.platform.ui.runtime.gui.factory.PlayerUIMenuType;
import cn.dancingsnow.neoecoae.recipe.LargeWorkstationRecipes;
import cn.dancingsnow.neoecoae.registration.NERegistrate;
import com.tterrag.registrate.util.entry.ItemEntry;
import fuzs.forgeconfigapiport.api.config.v2.ForgeConfigRegistry;
import fuzs.forgeconfigapiport.api.config.v2.ModConfigEvents;
import io.github.fabricators_of_create.porting_lib.event.common.TagsUpdatedCallback;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.FilteringStorage;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.config.ModConfig;
import team.reborn.energy.api.EnergyStorage;

/** Common initialization. AE2 calls this entrypoint once its own content is registered. */
public class NeoECOAE implements IAEAddonEntrypoint {
    public static final String MOD_ID = "neoecoae";
    @Getter
    private static final IntegrationManager integrationManager = new IntegrationManager();
    private static final List<Runnable> AFTER_REGISTRATION = new ArrayList<>();

    public static final NERegistrate REGISTRATE = NERegistrate.create(MOD_ID);

    @Override
    public void onAe2Initialized() {
        NEPlatform.initialize();
        NERegistries.create();
        declareContent();
        REGISTRATE.register();
        NEMenus.register();
        NERecipeTypes.register();
        NEGridServices.register();

        registerLookups();
        registerUpgrades();
        ECOStorageCells.register(ECOStorageCellItem.Handler.INSTANCE);
        ECOStorageCells.register(ECOCreativeCell.Handler.INSTANCE);
        appeng.api.crafting.PatternDetailsHelper.registerDecoder(ECOBulkConversionPattern.DECODER);
        AFTER_REGISTRATION.forEach(Runnable::run);
        AFTER_REGISTRATION.clear();

        registerServices();
        registerConfigs();
        // A remote client must know the factories before receiving LDLib's UI-open packet.
        BlockUIMenuType.register();
        PlayerUIMenuType.registerFactory();
        ECOCraftingStatusUI.register();
        ECONetwork.register();
        ManagedRpcNetwork.register(NEPlatform.version(MOD_ID));
        registerEvents();
        NEBiomeModifiers.register();
        ResourceManagerHelper.registerBuiltinResourcePack(id("classic_pack"),
            FabricLoader.getInstance().getModContainer(MOD_ID).orElseThrow(),
            Component.translatable("neoecoae.classic_pack"), ResourcePackActivationType.NORMAL);
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }

    /** Runs a task once every entry of this mod is registered; only valid while integrations are loading. */
    public static void afterRegistration(Runnable task) {
        AFTER_REGISTRATION.add(task);
    }

    private static void declareContent() {
        NECreativeTabs.register();
        NEItems.register();
        NEBlocks.register();
        NEFluids.register();
        NEBlockEntities.register();
        if (NEPlatform.isDevelopment() && Boolean.getBoolean("neoecoae.devGenerator")) {
            DevResourceGenerator.declare();
            afterRegistration(DevResourceGenerator::initialize);
        }
        NEDataGen.configureDataGen();
        NEEcoTiers.register();
        NECellTypes.register();
        integrationManager.compileContent();
        integrationManager.loadAllIntegrations();
    }

    /** AE2 already exposes the workstation's items and energy, and the pattern bus and drives need their own. */
    private static void registerLookups() {
        ItemStorage.SIDED.registerForBlockEntity((be, side) -> be.itemHandler.toStorage(),
            NEBlockEntities.CRAFTING_PATTERN_BUS.get());
        ItemStorage.SIDED.registerForBlockEntity((be, side) -> be.getItemStorage(), NEBlockEntities.COMPUTATION_DRIVE.get());
        ItemStorage.SIDED.registerForBlockEntity((be, side) -> be.getItemStorage(), NEBlockEntities.ECO_DRIVE.get());

        FluidStorage.SIDED.registerForBlockEntity((be, side) -> be.tank, NEBlockEntities.INPUT_HATCH.get());
        FluidStorage.SIDED.registerForBlockEntity((be, side) -> FilteringStorage.extractOnlyOf(be.tank),
            NEBlockEntities.OUTPUT_HATCH.get());
        FluidStorage.SIDED.registerForBlockEntity((be, side) -> be.tank,
            NEBlockEntities.LARGE_INTEGRATED_WORKING_STATION_INPUT_HATCH.get());
        FluidStorage.SIDED.registerForBlockEntity((be, side) -> FilteringStorage.extractOnlyOf(be.tank),
            NEBlockEntities.LARGE_INTEGRATED_WORKING_STATION_OUTPUT_HATCH.get());

        var workstation = NEBlockEntities.INTEGRATED_WORKING_STATION_BLOCK.get();
        FluidStorage.SIDED.registerForBlockEntity((be, side) -> be.getFluidStorage(), workstation);
        IInWorldGridNodeHost.LOOKUP.registerForBlockEntity((be, unused) -> be, workstation);
        EnergyStorage.SIDED.registerForBlockEntity(
            (be, side) -> be instanceof ECOLargeIntegratedWorkingStationCasingBlockEntity port
                ? port.getEnergyStorage(side) : null,
            NEBlockEntities.LARGE_INTEGRATED_WORKING_STATION_CASING.get());
    }

    private static void registerUpgrades() {
        String storageCellGroup = GuiText.StorageCells.getTranslationKey();

        Upgrades.add(NEItems.NETWORK_PULL_CARD, NEBlocks.INPUT_HATCH.get(), 1);
        Upgrades.add(AEItems.SPEED_CARD, NEBlocks.INTEGRATED_WORKING_STATION.get(), 4);
        Upgrades.add(AEItems.CAPACITY_CARD, NEBlocks.LARGE_INTEGRATED_WORKING_STATION_INTERFACE.get(), 4);

        List<ItemEntry<ECOStorageCellItem>> cells = List.of(
            NEItems.ECO_ITEM_CELL_16M, NEItems.ECO_ITEM_CELL_64M, NEItems.ECO_ITEM_CELL_256M,
            NEItems.ECO_FLUID_CELL_16M, NEItems.ECO_FLUID_CELL_64M, NEItems.ECO_FLUID_CELL_256M
        );
        for (ItemEntry<ECOStorageCellItem> cell : cells) {
            Upgrades.add(AEItems.FUZZY_CARD.asItem(), cell, 1, storageCellGroup);
            Upgrades.add(AEItems.INVERTER_CARD, cell, 1, storageCellGroup);
            Upgrades.add(AEItems.VOID_CARD, cell, 1, storageCellGroup);
        }
    }

    private static void registerServices() {
        LargeWorkstationRecipes.configure(() -> NEConfig.largeWorkstationIgnoreUpgradeCards);
        StorageBulkMarkingIntegration.register(
            ECOBulkMarkingService::autoMark,
            ECOBulkMarkingService::hasBulkCell,
            ECOBulkMarkingService::normalizeMarker,
            ECOBulkMarkingService::isSameMarkerChain,
            ECOBulkMarkingService::migrateMarkedCell,
            ECOBulkMarkingService::previewMarkedCell);
        StorageBulkMarkingIntegration.registerCellMarking(
            ECOBulkMarkingService::markAndMigrateCell,
            ECOBulkMarkingService::previewMarkAndMigrateCell);
        AE2PatternOptimizationIntegration.init();
        ECOPatternIntegrations.initialize();
    }

    private static void registerConfigs() {
        ModConfigEvents.loading(MOD_ID).register(NEConfig::apply);
        ModConfigEvents.reloading(MOD_ID).register(NEConfig::apply);
        ModConfigEvents.unloading(MOD_ID).register(NEConfig::unload);
        ModConfigEvents.loading(MOD_ID).register(KeyReuseConfig::apply);
        ModConfigEvents.reloading(MOD_ID).register(KeyReuseConfig::apply);
        ModConfigEvents.unloading(MOD_ID).register(KeyReuseConfig::unload);
        // These values govern server-authoritative gameplay and are also read by client-side
        // previews/tooltips. SERVER configs are synchronized to joining clients.
        ForgeConfigRegistry.INSTANCE.register(MOD_ID, ModConfig.Type.SERVER, NEConfig.SPEC, "neoeco/server.toml");
        ForgeConfigRegistry.INSTANCE.register(MOD_ID, ModConfig.Type.COMMON, KeyReuseConfig.SPEC, "neoeco/key-reuse.toml");
        ForgeConfigRegistry.INSTANCE.register(MOD_ID, ModConfig.Type.CLIENT, NEClientConfig.SPEC, "neoeco/client.toml");
    }

    private static void registerEvents() {
        ServerLifecycleEvents.SERVER_STARTING.register(ECOCraftingJobLifecycle::onServerStarting);
        ServerTickEvents.START_SERVER_TICK.register(ECOStorageLifecycleEvents::onServerTickStart);
        ServerTickEvents.END_SERVER_TICK.register(MenuDataTransport::tick);
        ServerTickEvents.END_SERVER_TICK.register(ECOStorageLifecycleEvents::onServerTickEnd);
        ServerTickEvents.END_SERVER_TICK.register(ECOCraftingJobLifecycle::onServerTickEnd);
        ServerWorldEvents.UNLOAD.register((server, level) -> ECOStorageLifecycleEvents.onLevelUnload(level));
        ServerLifecycleEvents.SERVER_STOPPING.register(ECOStorageLifecycleEvents::onServerStopping);
        ServerLifecycleEvents.SERVER_STOPPED.register(MenuDataTransport::stopped);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> NECommands.onServerStopped());
        ServerLifecycleEvents.SERVER_STOPPED.register(ECOStorageLifecycleEvents::onServerStopped);
        ServerLifecycleEvents.SERVER_STOPPED.register(ECOCraftingJobLifecycle::onServerStopped);
        ECOMultiblockReplacement.registerEvents();
        ECOCompressionService.init();

        CommandRegistrationCallback.EVENT.register((dispatcher, registries, selection) -> NECommands.register(dispatcher));
        UseBlockCallback.EVENT.register(NECommands::onStorageRecoverClick);
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> NECommands.onPlayerLoggedOut(handler.player));
        TagsUpdatedCallback.EVENT.register(registries -> {
            KeyReuse.invalidate();
            LargeWorkstationRecipes.invalidate();
            AE2PatternIntrospection.onRecipeReloadOrServerReload();
        });

        ServerLifecycleEvents.SERVER_STARTED.register(StorageSavedDataServerProbe::started);
        ServerLifecycleEvents.SERVER_STARTED.register(Legacy2042ServerProbe::started);
        ServerLifecycleEvents.SERVER_STARTED.register(OptionalStorageServerProbe::started);
    }
}
