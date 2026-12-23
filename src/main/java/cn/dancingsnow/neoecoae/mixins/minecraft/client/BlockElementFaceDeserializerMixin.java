package cn.dancingsnow.neoecoae.mixins.minecraft.client;

import cn.dancingsnow.neoecoae.client.model.EmissiveQuad;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import java.lang.reflect.Type;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Fabric ignores the {@code forge_data} face extension that this mod's models use for their lights. */
@Mixin(BlockElementFace.Deserializer.class)
public abstract class BlockElementFaceDeserializerMixin {
    @ModifyReturnValue(
        method = "deserialize(Lcom/google/gson/JsonElement;Ljava/lang/reflect/Type;Lcom/google/gson/JsonDeserializationContext;)Lnet/minecraft/client/renderer/block/model/BlockElementFace;",
        at = @At("RETURN"))
    private BlockElementFace neoecoae$readFaceLight(BlockElementFace face, JsonElement json, Type type,
                                                   JsonDeserializationContext context) {
        var data = json.getAsJsonObject().getAsJsonObject("forge_data");
        return data != null && data.has("block_light") && data.get("block_light").getAsInt() == 15
            ? new EmissiveQuad.Face(face) : face;
    }
}
