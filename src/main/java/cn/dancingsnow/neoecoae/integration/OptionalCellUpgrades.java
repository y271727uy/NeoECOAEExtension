package cn.dancingsnow.neoecoae.integration;

import appeng.api.upgrades.Upgrades;
import appeng.core.definitions.AEItems;
import appeng.core.localization.GuiText;
import cn.dancingsnow.neoecoae.items.ECOStorageCellItem;
import com.tterrag.registrate.util.entry.ItemEntry;
import cn.dancingsnow.neoecoae.NeoECOAE;

import java.util.List;

public final class OptionalCellUpgrades {
    private OptionalCellUpgrades() {
    }

    public static void register(List<? extends ItemEntry<? extends ECOStorageCellItem>> cells) {
        NeoECOAE.afterRegistration(() -> {
            String group = GuiText.StorageCells.getTranslationKey();
            for (ItemEntry<? extends ECOStorageCellItem> cell : cells) {
                Upgrades.add(AEItems.FUZZY_CARD.asItem(), cell, 1, group);
                Upgrades.add(AEItems.INVERTER_CARD, cell, 1, group);
                Upgrades.add(AEItems.VOID_CARD, cell, 1, group);
            }
        });
    }
}
