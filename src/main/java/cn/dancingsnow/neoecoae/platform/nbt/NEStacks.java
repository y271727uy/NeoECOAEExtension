package cn.dancingsnow.neoecoae.platform.nbt;
import appeng.api.stacks.AEFluidKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import io.github.fabricators_of_create.porting_lib.fluids.FluidStack;
public final class NEStacks {
    private NEStacks(){}
    public static ItemStack read(HolderLookup.Provider registries,CompoundTag tag){return ItemStack.of(tag);}
    public static CompoundTag save(ItemStack stack,HolderLookup.Provider registries){return stack.isEmpty()?new CompoundTag():stack.save(new CompoundTag());}
    public static CompoundTag save(FluidStack stack,HolderLookup.Provider registries){return stack.writeToNBT(new CompoundTag());}
    public static FluidStack withAmount(FluidStack stack, long amount) {
        if (stack.isEmpty() || amount <= 0) return FluidStack.EMPTY;
        var copy = stack.copy();
        copy.setAmount(amount);
        return copy;
    }
    public static FluidStack fluid(AEFluidKey key,long amount){return new FluidStack(key.toVariant(),amount);}
    public static boolean sameFluid(FluidStack left,FluidStack right){return left.isFluidEqual(right);}
}
