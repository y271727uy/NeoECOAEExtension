package cn.dancingsnow.neoecoae.client;

import appeng.api.IAEAddonEntrypoint;
import appeng.client.gui.Icon;
import appeng.client.gui.widgets.IconButton;
import appeng.init.client.InitScreens;
import appeng.menu.implementations.CellWorkbenchMenu;
import cn.dancingsnow.neoecoae.NeoECOAE;
import cn.dancingsnow.neoecoae.all.NEBlockEntities;
import cn.dancingsnow.neoecoae.all.NEBlocks;
import cn.dancingsnow.neoecoae.all.NETooltips;
import cn.dancingsnow.neoecoae.api.ECOCellModels;
import cn.dancingsnow.neoecoae.api.ECOComputationModels;
import cn.dancingsnow.neoecoae.api.storage.IECOStorageCellItem;
import cn.dancingsnow.neoecoae.client.all.NEExtraModels;
import cn.dancingsnow.neoecoae.client.diagnostics.ClientStartupProbe;
import cn.dancingsnow.neoecoae.client.gui.ClientModularUITooltipComponent;
import cn.dancingsnow.neoecoae.client.gui.crafting.CraftingInterfaceClientUI;
import cn.dancingsnow.neoecoae.client.gui.crafting.ECOCraftConfirmScreenIntegration;
import cn.dancingsnow.neoecoae.client.gui.crafting.ECONetworkPinnedJobs;
import cn.dancingsnow.neoecoae.client.gui.graph.GraphRenderer;
import cn.dancingsnow.neoecoae.client.gui.workstation.LargeIntegratedWorkingStationPatternProviderScreen;
import cn.dancingsnow.neoecoae.client.gui.workstation.LargeWorkstationClientUI;
import cn.dancingsnow.neoecoae.client.model.NEModelLoading;
import cn.dancingsnow.neoecoae.client.renderer.blockentity.ECOComputationCoolingControllerRenderer;
import cn.dancingsnow.neoecoae.client.renderer.blockentity.ECOComputationDriveRenderer;
import cn.dancingsnow.neoecoae.client.renderer.blockentity.ECODriveRenderer;
import cn.dancingsnow.neoecoae.client.rendering.BlockHighlightRenderer;
import cn.dancingsnow.neoecoae.client.rendering.FixedBlockEntityRenderers;
import cn.dancingsnow.neoecoae.client.rendering.FixedGeometryFallback;
import cn.dancingsnow.neoecoae.client.rendering.ProviderLocationHighlight;
import cn.dancingsnow.neoecoae.client.texture.WorkstationSpriteSource;
import cn.dancingsnow.neoecoae.gui.theme.NETextures;
import cn.dancingsnow.neoecoae.integration.ae2.keyreuse.KeyReuse;
import cn.dancingsnow.neoecoae.integration.common.xei.RecipeViewerBookmarkAccess;
import cn.dancingsnow.neoecoae.menu.LargeIntegratedWorkingStationPatternProviderMenu;
import cn.dancingsnow.neoecoae.network.ECOClientNetwork;
import cn.dancingsnow.neoecoae.network.ECOCraftingJobNetworkS2CPacket;
import cn.dancingsnow.neoecoae.network.ECOImportJeiBookmarksC2SPacket;
import cn.dancingsnow.neoecoae.network.ECONetwork;
import cn.dancingsnow.neoecoae.network.MenuDataTransport;
import cn.dancingsnow.neoecoae.platform.NEPlatform;
import cn.dancingsnow.neoecoae.platform.ui.runtime.editor.resource.TexturesResource;
import cn.dancingsnow.neoecoae.platform.ui.runtime.gui.texture.SpriteTexture;
import cn.dancingsnow.neoecoae.platform.ui.runtime.gui.ui.style.StylesheetManager;
import cn.dancingsnow.neoecoae.platform.ui.runtime.gui.ui.utils.ModularUITooltipComponent;
import java.util.List;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.TooltipComponentCallback;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.Item;

