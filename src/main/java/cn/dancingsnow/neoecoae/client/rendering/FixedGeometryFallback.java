package cn.dancingsnow.neoecoae.client.rendering;

import cn.dancingsnow.neoecoae.platform.NEPlatform;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Sodium replaces the native chunk compiler and offers no way to add block entity geometry to a section on 1.20.1.
 * With it installed, installed cells and pipes are drawn every frame by an ordinary block entity renderer.
 */
public final class FixedGeometryFallback {
    private FixedGeometryFallback() {}

    public static <T extends BlockEntity> void register(BlockEntityType<T> type) {
        if (!NEPlatform.isLoaded("sodium")) return;
        BlockEntityRenderers.register(type, context -> (blockEntity, partialTick, pose, buffers, light, overlay) -> {
            var level = blockEntity.getLevel() == null ? Minecraft.getInstance().level : blockEntity.getLevel();
            FixedBlockEntityRenderers.render(level, blockEntity, partialTick, pose, buffers, light, overlay, blockEntity.getBlockPos());
        });
    }
}
