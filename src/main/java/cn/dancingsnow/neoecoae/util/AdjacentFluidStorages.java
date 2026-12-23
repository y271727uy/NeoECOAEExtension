package cn.dancingsnow.neoecoae.util;

import java.util.EnumMap;
import net.fabricmc.fabric.api.lookup.v1.block.BlockApiCache;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/** Cached lookups of the fluid storages touching one block entity. Unloaded neighbours are never loaded. */
public final class AdjacentFluidStorages {
    private final EnumMap<Direction, BlockApiCache<Storage<FluidVariant>, Direction>> sides = new EnumMap<>(Direction.class);

    @Nullable
    private Storage<FluidVariant> find(ServerLevel level, BlockPos origin, Direction face) {
        BlockPos target = origin.relative(face);
        if (!level.hasChunkAt(target)) return null;
        return sides.computeIfAbsent(face, ignored -> BlockApiCache.create(FluidStorage.SIDED, level, target))
            .find(face.getOpposite());
    }

    /** @return whether any fluid moved from the neighbour into the tank */
    public boolean pull(ServerLevel level, BlockPos origin, Direction face, NEFluidTank tank) {
        Storage<FluidVariant> source = find(level, origin, face);
        return source != null && StorageUtil.move(source, tank, variant -> true, tank.getSpace(), null) > 0;
    }

    /** @return whether any fluid moved from the tank into the neighbour */
    public boolean push(ServerLevel level, BlockPos origin, Direction face, NEFluidTank tank) {
        Storage<FluidVariant> target = find(level, origin, face);
        return target != null && StorageUtil.move(tank, target, variant -> true, tank.getFluidAmount(), null) > 0;
    }
}
