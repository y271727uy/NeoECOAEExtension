package cn.dancingsnow.neoecoae.integration;

/** Optional pattern capabilities are registered here rather than enumerated by the planner. */
public final class ECOPatternIntegrations {
    private static boolean initialized;

    private ECOPatternIntegrations() {}

    public static synchronized void initialize() {
        if (initialized) return;
        cn.dancingsnow.neoecoae.grid.crafting.execution.cpu.ECOProcessingMonitor.initialize();
        cn.dancingsnow.neoecoae.integration.ae2.ECORemoteProviderLocator.initialize();
        initialized = true;
    }
}
