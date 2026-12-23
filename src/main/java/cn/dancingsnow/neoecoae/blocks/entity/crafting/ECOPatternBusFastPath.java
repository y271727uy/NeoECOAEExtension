package cn.dancingsnow.neoecoae.blocks.entity.crafting;

import appeng.api.crafting.IPatternDetails;
import appeng.api.stacks.KeyCounter;
import appeng.blockentity.crafting.IMolecularAssemblerSupportedPattern;
import cn.dancingsnow.neoecoae.api.me.ECOFastPathFacade;
import cn.dancingsnow.neoecoae.grid.crafting.execution.fastpath.classify.ECORecipeClassifier;
import java.util.UUID;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * Batch entry for external callers of the pattern bus. The caller already extracted a homogeneous batch and
 * owns energy accounting; this only reports how many of those copies the F-series host actually accepted.
 */
final class ECOPatternBusFastPath {
    private static final ECOFastPathFacade.EnergyAccount ALLOCATED_ENERGY = amount -> new ECOFastPathFacade.Reservation() {
        @Override
        public void commit() {}

        @Override
        public void refund() {}
    };

    private ECOPatternBusFastPath() {}

    /** Fills every currently free FX lane that can accept this pattern, not just the highest-ranked worker. */
    static long drain(ECOCraftingPatternBusBlockEntity bus, IPatternDetails pattern,
            KeyCounter[] oneCopy, long maxCraft, Level level, @Nullable UUID jobId) {
        if (maxCraft <= 0L) return 0L;
        long leftover = maxCraft;
        while (leftover > 0L) {
            var batch = ECOFastPathFacade.prepareAllocated(bus, pattern, oneCopy, leftover, level, jobId);
            if (batch == null) break;
            long accepted = batch.craftCount();
            if (accepted <= 0L || accepted > leftover) break;
            if (!batch.submit(ALLOCATED_ENERGY)) {
                break;
            }
            leftover -= accepted;
        }
        return leftover;
    }

    static boolean eligible(ECOCraftingPatternBusBlockEntity bus, IPatternDetails pattern) {
        if (bus.isBusy() || !(pattern instanceof IMolecularAssemblerSupportedPattern)) return false;
        return ECORecipeClassifier.classify(pattern).supported();
    }
}
