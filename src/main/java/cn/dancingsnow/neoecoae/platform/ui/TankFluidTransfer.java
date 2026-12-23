package cn.dancingsnow.neoecoae.platform.ui;

import cn.dancingsnow.neoecoae.util.NEFluidTank;
import com.lowdragmc.lowdraglib.side.fluid.FluidStack;
import com.lowdragmc.lowdraglib.side.fluid.IFluidTransfer;
import java.util.List;
import java.util.function.Supplier;
import org.jetbrains.annotations.NotNull;

/** Shows tanks to LDLib's fluid widgets. Suppliers allow a formed multiblock to swap the tank behind an index. */
public final class TankFluidTransfer implements IFluidTransfer {
    private final List<Supplier<NEFluidTank>> tanks;

    private TankFluidTransfer(List<Supplier<NEFluidTank>> tanks) { this.tanks = tanks; }

    public static TankFluidTransfer of(NEFluidTank tank) { return new TankFluidTransfer(List.of(() -> tank)); }

    @SafeVarargs
    public static TankFluidTransfer of(Supplier<NEFluidTank>... tanks) { return new TankFluidTransfer(List.of(tanks)); }

    public static FluidStack toLdLib(io.github.fabricators_of_create.porting_lib.fluids.FluidStack stack) {
        return stack.isEmpty() ? FluidStack.empty() : FluidStack.create(stack.getFluid(), stack.getAmount(), stack.getTag());
    }

    public static io.github.fabricators_of_create.porting_lib.fluids.FluidStack fromLdLib(FluidStack stack) {
        return stack.isEmpty() ? io.github.fabricators_of_create.porting_lib.fluids.FluidStack.EMPTY
            : new io.github.fabricators_of_create.porting_lib.fluids.FluidStack(stack.getFluid(), stack.getAmount(), stack.getTag());
    }

    private NEFluidTank tank(int index) { return tanks.get(index).get(); }

    @Override public int getTanks() { return tanks.size(); }
    @Override public @NotNull FluidStack getFluidInTank(int index) { return toLdLib(tank(index).getFluid()); }
    @Override public void setFluidInTank(int index, @NotNull FluidStack stack) { tank(index).setFluid(fromLdLib(stack)); }
    @Override public long getTankCapacity(int index) { return tank(index).getCapacity(); }
    @Override public boolean isFluidValid(int index, @NotNull FluidStack stack) { return tank(index).isFluidValid(fromLdLib(stack)); }
    @Override public boolean supportsFill(int index) { return true; }
    @Override public boolean supportsDrain(int index) { return true; }

    // The tank reports its own changes, so notifyChanges is not needed.
    @Override public long fill(int index, FluidStack resource, boolean simulate, boolean notifyChanges) {
        return tank(index).fill(fromLdLib(resource), simulate);
    }

    @Override public @NotNull FluidStack drain(int index, FluidStack resource, boolean simulate, boolean notifyChanges) {
        return toLdLib(tank(index).drain(fromLdLib(resource), simulate));
    }

    /** LDLib's default shrinks the stack returned by {@link #getFluidInTank}, which is only a copy here. */
    @Override public @NotNull FluidStack drain(long maxDrain, boolean simulate, boolean notifyChanges) {
        for (var entry : tanks) {
            var drained = entry.get().drain(maxDrain, simulate);
            if (!drained.isEmpty()) return toLdLib(drained);
        }
        return FluidStack.empty();
    }

    @Override public @NotNull Object createSnapshot() {
        return tanks.stream().map(entry -> entry.get().getFluid().copy()).toList();
    }

    @SuppressWarnings("unchecked")
    @Override public void restoreFromSnapshot(Object snapshot) {
        var contents = (List<io.github.fabricators_of_create.porting_lib.fluids.FluidStack>) snapshot;
        for (int i = 0; i < contents.size(); i++) tank(i).setFluid(contents.get(i));
    }
}
