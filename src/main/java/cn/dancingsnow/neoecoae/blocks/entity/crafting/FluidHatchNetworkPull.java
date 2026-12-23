package cn.dancingsnow.neoecoae.blocks.entity.crafting;

import cn.dancingsnow.neoecoae.integration.ae2.keyreuse.ECOKeyFactory;

import appeng.api.config.Actionable;
import appeng.api.networking.energy.IEnergySource;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEFluidKey;
import appeng.api.storage.MEStorage;
import appeng.api.storage.StorageHelper;
import cn.dancingsnow.neoecoae.platform.nbt.NEStacks;
import cn.dancingsnow.neoecoae.util.NEFluidTank;
import org.jetbrains.annotations.Nullable;

/** Reconcile a configured stock target once per second, following GTM's ME input hatch model. */
final class FluidHatchNetworkPull {
    private FluidHatchNetworkPull() {}

    static void sync(NEFluidTank tank, @Nullable AEFluidKey selected, long target,
        MEStorage network, IEnergySource energy, IActionSource source) {
        if (target < 0) return;
        long stored = tank.getFluidAmount();
        if (stored > 0) {
            AEFluidKey current = ECOKeyFactory.fluid(tank.getFluid());
            long excess = !current.equals(selected) ? stored : Math.max(0, stored - target);
            if (excess > 0) {
                long returned = network.insert(current, excess, Actionable.MODULATE, source);
                if (returned > 0) tank.drain(returned, false);
                // Preserve fluid the network could not accept, and retry next second.
                if (returned < excess) return;
            }
        }
        if (selected == null || target <= tank.getFluidAmount()) return;
        long extracted = StorageHelper.poweredExtraction(energy, network, selected,
            target - tank.getFluidAmount(), source);
        if (extracted > 0) tank.fill(NEStacks.fluid(selected, extracted), false);
    }
}
