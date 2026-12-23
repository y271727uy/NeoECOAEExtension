package cn.dancingsnow.neoecoae.mixins;

import cn.dancingsnow.neoecoae.platform.mixin.CraftingPlanningInjectionInfo;
import java.util.List;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.mixin.injection.struct.InjectionInfo;

public final class ECOMixinLoadConfig implements IMixinConfigPlugin {
    private static final String MIXIN_PACKAGE = "cn.dancingsnow.neoecoae.mixins";
    private static final Set<String> AE2_VERSION_CHECKED = Set.of(
        "ae2.accessor.PrecisePriorityListAccessor",
        "ae2.storage.DelegatingStorageListingMixin",
        "ae2.storage.MEInventoryHandlerListingMixin",
        "ae2.storage.TerminalSnapshotCounterMixin"
    );

    @Override
    public void onLoad(String mixinPackage) {
        if (MIXIN_PACKAGE.equals(mixinPackage)) {
            InjectionInfo.register(CraftingPlanningInjectionInfo.class);
        }
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        String mixin = mixinClassName.substring(MIXIN_PACKAGE.length() + 1);
        if (AE2_VERSION_CHECKED.contains(mixin) || mixin.startsWith("ae2.key.")) {
            return FabricLoader.getInstance().getModContainer("ae2")
                .filter(mod -> mod.getMetadata().getVersion().getFriendlyString().equals("15.4.11")).isPresent();
        }
        if (mixin.startsWith("jei.client.")) return isLoaded("jei");
        if (mixin.startsWith("merequester.")) return isLoaded("merequester");
        if (mixin.startsWith("ae2wtlib.")) return isLoaded("ae2wtlib");
        if (mixin.startsWith("extendedae.")) return isLoaded("extendedae");
        if (mixin.equals("ae2.storage.NetworkStoragePerformanceMixin")) {
            return Boolean.getBoolean("neoecoae.storagePerformance");
        }
        return true;
    }

    private static boolean isLoaded(String mod) {
        return FabricLoader.getInstance().isModLoaded(mod);
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
