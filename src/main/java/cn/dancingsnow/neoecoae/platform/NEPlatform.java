package cn.dancingsnow.neoecoae.platform;

import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import org.jetbrains.annotations.Nullable;

/** Loader queries shared by gameplay code. */
public final class NEPlatform {
    private static final ResourceLocation FORGET_SERVER = new ResourceLocation("neoecoae", "forget_server");
    private static volatile @Nullable MinecraftServer currentServer;

    private NEPlatform() {}

    /** Must run before any other lifecycle listener of this mod, so those already see the current server. */
    public static void initialize() {
        ServerLifecycleEvents.SERVER_STARTING.register(server -> currentServer = server);
        // Our own stopped handlers still need the server, so forget it after the default phase.
        ServerLifecycleEvents.SERVER_STOPPED.addPhaseOrdering(Event.DEFAULT_PHASE, FORGET_SERVER);
        ServerLifecycleEvents.SERVER_STOPPED.register(FORGET_SERVER, server -> currentServer = null);
    }

    public static @Nullable MinecraftServer currentServer() { return currentServer; }

    public static boolean isClient() { return FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT; }

    public static boolean isDevelopment() { return FabricLoader.getInstance().isDevelopmentEnvironment(); }

    public static boolean isLoaded(String mod) { return FabricLoader.getInstance().isModLoaded(mod); }

    /** The version of a mod that is known to be installed. */
    public static String version(String mod) {
        return FabricLoader.getInstance().getModContainer(mod).orElseThrow()
            .getMetadata().getVersion().getFriendlyString();
    }
}
