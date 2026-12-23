package cn.dancingsnow.neoecoae.mixins.minecraft;

import cn.dancingsnow.neoecoae.grid.crafting.execution.worker.lifecycle.ECOCraftingJobLifecycle;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProgressListener;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Fabric API has no level-save event on 1.20.1. */
@Mixin(ServerLevel.class)
abstract class ServerLevelSaveMixin {
    @Inject(method = "save", at = @At("TAIL"))
    private void neoecoae$checkpointJobs(@Nullable ProgressListener progress, boolean flush, boolean skipSave, CallbackInfo ci) {
        if (!skipSave) ECOCraftingJobLifecycle.onLevelSave((ServerLevel) (Object) this);
    }
}
