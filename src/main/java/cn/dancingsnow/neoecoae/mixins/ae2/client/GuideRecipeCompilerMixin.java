package cn.dancingsnow.neoecoae.mixins.ae2.client;

import appeng.client.guidebook.compiler.PageCompiler;
import appeng.client.guidebook.compiler.tags.RecipeCompiler;
import appeng.client.guidebook.document.block.LytBlock;
import appeng.client.guidebook.document.block.LytBlockContainer;
import appeng.libs.mdast.mdx.model.MdxJsxElementFields;
import appeng.libs.mdast.model.MdAstNode;
import cn.dancingsnow.neoecoae.integration.ae2.guide.WorkstationRecipeBlock;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** AE2 15's guidebook has a fixed list of recipe types; adds this mod's before it reports a missing one. */
@Mixin(value = RecipeCompiler.class)
public abstract class GuideRecipeCompilerMixin {
    private static final String APPEND_ERROR = "Lappeng/client/guidebook/document/block/LytBlockContainer;appendError(Lappeng/client/guidebook/compiler/PageCompiler;Ljava/lang/String;Lappeng/libs/unist/UnistNode;)V";

    @Inject(method = "compile", at = @At(value = "INVOKE", target = APPEND_ERROR, ordinal = 1), cancellable = true)
    private void neoecoae$recipeForItem(PageCompiler compiler, LytBlockContainer parent, MdxJsxElementFields element,
                                        CallbackInfo callback, @Local RecipeManager recipes, @Local Item item) {
        neoecoae$append(parent, element, WorkstationRecipeBlock.forResult(recipes, item), callback);
    }

    @Inject(method = "compile", at = @At(value = "INVOKE", target = APPEND_ERROR, ordinal = 3), cancellable = true)
    private void neoecoae$recipeById(PageCompiler compiler, LytBlockContainer parent, MdxJsxElementFields element,
                                     CallbackInfo callback, @Local Recipe<?> recipe) {
        neoecoae$append(parent, element, WorkstationRecipeBlock.forRecipe(recipe), callback);
    }

    @Unique
    private static void neoecoae$append(LytBlockContainer parent, MdxJsxElementFields element, LytBlock block, CallbackInfo callback) {
        if (block == null) return;
        block.setSourceNode((MdAstNode) element);
        parent.append(block);
        callback.cancel();
    }
}
