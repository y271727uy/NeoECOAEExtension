package cn.dancingsnow.neoecoae.util;

import io.github.fabricators_of_create.porting_lib.fluids.FluidStack;
import io.github.fabricators_of_create.porting_lib.transfer.TransferUtil;
import io.github.fabricators_of_create.porting_lib.transfer.fluid.FluidTank;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.nbt.CompoundTag;

/**
 * A single-fluid tank measured in droplets (81,000 per bucket). It is a regular Fabric fluid storage; the
 * {@code fill}/{@code drain} methods are for machine logic that is not already running a transaction.
 */
public class NEFluidTank extends FluidTank {
    public NEFluidTank(long capacity) { super(capacity); }

    public NEFluidTank(long capacity, Predicate<FluidStack> validator) { super(capacity, validator); }

    /** @return the droplets accepted, or that would be accepted when simulating */
    public long fill(FluidStack resource, boolean simulate) {
        if (resource.isEmpty()) return 0;
        try (Transaction transaction = TransferUtil.getTransaction()) {
            long inserted = insert(resource.getType(), resource.getAmount(), transaction);
            if (!simulate) transaction.commit();
            return inserted;
        }
    }

    public FluidStack drain(FluidStack resource, boolean simulate) {
        return resource.isEmpty() || !getFluid().isFluidEqual(resource)
            ? FluidStack.EMPTY : drain(resource.getAmount(), simulate);
    }

    public FluidStack drain(long maxDrain, boolean simulate) {
        if (maxDrain <= 0 || isEmpty()) return FluidStack.EMPTY;
        FluidVariant drained = getResource();
        try (Transaction transaction = TransferUtil.getTransaction()) {
            long extracted = extract(drained, maxDrain, transaction);
            if (!simulate) transaction.commit();
            return extracted == 0 ? FluidStack.EMPTY : new FluidStack(drained, extracted);
        }
    }

    /** Replaces the contents outside any transaction. The stack is copied. */
    @Override
    public void setFluid(FluidStack fluid) {
        replace(fluid);
        onContentsChanged();
    }

    private void replace(FluidStack fluid) {
        FluidStack contents = fluid.isEmpty() ? FluidStack.EMPTY : fluid.copy();
        variant = contents.getType();
        amount = contents.getAmount();
        stack = contents;
    }

    /** Capacity follows the machine's structure and upgrades, so it is never persisted. */
    @Override
    public CompoundTag writeToNBT(CompoundTag tag) {
        return getFluid().writeToNBT(tag);
    }

    /** Loading is not a content change: the block entity may not be in a level yet. */
    @Override
    public NEFluidTank readFromNBT(CompoundTag tag) {
        replace(FluidStack.loadFluidStackFromNBT(tag));
        return this;
    }
}
