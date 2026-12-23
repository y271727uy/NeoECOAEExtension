package cn.dancingsnow.neoecoae.mixins.ae2.crafting;

import appeng.api.networking.IGridNode;
import appeng.me.service.helpers.NetworkCraftingProviders;
import cn.dancingsnow.neoecoae.grid.crafting.execution.dispatch.ECOProviderStateSnapshot;
import java.util.Map;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = NetworkCraftingProviders.class)
public abstract class NetworkCraftingProvidersMixin implements ECOProviderStateSnapshot.Container {
    @Shadow
    @Final
    private Map<IGridNode, ?> craftingProviders;

    @Unique
    private long neoecoae$providerRevision;

    @Inject(method = {"addProvider", "removeProvider"}, at = @At("RETURN"))
    private void neoecoae$providersChanged(IGridNode node, CallbackInfo callback) {
        neoecoae$providerRevision++;
    }

    @Override
    public long neoecoae$providerRevision() {
        return neoecoae$providerRevision;
    }

    @Override
    public @Nullable ECOProviderStateSnapshot neoecoae$nodeState(@Nullable IGridNode node) {
        return node == null ? null : (ECOProviderStateSnapshot) craftingProviders.get(node);
    }
}
