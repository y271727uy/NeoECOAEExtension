package cn.dancingsnow.neoecoae.integration.megacells;

import appeng.api.upgrades.Upgrades;
import appeng.core.definitions.AEItems;
import appeng.core.localization.GuiText;
import cn.dancingsnow.neoecoae.NeoECOAE;
import cn.dancingsnow.neoecoae.api.ECOCellModels;
import cn.dancingsnow.neoecoae.items.ECOStorageCellItem;
import com.tterrag.registrate.util.entry.ItemEntry;


import java.util.ArrayList;
import java.util.List;

public final class MegaCellsIntegration {
    private final List<MegaExternalCell> externalCells = new ArrayList<>();

    public void apply() {
        NEMegaCellTypes.register();
        NEMegaItems.register();
        NEMegaBaseItems.register();
        registerExternalCells();

        registerDeferredModels();
        NeoECOAE.afterRegistration(this::initUpgrades);
    }

    public void applyClient() {
        registerExternalCells();
        registerResolvedModels();
    }

    private void initUpgrades() {
        String group = GuiText.StorageCells.getTranslationKey();
        for (ItemEntry<? extends ECOStorageCellItem> cell : allCells()) {
            if (cell.get() == NEMegaItems.ECO_MEGA_LONG_BULK_CELL.get()) {
                continue;
            }
            Upgrades.add(AEItems.FUZZY_CARD.asItem(), cell, 1, group);
            Upgrades.add(AEItems.INVERTER_CARD, cell, 1, group);
            Upgrades.add(AEItems.VOID_CARD, cell, 1, group);
        }
        Upgrades.add(NEMegaItems.ECO_MEGA_UPGRADE_CARD, NEMegaItems.ECO_MEGA_LONG_BULK_CELL, 1, group);
    }

    private List<ItemEntry<? extends ECOStorageCellItem>> allCells() {
        List<ItemEntry<? extends ECOStorageCellItem>> cells = new ArrayList<>(List.of(
            NEMegaItems.ECO_MEGA_ITEM_CELL_4G, NEMegaItems.ECO_MEGA_FLUID_CELL_4G,
            NEMegaItems.ECO_MEGA_LONG_BULK_CELL
        ));
        cells.addAll(NEMegaBaseItems.cells());
        for (MegaExternalCell externalCell : externalCells) cells.add(externalCell.cell());
        return cells;
    }

    private void registerDeferredModels() {
        registerCellModel(NEMegaItems.ECO_MEGA_ITEM_CELL_4G, "item", "l9", false);
        registerCellModel(NEMegaItems.ECO_MEGA_FLUID_CELL_4G, "fluid", "l9", false);
        registerCellModel(
                NEMegaItems.ECO_MEGA_LONG_BULK_CELL,
                "block/cell/storage_cell_l9_bulk_item",
                false);
        registerExternalModels(false);
    }

    private void registerResolvedModels() {
        registerCellModel(NEMegaItems.ECO_MEGA_ITEM_CELL_4G, "item", "l9", true);
        registerCellModel(NEMegaItems.ECO_MEGA_FLUID_CELL_4G, "fluid", "l9", true);
        registerCellModel(
                NEMegaItems.ECO_MEGA_LONG_BULK_CELL,
                "block/cell/storage_cell_l9_bulk_item",
                true);
        registerExternalModels(true);
    }

    private void registerExternalCells() {
        if (cn.dancingsnow.neoecoae.platform.NEPlatform.isLoaded("appbot")) {
            addExternalCells("mana", NEMegaExternalItems.registerMana());
        }
    }

    private void addExternalCells(String family, List<ItemEntry<ECOStorageCellItem>> cells) {
        for (int i = 0; i < cells.size(); i++) {
            externalCells.add(new MegaExternalCell(cells.get(i), family, "l9"));
        }
    }

    private void registerExternalModels(boolean resolved) {
        for (MegaExternalCell externalCell : externalCells) {
            var model = NeoECOAE.id(
                "block/cell/storage_cell_mega_" + externalCell.tier() + "_" + externalCell.family());
            if (resolved) {
                ECOCellModels.register(externalCell.cell().get(), model);
            } else {
                ECOCellModels.register(externalCell.cell(), model);
            }
        }
    }

    private static void registerCellModel(ItemEntry<? extends ECOStorageCellItem> cell, String family, String tier, boolean resolved) {
        registerCellModel(cell, "block/cell/storage_cell_mega_" + tier + "_" + family, resolved);
    }

    private static void registerCellModel(ItemEntry<? extends ECOStorageCellItem> cell, String modelPath, boolean resolved) {
        var model = NeoECOAE.id(modelPath);
        if (resolved) {
            ECOCellModels.register(cell.get(), model);
        } else {
            ECOCellModels.register(cell, model);
        }
    }

    private record MegaExternalCell(ItemEntry<ECOStorageCellItem> cell, String family, String tier) {
    }
}
