package cn.dancingsnow.neoecoae.blocks.entity.storage;

import appeng.api.inventories.InternalInventory;
import net.minecraft.world.item.ItemStack;

final class ECOStorageComponentSlot {
    private final ECOStorageSystemBlockEntity host;
    ECOStorageComponentSlot(ECOStorageSystemBlockEntity host) { this.host = host; }

    InternalInventory componentItemHandler(InternalInventory delegate) {
        return new InternalInventory() {
            @Override public int size() { return delegate.size(); }
            @Override public ItemStack getStackInSlot(int slot) {
                ItemStack stack = delegate.getStackInSlot(slot);
                return stack.isEmpty() ? ItemStack.EMPTY : new ItemStack(stack.getItem(), stack.getCount());
            }
            @Override public void setItemDirect(int slot, ItemStack stack) {
                if (!host.isInfiniteComponentSlotReadOnly() && slot == 0
                    && (stack.isEmpty() || ECOStorageSystemBlockEntity.isInfiniteComponent(stack))
                    && (stack.getCount() >= delegate.getStackInSlot(slot).getCount() || host.canExtractInfiniteComponents()))
                    delegate.setItemDirect(slot, stack);
            }
            @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
                return isItemValid(slot, stack) ? delegate.insertItem(slot, stack, simulate) : stack;
            }
            @Override public ItemStack extractItem(int slot, int amount, boolean simulate) {
                return slot == 0 && host.canExtractInfiniteComponents() ? delegate.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
            }
            @Override public int getSlotLimit(int slot) { return delegate.getSlotLimit(slot); }
            @Override public boolean isItemValid(int slot, ItemStack stack) {
                return !host.isInfiniteComponentSlotReadOnly() && slot == 0 && ECOStorageSystemBlockEntity.isInfiniteComponent(stack) && delegate.isItemValid(slot, stack);
            }
        };
    }
}