/** Client initialization. AE2 calls this entrypoint after the common one. */
public class NeoECOAEClient implements IAEAddonEntrypoint {
    @Override
    public void onAe2Initialized() {
        ECOClientNetwork.register();
        ECOCraftingJobNetworkS2CPacket.setClientHandler(ECONetworkPinnedJobs::bindJobNetwork);
        WorkstationSpriteSource.initialize();
        NETextures.init(TexturesResource.INSTANCE);
        InitScreens.register(LargeIntegratedWorkingStationPatternProviderMenu.TYPE,
            LargeIntegratedWorkingStationPatternProviderScreen::new,
            "/screens/large_integrated_working_station_interface.json");
        NeoECOAE.getIntegrationManager().loadAllClientIntegrations();

        registerModels();
        registerRenderLayers();
        registerFixedRenderers();
        registerItemRendering();
        registerEvents();
    }

    private static void registerModels() {
        NEExtraModels.register();
        ECOCellModels.runDeferredRegistration();
        ECOComputationModels.runDeferredRegistration();
        NEModelLoading.register();
    }

    /** Fabric does not read {@code render_type} from the models of these blocks. */
    private static void registerRenderLayers() {
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutout(),
            NEBlocks.CRAFTING_NETWORK_SWITCH.get(), NEBlocks.CRAFTING_HIGH_ENERGY_NETWORK_SWITCH.get(),
            NEBlocks.COMPUTATION_NETWORK_SWITCH.get(), NEBlocks.COMPUTATION_HIGH_ENERGY_NETWORK_SWITCH.get(),
            NEBlocks.SMALL_ENERGIZED_CRYSTAL_BUD.get(), NEBlocks.MEDIUM_ENERGIZED_CRYSTAL_BUD.get(),
            NEBlocks.LARGE_ENERGIZED_CRYSTAL_BUD.get(), NEBlocks.ENERGIZED_CRYSTAL_CLUSTER.get(),
            NEBlocks.INTEGRATED_WORKING_STATION.get(),
            NEBlocks.STORAGE_SYSTEM_L4.get(), NEBlocks.STORAGE_SYSTEM_L6.get(), NEBlocks.STORAGE_SYSTEM_L9.get(),
            NEBlocks.STORAGE_INTERFACE.get(),
            NEBlocks.ENERGY_CELL_L4.get(), NEBlocks.ENERGY_CELL_L6.get(), NEBlocks.ENERGY_CELL_L9.get(),
            NEBlocks.ECO_DRIVE.get(),
            NEBlocks.COMPUTATION_SYSTEM_L4.get(), NEBlocks.COMPUTATION_SYSTEM_L6.get(), NEBlocks.COMPUTATION_SYSTEM_L9.get(),
            NEBlocks.COMPUTATION_THREADING_CORE_L4.get(), NEBlocks.COMPUTATION_THREADING_CORE_L6.get(),
            NEBlocks.COMPUTATION_THREADING_CORE_L9.get(),
            NEBlocks.COMPUTATION_PARALLEL_CORE_L4.get(), NEBlocks.COMPUTATION_PARALLEL_CORE_L6.get(),
            NEBlocks.COMPUTATION_PARALLEL_CORE_L9.get(),
            NEBlocks.COMPUTATION_COOLING_CONTROLLER_L4.get(), NEBlocks.COMPUTATION_COOLING_CONTROLLER_L6.get(),
            NEBlocks.COMPUTATION_COOLING_CONTROLLER_L9.get(),
            NEBlocks.COMPUTATION_INTERFACE.get(), NEBlocks.COMPUTATION_TRANSMITTER.get(),
            NEBlocks.CRAFTING_SYSTEM_L4.get(), NEBlocks.CRAFTING_SYSTEM_L6.get(), NEBlocks.CRAFTING_SYSTEM_L9.get(),
            NEBlocks.CRAFTING_INTERFACE.get(),
            NEBlocks.CRAFTING_PARALLEL_CORE_L4.get(), NEBlocks.CRAFTING_PARALLEL_CORE_L6.get(),
            NEBlocks.CRAFTING_PARALLEL_CORE_L9.get(),
            NEBlocks.CRAFTING_WORKER.get(), NEBlocks.FX_MONITOR_CORE.get(), NEBlocks.CRAFTING_PATTERN_BUS.get());
    }

    private static void registerFixedRenderers() {
        FixedBlockEntityRenderers.register(NEBlockEntities.COMPUTATION_DRIVE.get(), new ECOComputationDriveRenderer());
        FixedBlockEntityRenderers.register(NEBlockEntities.ECO_DRIVE.get(), new ECODriveRenderer());
        var coolingRenderer = new ECOComputationCoolingControllerRenderer();
        FixedBlockEntityRenderers.register(NEBlockEntities.COMPUTATION_COOLING_CONTROLLER_L4.get(), coolingRenderer);
        FixedBlockEntityRenderers.register(NEBlockEntities.COMPUTATION_COOLING_CONTROLLER_L6.get(), coolingRenderer);
        FixedBlockEntityRenderers.register(NEBlockEntities.COMPUTATION_COOLING_CONTROLLER_L9.get(), coolingRenderer);
        // The cooling controllers draw their ordinary model there.
        FixedGeometryFallback.register(NEBlockEntities.COMPUTATION_DRIVE.get());
        FixedGeometryFallback.register(NEBlockEntities.ECO_DRIVE.get());
    }

    private static void registerItemRendering() {
        // Covers every ECO storage matrix icon that carries a status-light layer. Standard cells use
        // status-light layer 2; the infinite resource cell uses layer 1. Models without a status-light
        // layer do not use its tint, so registering an extra item is harmless.
        NEItemColors.clearCache();
        ColorProviderRegistry.ITEM.register(NEItemColors::getCellColor, BuiltInRegistries.ITEM.stream()
            .filter(IECOStorageCellItem.class::isInstance).toArray(Item[]::new));
        TooltipComponentCallback.EVENT.register(data -> data instanceof ModularUITooltipComponent content
            ? new ClientModularUITooltipComponent(content) : null);
        ItemTooltipCallback.EVENT.register(NETooltips::append);
    }

    private static void registerEvents() {
        ClientPlayConnectionEvents.DISCONNECT.register((handler, minecraft) -> {
            KeyReuse.invalidate();
            ECONetworkPinnedJobs.clear();
        });
        ClientTickEvents.END_CLIENT_TICK.register(NeoECOAEClient::onClientTick);
        CraftingInterfaceClientUI.register();
        LargeWorkstationClientUI.register();
        ECOCraftConfirmScreenIntegration.register();
        BlockHighlightRenderer.register();
        ProviderLocationHighlight.register();
        if (NEPlatform.isDevelopment() && Boolean.getBoolean("neoecoae.clientSmoke")) {
            ClientTickEvents.END_CLIENT_TICK.register(ClientStartupProbe::tick);
        }
        ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(new SimpleSynchronousResourceReloadListener() {
            @Override
            public ResourceLocation getFabricId() {
                return NeoECOAE.id("client_caches");
            }

            @Override
            public void onResourceManagerReload(ResourceManager manager) {
                KeyReuse.invalidate();
                GraphRenderer.resourcesReloaded();
                SpriteTexture.clearDimensionCache();
                StylesheetManager.INSTANCE.setResourceOpener(manager::open);
            }
        });
    }

    private static void onClientTick(Minecraft minecraft) {
        var player = minecraft.player;
        MenuDataTransport.retainClientMenu(player == null ? null : player.containerMenu);
        if (minecraft.screen == null) ECONetworkPinnedJobs.prune();
    }

    public static Button createBookmarkButton(CellWorkbenchMenu menu) {
        Button importButton = new BookmarkButton(
            Component.translatable("gui.neoecoae.import_jei_bookmarks"), ignored -> {
                if (!RecipeViewerBookmarkAccess.isAvailable()) return;
                var keys = RecipeViewerBookmarkAccess.bookmarkedKeys();
                ECONetwork.sendToServer(new ECOImportJeiBookmarksC2SPacket(menu.containerId, keys));
            });
        importButton.active = RecipeViewerBookmarkAccess.isAvailable();
        importButton.visible = importButton.active;
        return importButton;
    }

    /** Use the same 1.20.1 atlas, background and tooltip handling as the neighboring AE2 buttons. */
    private static final class BookmarkButton extends IconButton {
        private BookmarkButton(Component message, OnPress onPress) {
            super(onPress);
            setMessage(message);
        }

        @Override
        protected Icon getIcon() {
            return Icon.ARROW_UP;
        }

        @Override
        public List<Component> getTooltipMessage() {
            return List.of(Component.translatable("gui.neoecoae.import_jei_bookmarks.tooltip"));
        }
    }
}
