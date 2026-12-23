package cn.dancingsnow.neoecoae.network;

import cn.dancingsnow.neoecoae.NeoECOAE;
import cn.dancingsnow.neoecoae.platform.NEPlatform;
import cn.dancingsnow.neoecoae.platform.network.NEPacketContext;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientLoginNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;

/** Client half of {@link ECONetwork}; never loaded by a dedicated server. */
@Environment(EnvType.CLIENT)
public final class ECOClientNetwork {
    private ECOClientNetwork() {}

    public static void register() {
        ClientLoginNetworking.registerGlobalReceiver(ECONetwork.HANDSHAKE, (client, handler, buffer, listeners) -> {
            var reply = PacketByteBufs.create();
            reply.writeUtf(ECONetwork.protocolVersion(NEPlatform.version(NeoECOAE.MOD_ID)));
            return CompletableFuture.completedFuture(reply);
        });
        for (var message : ECONetwork.CLIENTBOUND.values()) {
            ClientPlayNetworking.registerGlobalReceiver(message.id(), (client, handler, buffer, sender) ->
                message.receive(buffer, new NEPacketContext(() -> client.player, client)));
        }
    }

    static void send(Object packet) {
        var message = ECONetwork.serverboundMessage(packet);
        ClientPlayNetworking.send(message.id(), message.encode(packet));
    }
}
