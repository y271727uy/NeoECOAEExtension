package cn.dancingsnow.neoecoae.platform.network;

import java.util.concurrent.Executor;
import java.util.function.Supplier;
import net.minecraft.world.entity.player.Player;

/** The sender on the server, or the local player on the client, plus that side's main thread. */
public record NEPacketContext(Supplier<Player> receiver, Executor mainThread) {
    public Player player() { return receiver.get(); }

    public void enqueueWork(Runnable task) {
        mainThread.execute(() -> {
            if (player() != null) task.run();
        });
    }
}
