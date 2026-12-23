package cn.dancingsnow.neoecoae.event;

import cn.dancingsnow.neoecoae.api.me.planning.ECOPlanningResultRegistry;
import cn.dancingsnow.neoecoae.api.storage.ECOStorageCells;
import cn.dancingsnow.neoecoae.grid.storage.infinite.ECOInfiniteStorageDomains;
import cn.dancingsnow.neoecoae.blocks.entity.crafting.PatternBusUpdateScheduler;
import cn.dancingsnow.neoecoae.grid.crafting.pattern.NetGrowthPatternValidationRegistry;
import cn.dancingsnow.neoecoae.grid.storage.cell.ECOCellMutationBatch;
import cn.dancingsnow.neoecoae.grid.storage.StoragePerformance;
import cn.dancingsnow.neoecoae.multiblock.network.NELogicalNetworkManager;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;


public final class ECOStorageLifecycleEvents {
    private ECOStorageLifecycleEvents() {
    }

    /**
     * Release integrated-server state. World data, including infinite domains, was already saved by vanilla shutdown.
     */
    public static void onServerStopping(MinecraftServer server) {
        ECOCellMutationBatch.clearThreadState();
        ECOCellMutationBatch.drainRetries();
        try { cn.dancingsnow.neoecoae.grid.storage.persistence.ECOStorageRepository.flush(server); }
        catch (RuntimeException failure) { org.slf4j.LoggerFactory.getLogger(ECOStorageLifecycleEvents.class)
            .error("ECO shutdown checkpoint failed; vanilla world save will retry dirty records", failure); }
    }

    public static void onServerStopped(MinecraftServer server) {
        try { StoragePerformance.writeConfiguredReport(); }
        catch (java.io.IOException failure) { org.slf4j.LoggerFactory.getLogger(ECOStorageLifecycleEvents.class)
            .warn("Cannot write requested storage performance report", failure); }
        StoragePerformance.reset();
        cn.dancingsnow.neoecoae.integration.ae2.keyreuse.KeyReuse.invalidate();

        PatternBusUpdateScheduler.clear(server);
        NELogicalNetworkManager.clearAll();
        ECOPlanningResultRegistry.clear();
        NetGrowthPatternValidationRegistry.clear();
        ECOCellMutationBatch.clearThreadState();
        ECOCellMutationBatch.drainRetries();
        ECOStorageCells.clearRuntimeState();
        ECOInfiniteStorageDomains.onServerStopped(server);
        cn.dancingsnow.neoecoae.grid.storage.persistence.ECOStorageRepository.stopped(server);
    }

    public static void onLevelUnload(ServerLevel level) { NELogicalNetworkManager.clear(level); }

    public static void onServerTickStart(MinecraftServer server) { StoragePerformance.beginTick(); }

    public static void onServerTickEnd(MinecraftServer server) {
        for (ServerLevel level : server.getAllLevels()) {
            NELogicalNetworkManager.tick(level);
        }
        ECOCellMutationBatch.flushDeferred();
        ECOCellMutationBatch.retry();
        cn.dancingsnow.neoecoae.grid.storage.persistence.ECOStorageRepository.tick(server, server.getTickCount());
        PatternBusUpdateScheduler.tick(server);
        if (cn.dancingsnow.neoecoae.platform.NEPlatform.isDevelopment()) {
            ECOCellMutationBatch.assertClean();
        }
        StoragePerformance.endTick();
    }
}
