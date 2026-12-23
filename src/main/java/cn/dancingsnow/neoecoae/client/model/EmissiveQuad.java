package cn.dancingsnow.neoecoae.client.model;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockElementFace;

/** A quad from a model face that carries {@code forge_data} with full light and no ambient occlusion. */
public final class EmissiveQuad extends BakedQuad {
    public EmissiveQuad(BakedQuad source) {
        super(source.getVertices(), source.getTintIndex(), source.getDirection(), source.getSprite(), source.isShade());
        int stride = getVertices().length / 4;
        for (int vertex = 0; vertex < 4; vertex++) getVertices()[vertex * stride + 6] = LightTexture.FULL_BRIGHT;
    }

    /** The parsed form of such a face, recognized again when the face is baked. */
    public static final class Face extends BlockElementFace {
        public Face(BlockElementFace source) {
            super(source.cullForDirection, source.tintIndex, source.texture, source.uv);
        }
    }
}
