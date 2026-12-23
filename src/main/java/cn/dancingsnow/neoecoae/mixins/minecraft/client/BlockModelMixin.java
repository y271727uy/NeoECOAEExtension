package cn.dancingsnow.neoecoae.mixins.minecraft.client;

import cn.dancingsnow.neoecoae.client.model.EmissiveQuad;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockModel.class)
public abstract class BlockModelMixin {
    @ModifyReturnValue(method = "bakeFace", at = @At("RETURN"))
    private static BakedQuad neoecoae$bakeFaceLight(BakedQuad quad, BlockElement element, BlockElementFace face,
                                                    TextureAtlasSprite sprite, Direction direction, ModelState state,
                                                    ResourceLocation location) {
        return face instanceof EmissiveQuad.Face ? new EmissiveQuad(quad) : quad;
    }
}
