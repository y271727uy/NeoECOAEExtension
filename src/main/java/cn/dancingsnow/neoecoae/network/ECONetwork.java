package cn.dancingsnow.neoecoae.network;

import cn.dancingsnow.neoecoae.NeoECOAE;
import cn.dancingsnow.neoecoae.platform.NEPlatform;
import cn.dancingsnow.neoecoae.platform.network.NEPacketContext;
import cn.dancingsnow.neoecoae.platform.network.NEStreamCodec;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerLoginConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerLoginNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public final class ECONetwork {
    static final ResourceLocation HANDSHAKE = NeoECOAE.id("protocol");
    static final Map<Class<?>, Message<?>> CLIENTBOUND = new HashMap<>();
    private static final Map<Class<?>, Message<?>> SERVERBOUND = new HashMap<>();

    private ECONetwork() {}

    record Message<P>(ResourceLocation id, NEStreamCodec<FriendlyByteBuf, P> codec,
            BiConsumer<P, NEPacketContext> handler) {
        @SuppressWarnings("unchecked")
        FriendlyByteBuf encode(Object packet) {
            FriendlyByteBuf buffer = PacketByteBufs.create();
            codec.encode(buffer, (P) packet);
            return buffer;
        }

        /** Decodes on the network thread; the handler schedules its own main-thread work. */
        void receive(FriendlyByteBuf buffer, NEPacketContext context) {
            handler.accept(codec.decode(buffer), context);
        }
    }

    public static void register() {
        clientbound("menu_chunk", ECOMenuChunkS2CPacket.class,
            ECOMenuChunkS2CPacket.STREAM_CODEC, ECOMenuChunkS2CPacket::handle);
        serverbound("big_order_start", ECOBigOrderStartC2SPacket.class,
            ECOBigOrderStartC2SPacket.STREAM_CODEC, ECOBigOrderStartC2SPacket::handle);
        clientbound("big_order_progress", ECOBigOrderProgressS2CPacket.class,
            ECOBigOrderProgressS2CPacket.STREAM_CODEC, ECOBigOrderProgressS2CPacket::handle);
        serverbound("force_craft_start", ECOForceCraftStartFlagC2SPacket.class,
            ECOForceCraftStartFlagC2SPacket.STREAM_CODEC, ECOForceCraftStartFlagC2SPacket::handle);
        serverbound("import_bookmarks", ECOImportJeiBookmarksC2SPacket.class,
            ECOImportJeiBookmarksC2SPacket.STREAM_CODEC, ECOImportJeiBookmarksC2SPacket::handle);
        clientbound("compression_sync", ECOCompressionSyncS2CPacket.class,
            ECOCompressionSyncS2CPacket.STREAM_CODEC, ECOCompressionSyncS2CPacket::handle);
        clientbound("crafting_job_network", ECOCraftingJobNetworkS2CPacket.class,
            ECOCraftingJobNetworkS2CPacket.STREAM_CODEC, ECOCraftingJobNetworkS2CPacket::handle);

        // LDLib menu bindings can change between releases without changing our payload codecs.
        // Require the same ECO release before entering play, where those menus can be opened.
        String protocol = protocolVersion(NEPlatform.version(NeoECOAE.MOD_ID));
        ServerLoginConnectionEvents.QUERY_START.register((handler, server, sender, synchronizer) ->
            sender.sendPacket(HANDSHAKE, PacketByteBufs.empty()));
        ServerLoginNetworking.registerGlobalReceiver(HANDSHAKE,
            (server, handler, understood, buffer, synchronizer, sender) -> {
                String client = understood ? buffer.readUtf() : "missing";
                if (!client.equals(protocol)) {
                    handler.disconnect(Component.literal(
                        "NeoECOAE version mismatch: server " + protocol + ", client " + client));
                }
            });
    }

    private static <P> void clientbound(String name, Class<P> type, NEStreamCodec<FriendlyByteBuf, P> codec,
            BiConsumer<P, NEPacketContext> handler) {
        CLIENTBOUND.put(type, new Message<>(NeoECOAE.id(name), codec, handler));
    }

    private static <P> void serverbound(String name, Class<P> type, NEStreamCodec<FriendlyByteBuf, P> codec,
            BiConsumer<P, NEPacketContext> handler) {
        var message = new Message<>(NeoECOAE.id(name), codec, handler);
        SERVERBOUND.put(type, message);
        ServerPlayNetworking.registerGlobalReceiver(message.id(), (server, player, listener, buffer, sender) ->
            message.receive(buffer, new NEPacketContext(() -> player, server)));
    }

    static Message<?> serverboundMessage(Object packet) { return SERVERBOUND.get(packet.getClass()); }

    /** Client only. */
    public static void sendToServer(Object packet) { ECOClientNetwork.send(packet); }

    public static void sendToPlayer(ServerPlayer player, Object packet) {
        var message = CLIENTBOUND.get(packet.getClass());
        ServerPlayNetworking.send(player, message.id(), message.encode(packet));
    }

    public static void sendToAllPlayers(Object packet) {
        for (ServerPlayer player : NEPlatform.currentServer().getPlayerList().getPlayers()) sendToPlayer(player, packet);
    }

    static String protocolVersion(String modVersion) {
        // Version 14 separates deferred supply consent from the existing force-start flag.
        return "14/" + modVersion;
    }
}
