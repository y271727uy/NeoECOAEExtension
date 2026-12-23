package cn.dancingsnow.neoecoae.api.integration;

import cn.dancingsnow.neoecoae.config.NELogConfig;
import cn.dancingsnow.neoecoae.platform.NEPlatform;
import com.google.common.collect.Multimap;
import com.google.common.collect.MultimapBuilder;
import lombok.extern.slf4j.Slf4j;

import java.util.function.Consumer;

/** Fabric has no annotation scan data, so optional integrations are listed by class name and linked only when loaded. */
@Slf4j
public class IntegrationManager {
    private static final String INTEGRATIONS = "cn.dancingsnow.neoecoae.integration.";

    private final Multimap<String, IntegrationInstance> instances = MultimapBuilder.linkedHashKeys().linkedHashSetValues().build();

    public void compileContent() {
        register("appbot", INTEGRATIONS + "appbot.AppBotaniaIntegration");

        register("megacells", INTEGRATIONS + "megacells.MegaCellsIntegration");
    }

    public void register(String modid, String className) {
        instances.put(modid, new IntegrationInstance(modid, className));
    }

    public void load(String modid) {
        load(modid, false);
    }

    public void loadClient(String modid) {
        load(modid, true);
    }

    private void load(String modid, boolean client) {
        for (IntegrationInstance instance : instances.get(modid)) {
            instance.newInstance();
            if (NELogConfig.AUXILIARY_DEBUG) log.debug("Loading {}integration {} for {}.", client ? "client " : "", instance.instance(), modid);
            if (client) {
                instance.invokeClient();
            } else {
                instance.invoke();
            }
        }
    }

    public void loadAllIntegrations() {
        loadAll(this::load);
    }

    public void loadAllClientIntegrations() {
        loadAll(this::loadClient);
    }

    private void loadAll(Consumer<String> loader) {
        for (String key : instances.keySet()) {
            if (NEPlatform.isLoaded(key)) loader.accept(key);
        }
    }
}
