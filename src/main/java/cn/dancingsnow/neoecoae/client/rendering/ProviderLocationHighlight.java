package cn.dancingsnow.neoecoae.client.rendering;

import appeng.client.render.overlay.OverlayRenderType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;

/** Short-lived provider outlines, using AE2's visible and occluded overlay render types. */

public final class ProviderLocationHighlight {
    private static final Map<Location, Long> LOCATIONS = new HashMap<>();
    record Location(ResourceKey<Level> dimension, BlockPos position, Direction side) {}

    private ProviderLocationHighlight() {}

    public static void register() {
        WorldRenderEvents.END.register(ProviderLocationHighlight::render);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, minecraft) -> LOCATIONS.clear());
    }

    public static void show(CompoundTag source) {
        var dimension = ResourceLocation.tryParse(source.getString("dimension"));
        if (dimension == null) return;
        var position = BlockPos.of(source.getLong("position"));
        var side = source.contains("side") ? Direction.byName(source.getString("side")) : null;
        LOCATIONS.put(new Location(ResourceKey.create(Registries.DIMENSION, dimension), position, side),
            System.currentTimeMillis() + 8_000);
    }

    static List<Location> active(ResourceKey<Level> dimension, long now) {
        LOCATIONS.values().removeIf(expires -> expires <= now);
        return LOCATIONS.keySet().stream().filter(location -> location.dimension().equals(dimension)).toList();
    }

    private static void render(WorldRenderContext context) {
        var minecraft = Minecraft.getInstance();
        if (minecraft.level == null) return;
        var locations = active(minecraft.level.dimension(), System.currentTimeMillis());
        if (locations.isEmpty()) return;
        var buffers = minecraft.renderBuffers().bufferSource();
        var visible = OverlayRenderType.getBlockHilightLine();
        // This pose already holds the camera rotation.
        var pose = context.matrixStack();
        var position = context.camera().getPosition();
        pose.pushPose();
        try {

            pose.translate(-position.x, -position.y, -position.z);
            for (var location : locations) {
                var box = new AABB(location.position()).inflate(0.002);
                LevelRenderer.renderLineBox(pose, buffers.getBuffer(visible), box, 0.78F, 0.65F, 1F, 1F);
            }
        } finally {
            pose.popPose();
        }
        buffers.endBatch(visible);
    }

}
