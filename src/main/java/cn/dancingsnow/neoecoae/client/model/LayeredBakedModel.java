package cn.dancingsnow.neoecoae.client.model;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.renderer.v1.RendererAccess;
import net.fabricmc.fabric.api.renderer.v1.material.BlendMode;
import net.fabricmc.fabric.api.renderer.v1.material.RenderMaterial;
import net.fabricmc.fabric.api.renderer.v1.model.ForwardingBakedModel;
import net.fabricmc.fabric.api.renderer.v1.model.ModelHelper;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Several models drawn as one, each in its own render layer, with light-emitting faces drawn unshaded. */
public final class LayeredBakedModel extends ForwardingBakedModel {
    /** {@link BlendMode#DEFAULT} uses the layer the block is registered for. */
    public record Part(BakedModel model, BlendMode layer) {}

    private final List<Part> parts;
    private final TextureAtlasSprite particle;
    private final ItemTransforms transforms;

    public LayeredBakedModel(List<Part> parts, TextureAtlasSprite particle, ItemTransforms transforms) {
        this.parts = List.copyOf(parts);
        this.wrapped = parts.get(0).model();
        this.particle = particle;
        this.transforms = transforms;
    }

    /** Wraps a model whose light-emitting faces need their own material; returns any other model unchanged. */
    static BakedModel withEmissiveFaces(BakedModel model) {
        var random = RandomSource.create(42);
        for (int face = 0; face <= ModelHelper.NULL_FACE_ID; face++) {
            for (var quad : model.getQuads(null, ModelHelper.faceFromIndex(face), random)) {
                if (quad instanceof EmissiveQuad) {
                    return new LayeredBakedModel(List.of(new Part(model, BlendMode.DEFAULT)),
                        model.getParticleIcon(), model.getTransforms());
                }
            }
        }
        return model;
    }

    public List<Part> parts() { return parts; }

    @Override public boolean isVanillaAdapter() { return false; }
    @Override public TextureAtlasSprite getParticleIcon() { return particle; }
    @Override public ItemTransforms getTransforms() { return transforms; }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction face, RandomSource random) {
        if (parts.size() == 1) return super.getQuads(state, face, random);
        List<BakedQuad> quads = new ArrayList<>();
        for (Part part : parts) quads.addAll(part.model().getQuads(state, face, random));
        return quads;
    }

    @Override
    public void emitBlockQuads(BlockAndTintGetter level, BlockState state, BlockPos pos,
                               Supplier<RandomSource> random, RenderContext context) {
        emit(state, random, context);
    }

    @Override
    public void emitItemQuads(ItemStack stack, Supplier<RandomSource> random, RenderContext context) {
        emit(null, random, context);
    }

    private void emit(@Nullable BlockState state, Supplier<RandomSource> random, RenderContext context) {
        var emitter = context.getEmitter();
        for (Part part : parts) {
            var plain = material(part.layer(), false);
            var emissive = material(part.layer(), true);
            for (int index = 0; index <= ModelHelper.NULL_FACE_ID; index++) {
                Direction face = ModelHelper.faceFromIndex(index);
                for (var quad : part.model().getQuads(state, face, random.get())) {
                    emitter.fromVanilla(quad, quad instanceof EmissiveQuad ? emissive : plain, face).emit();
                }
            }
        }
    }

    private static RenderMaterial material(BlendMode layer, boolean emissive) {
        return RendererAccess.INSTANCE.getRenderer().materialFinder().blendMode(layer).emissive(emissive)
            .ambientOcclusion(emissive ? TriState.FALSE : TriState.DEFAULT).find();
    }
}
