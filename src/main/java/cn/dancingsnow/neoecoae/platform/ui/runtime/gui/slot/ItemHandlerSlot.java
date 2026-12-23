package cn.dancingsnow.neoecoae.platform.ui.runtime.gui.slot;

import appeng.api.inventories.InternalInventory;
import java.util.Objects;
import java.util.function.Predicate;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** A menu slot that reads and writes one slot of a machine inventory. */
public class ItemHandlerSlot extends Slot {
    private static final SimpleContainer NO_CONTAINER = new SimpleContainer(0);
    private final InternalInventory inventory;
    private Predicate<Player> canTake = player -> true;

    public ItemHandlerSlot(InternalInventory inventory, int index) {
        super(NO_CONTAINER, index, 0, 0);
        this.inventory = inventory;
    }

    public ItemHandlerSlot setCanTake(Predicate<Player> predicate) {
        canTake = Objects.requireNonNull(predicate);
        return this;
    }

    public InternalInventory getInventory() { return inventory; }

    @Override public ItemStack getItem() { return inventory.getStackInSlot(getContainerSlot()); }

    @Override public boolean mayPlace(ItemStack stack) {
        return !stack.isEmpty() && inventory.isItemValid(getContainerSlot(), stack);
    }

    @Override public void set(ItemStack stack) {
        inventory.setItemDirect(getContainerSlot(), stack);
        setChanged();
    }

    @Override public void setChanged() {}
    @Override public void onQuickCraft(ItemStack oldStack, ItemStack newStack) {}
    @Override public int getMaxStackSize() { return inventory.getSlotLimit(getContainerSlot()); }

    @Override public int getMaxStackSize(ItemStack stack) {
        return Math.min(getMaxStackSize(), stack.getMaxStackSize());
    }

    @Override public boolean mayPickup(Player player) {
        return canTake.test(player) && !inventory.extractItem(getContainerSlot(), 1, true).isEmpty();
    }

    @Override public ItemStack remove(int amount) { return inventory.extractItem(getContainerSlot(), amount, false); }
}
