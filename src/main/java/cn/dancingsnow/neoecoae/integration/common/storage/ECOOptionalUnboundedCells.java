package cn.dancingsnow.neoecoae.integration.common.storage;

import appeng.api.stacks.AEKey;
import appeng.api.storage.cells.StorageCell;
import cn.dancingsnow.neoecoae.integration.extendedae.ECOExtendedAEUnboundedCells;
import cn.dancingsnow.neoecoae.platform.NEPlatform;

import java.util.Set;

public final class ECOOptionalUnboundedCells {
    private ECOOptionalUnboundedCells() {}

    public static void collect(StorageCell cell, Set<AEKey> target) {
        if (cell == null) return;
        if (NEPlatform.isLoaded("extendedae")) ECOExtendedAEUnboundedCells.collect(cell, target);
    }
}
