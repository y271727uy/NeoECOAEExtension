package cn.dancingsnow.neoecoae.util;

import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.item.base.SingleStackStorage;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Exposes a cell slot to pipes. The host only sees the swap once the outermost transaction commits, so a simulated
 * transfer never unmounts a cell from its network.
 */
public final class CellHostStorage extends SingleStackStorage {
    private final ICellHost host;
    @Nullable
    private ItemStack pending;

    public CellHostStorage(ICellHost host) { this.host = host; }

    private ItemStack installed() {
        ItemStack cell = host.getCellStack();
        return cell == null ? ItemStack.EMPTY : cell;
    }

    @Override protected ItemStack getStack() { return pending == null ? installed() : pending; }
    @Override protected void setStack(ItemStack stack) { pending = stack == installed() ? null : stack; }
    @Override protected int getCapacity(ItemVariant variant) { return 1; }

    @Override protected boolean canInsert(ItemVariant variant) {
        return host.canExtractCell() && host.isItemValid(variant.toStack());
    }

    @Override protected boolean canExtract(ItemVariant variant) { return host.canExtractCell(); }

    @Override protected void onFinalCommit() {
        ItemStack next = pending;
        pending = null;
        if (next == null || ItemStack.matches(next, installed())) return;
        host.setCellStack(next.isEmpty() ? null : next);
        if (!ItemStack.matches(next, installed())) {
            throw new IllegalStateException("The cell host refused a committed cell transfer");
        }
    }
}
