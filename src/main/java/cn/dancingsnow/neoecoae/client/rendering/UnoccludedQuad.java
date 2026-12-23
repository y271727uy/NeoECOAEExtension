package cn.dancingsnow.neoecoae.client.rendering;

import net.minecraft.client.renderer.block.model.BakedQuad;

/** Marks a quad of a model without ambient occlusion for {@link FixedModelLighting}. */
public final class UnoccludedQuad extends BakedQuad {
    public UnoccludedQuad(BakedQuad source) {
        super(source.getVertices(), source.getTintIndex(), source.getDirection(), source.getSprite(), source.isShade());
    }
}
