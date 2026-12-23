package cn.dancingsnow.neoecoae.client.model;

import cn.dancingsnow.neoecoae.blocks.storage.ECODriveBlock;
import java.util.List;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.renderer.v1.model.ForwardingBakedModel;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Shows the empty or the filled bay, depending on whether the drive holds a cell. */
public class ECODriveBakedModel extends ForwardingBakedModel {
    private final BakedModel driveFullBase;

    protected ECODriveBakedModel(BakedModel base, BakedModel driveFullBase) {
        this.wrapped = base;
        this.driveFullBase = driveFullBase;
    }

    private BakedModel selected(@Nullable BlockState state) {
        return state != null && state.getValue(ECODriveBlock.HAS_CELL) ? driveFullBase : wrapped;
    }

    @Override public boolean isVanillaAdapter() { return wrapped.isVanillaAdapter() && driveFullBase.isVanillaAdapter(); }

    @Override
    public void emitBlockQuads(BlockAndTintGetter level, BlockState state, BlockPos pos,
                               Supplier<RandomSource> random, RenderContext context) {
        selected(state).emitBlockQuads(level, state, pos, random, context);
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random) {
        return selected(state).getQuads(state, side, random);
    }
}
