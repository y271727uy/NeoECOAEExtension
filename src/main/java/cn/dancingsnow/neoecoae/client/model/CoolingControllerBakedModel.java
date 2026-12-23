package cn.dancingsnow.neoecoae.client.model;

import cn.dancingsnow.neoecoae.client.rendering.UnoccludedQuad;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.renderer.v1.material.BlendMode;
import net.fabricmc.fabric.api.renderer.v1.model.ForwardingBakedModel;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.chunk.RenderChunkRegion;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

/** Keeps the resource-pack model, but emits formed cooling geometry through the section lighting path. */
public final class CoolingControllerBakedModel extends ForwardingBakedModel {
    private static final Direction[] DIRECTIONS = Direction.values();

    public CoolingControllerBakedModel(BakedModel original) {
        this.wrapped = original;
    }

    @Override public boolean isVanillaAdapter() { return false; }

    @Override
    public void emitBlockQuads(BlockAndTintGetter level, BlockState state, BlockPos pos,
                               Supplier<RandomSource> random, RenderContext context) {
        // The native chunk compiler adds this geometry in renderFixed. Previews, breaking overlays
        // and replacement chunk compilers draw the model the ordinary way.
        if (!(level instanceof RenderChunkRegion)) super.emitBlockQuads(level, state, pos, random, context);
    }

    public static void renderFixed(BakedModel model, BlockState state, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        var blockLayer = ItemBlockRenderTypes.getChunkRenderType(state);
        var source = model instanceof CoolingControllerBakedModel cooling ? cooling.wrapped : model;
        if (source instanceof LayeredBakedModel layered) {
            for (var part : layered.parts()) {
                render(part.model(), state, pose, buffers.getBuffer(
                    part.layer() == BlendMode.DEFAULT ? blockLayer : part.layer().blockRenderLayer), light, overlay);
            }
        } else {
            render(source, state, pose, buffers.getBuffer(blockLayer), light, overlay);
        }
    }

    private static void render(BakedModel model, BlockState state, PoseStack pose, VertexConsumer buffer, int light, int overlay) {
        RandomSource random = RandomSource.create(42);
        boolean ambientOcclusion = model.useAmbientOcclusion();
        for (int side = 0; side <= DIRECTIONS.length; side++) {
            random.setSeed(42);
            Direction direction = side == DIRECTIONS.length ? null : DIRECTIONS[side];
            for (BakedQuad quad : model.getQuads(state, direction, random)) {
                buffer.putBulkData(pose.last(), ambientOcclusion || quad instanceof EmissiveQuad ? quad : new UnoccludedQuad(quad),
                    1, 1, 1, light, overlay);
            }
        }
    }
}
