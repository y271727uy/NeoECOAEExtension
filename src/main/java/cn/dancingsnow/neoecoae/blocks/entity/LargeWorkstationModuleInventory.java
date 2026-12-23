package cn.dancingsnow.neoecoae.blocks.entity;

import appeng.api.inventories.BaseInternalInventory;
import cn.dancingsnow.neoecoae.recipe.LargeWorkstationModule;
import net.minecraft.world.item.ItemStack;

/** One persistent upgrade card, separate from recipe inputs and speed upgrades. */
final class LargeWorkstationModuleInventory extends BaseInternalInventory {
    private final Runnable changed;
    private ItemStack card = ItemStack.EMPTY;

    LargeWorkstationModuleInventory(Runnable changed) { this.changed = changed; }

    @Override
    public int size() { return 1; }

    @Override
    public int getSlotLimit(int slot) { return 1; }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) { return LargeWorkstationModule.isUpgradeCard(stack); }

    /** Restores a saved card without announcing a change. */
    void load(ItemStack saved) { card = saved; }

    @Override
    public ItemStack getStackInSlot(int slot) { return card; }

    @Override
    public void setItemDirect(int slot, ItemStack stack) {
        if (!stack.isEmpty() && (!isItemValid(slot, stack) || stack.getCount() > 1)) {
            throw new IllegalArgumentException("A workstation module slot holds one upgrade card");
        }
        card = stack;
        changed.run();
    }
}
