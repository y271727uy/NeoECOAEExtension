package cn.dancingsnow.neoecoae.config;


import cn.dancingsnow.neoecoae.integration.ae2.keyreuse.KeyReuse;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.common.ForgeConfigSpec;

/** Local performance setting: the wire protocol and equality do not depend on this value. */

public final class KeyReuseConfig {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    static { BUILDER.translation("neoecoae.configuration.keyReuse").push("keyReuse"); }
    private static final ForgeConfigSpec.BooleanValue ENABLED = BUILDER
        .comment("Reuse default resource keys in ECO and supported official AE2 factories. Tags, capabilities, content equality and existing saves remain compatible.",
            "在 ECO 与受支持的官方 AE2 工厂中复用默认资源 key；保留 NBT、能力数据、内容相等语义与旧存档格式。")
        .translation("neoecoae.configuration.keyReuse.enabled")
        .define("enabled", true);
    static { BUILDER.pop(); }
    public static final ForgeConfigSpec SPEC = BUILDER.build();

    private KeyReuseConfig() {}

    public static void apply(ModConfig config) {
        if (config.getSpec() == SPEC) KeyReuse.configure(ENABLED.get());
    }

    public static void unload(ModConfig config) {
        if (config.getSpec() == SPEC) KeyReuse.configure(false);
    }
}
