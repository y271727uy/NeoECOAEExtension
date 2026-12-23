package cn.dancingsnow.neoecoae.client.rendering;

import cn.dancingsnow.neoecoae.client.model.EmissiveQuad;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.FaceBakery;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Applies world lighting to the transformed models baked into a section by fixed renderers. */
final class FixedModelLighting implements MultiBufferSource {
    private static final int STRIDE = DefaultVertexFormat.BLOCK.getIntegerSize();
    private static final int NORMAL = 7;

    private final MultiBufferSource delegate;
    private final Matrix4f inverseBlockPose;
    private final PoseStack.Pose blockPose;
    private final BlockAndTintGetter level;
    private final BlockPos pos;
    private final BlockState state;
    private final boolean ambientOcclusion;
    private final RandomSource random = RandomSource.create(42);
    private final Map<RenderType, VertexConsumer> buffers = new IdentityHashMap<>();

    FixedModelLighting(BlockAndTintGetter level, BlockPos pos, BlockState state, PoseStack.Pose blockPose,
                       MultiBufferSource delegate) {
        this.delegate = delegate;
        var snapshot = new PoseStack();
        snapshot.last().pose().set(blockPose.pose());
        snapshot.last().normal().set(blockPose.normal());
        this.blockPose = snapshot.last();
        this.level = level;
        this.pos = pos.immutable();
        this.state = state;
        this.inverseBlockPose = new Matrix4f(blockPose.pose()).invert();
        this.ambientOcclusion = Minecraft.useAmbientOcclusion();
    }

    @Override
    public VertexConsumer getBuffer(RenderType renderType) {
        return buffers.computeIfAbsent(renderType, layer -> new ForwardingVertexConsumer(delegate.getBuffer(layer)) {
            @Override
            public void putBulkData(PoseStack.Pose pose, BakedQuad quad, float[] brightness, float red, float green,
                                    float blue, int[] lights, int overlay, boolean readColor) {
                emit(parent, pose, quad, brightness, red, green, blue, overlay, readColor);
            }
        });
    }

    private void emit(VertexConsumer output, PoseStack.Pose pose, BakedQuad quad, float[] brightness,
                      float red, float green, float blue, int overlay, boolean readColor) {
        // Lighting needs block-local positions and world-facing normals. The draw pose also
        // contains the section translation, which must not influence the light samples.
        int[] vertices = transform(quad.getVertices(), new Matrix4f(inverseBlockPose).mul(pose.pose()));
        var local = new BakedQuad(vertices, quad.getTintIndex(), FaceBakery.calculateFacing(vertices), quad.getSprite(), quad.isShade());
        if (quad instanceof EmissiveQuad) {
            float shade = level.getShade(local.getDirection(), quad.isShade());
            float[] shaded = new float[4];
            for (int vertex = 0; vertex < 4; vertex++) shaded[vertex] = brightness[vertex] * shade;
            int[] full = new int[4];
            Arrays.fill(full, LightTexture.FULL_BRIGHT);
            output.putBulkData(blockPose, local, shaded, red, green, blue, full, overlay, readColor);
            return;
        }
        boolean smooth = ambientOcclusion && !(quad instanceof UnoccludedQuad);
        var renderer = Minecraft.getInstance().getBlockRenderer().getModelRenderer();
        for (var part : BlockGridQuads.split(local, brightness)) {
            BlockPos samplePos = pos.offset(part.origin());
            BlockState sampleState = part.origin().equals(BlockPos.ZERO) ? state : level.getBlockState(samplePos);
            // Vanilla lights the single quad; its result is moved onto the quad that is really drawn.
            var sampler = new ForwardingVertexConsumer(output) {
                @Override
                public void putBulkData(PoseStack.Pose samplePose, BakedQuad sample, float[] computed, float tintRed,
                                        float tintGreen, float tintBlue, int[] lights, int sampleOverlay, boolean sampleColor) {
                    float[] shaded = new float[4];
                    for (int vertex = 0; vertex < 4; vertex++) shaded[vertex] = part.brightness()[vertex] * computed[vertex];
                    parent.putBulkData(blockPose, part.quad(), shaded, red, green, blue, lights, overlay, readColor);
                }
            };
            var sample = new SingleQuadModel(part.localQuad());
            var samplePose = new PoseStack();
            if (smooth) renderer.tesselateWithAO(level, sample, sampleState, samplePos, samplePose, sampler, false,
                random, 42, OverlayTexture.NO_OVERLAY);
            else renderer.tesselateWithoutAO(level, sample, sampleState, samplePos, samplePose, sampler, false,
                random, 42, OverlayTexture.NO_OVERLAY);
        }
    }

    private static int[] transform(int[] source, Matrix4f transform) {
        int[] vertices = source.clone();
        var normals = new Matrix3f(transform).invert().transpose();
        var vector = new Vector3f();
        for (int vertex = 0; vertex < 4; vertex++) {
            int offset = vertex * STRIDE;
            transform.transformPosition(vector.set(Float.intBitsToFloat(vertices[offset]),
                Float.intBitsToFloat(vertices[offset + 1]), Float.intBitsToFloat(vertices[offset + 2])));
            vertices[offset] = Float.floatToRawIntBits(vector.x);
            vertices[offset + 1] = Float.floatToRawIntBits(vector.y);
            vertices[offset + 2] = Float.floatToRawIntBits(vector.z);
            int normal = vertices[offset + NORMAL];
            if ((normal & 0xFFFFFF) == 0) continue;
            normals.transform(vector.set((byte) normal, (byte) (normal >> 8), (byte) (normal >> 16))).normalize();
            vertices[offset + NORMAL] = normal & 0xFF000000 | Math.round(vector.x * 127) & 0xFF
                | (Math.round(vector.y * 127) & 0xFF) << 8 | (Math.round(vector.z * 127) & 0xFF) << 16;
        }
        return vertices;
    }

    private record SingleQuadModel(BakedQuad quad) implements BakedModel {
        @Override public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random) {
            return side == null ? List.of(quad) : List.of();
        }
        @Override public boolean useAmbientOcclusion() { return true; }
        @Override public boolean isGui3d() { return true; }
        @Override public boolean usesBlockLight() { return true; }
        @Override public boolean isCustomRenderer() { return false; }
        @Override public TextureAtlasSprite getParticleIcon() { return quad.getSprite(); }
        @Override public ItemTransforms getTransforms() { return ItemTransforms.NO_TRANSFORMS; }
        @Override public ItemOverrides getOverrides() { return ItemOverrides.EMPTY; }
    }
}
