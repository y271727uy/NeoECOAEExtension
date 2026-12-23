package cn.dancingsnow.neoecoae.mixins.ae2.storage;

import appeng.me.energy.StoredEnergyAmount;
import com.lowdragmc.lowdraglib.syncdata.IContentChangeAware;
import com.lowdragmc.lowdraglib.syncdata.ITagSerializable;
import net.minecraft.nbt.DoubleTag;

import org.jetbrains.annotations.UnknownNullability;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = StoredEnergyAmount.class)
public abstract class StoredEnergyAmountMixin
        implements IContentChangeAware, ITagSerializable<DoubleTag> {
    @Shadow public abstract void setStored(double amount);

    @Shadow public abstract double getAmount();

    @Unique private Runnable neoecoae$onContentsChanged = () -> {};

    @Override
    public @UnknownNullability DoubleTag serializeNBT() {
        return DoubleTag.valueOf(getAmount());
    }

    @Override
    public void deserializeNBT(DoubleTag nbt) {
        setStored(nbt.getAsDouble());
    }

    @Override
    public void setOnContentsChanged(Runnable onContentChanged) {
        neoecoae$onContentsChanged = onContentChanged;
    }

    @Override
    public Runnable getOnContentsChanged() {
        return neoecoae$onContentsChanged;
    }
}
