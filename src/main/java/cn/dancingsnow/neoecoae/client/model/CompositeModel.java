package cn.dancingsnow.neoecoae.client.model;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.fabricmc.fabric.api.renderer.v1.material.BlendMode;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.jetbrains.annotations.Nullable;

/** Reads the {@code forge:composite} model format, which Fabric has no loader for. */
final class CompositeModel implements UnbakedModel {
    private record Child(BlockModel model, BlendMode layer) {}

    /** The composite itself without its children; supplies the item transforms and the particle. */
    private final BlockModel shell;
    private final List<Child> children;

    private CompositeModel(BlockModel shell, List<Child> children) {
        this.shell = shell;
        this.children = children;
    }

    /** Finds every composite model of a namespace, including models that only name a composite as their parent. */
    static Map<ResourceLocation, JsonObject> find(ResourceManager resources, String namespace) {
        Map<ResourceLocation, JsonObject> models = new HashMap<>();
        resources.listResources("models", id -> id.getNamespace().equals(namespace) && id.getPath().endsWith(".json"))
            .forEach((id, resource) -> {
                try (var reader = resource.openAsReader()) {
                    var path = id.getPath();
                    models.put(id.withPath(path.substring("models/".length(), path.length() - ".json".length())),
                        JsonParser.parseReader(reader).getAsJsonObject());
                } catch (IOException exception) {
                    throw new UncheckedIOException(exception);
                }
            });
        Map<ResourceLocation, JsonObject> composites = new HashMap<>();
        models.forEach((id, json) -> {
            JsonObject source = json;
            while (source != null && !isComposite(source)) {
                source = source.has("parent") && !source.has("elements")
                    ? models.get(new ResourceLocation(source.get("parent").getAsString())) : null;
            }
            if (source != null) composites.put(id, source);
        });
        return composites;
    }

    private static boolean isComposite(JsonObject json) {
        return json.has("loader") && json.get("loader").getAsString().equals("forge:composite");
    }

    static CompositeModel parse(JsonObject json) {
        JsonObject shell = json.deepCopy();
        shell.remove("loader");
        shell.remove("children");
        List<Child> children = new ArrayList<>();
        for (var entry : json.getAsJsonObject("children").entrySet()) {
            JsonObject child = entry.getValue().getAsJsonObject();
            children.add(new Child(BlockModel.fromString(child.toString()),
                child.has("render_type") ? layer(child.get("render_type").getAsString()) : BlendMode.DEFAULT));
        }
        return new CompositeModel(BlockModel.fromString(shell.toString()), children);
    }

    private static BlendMode layer(String name) {
        return switch (new ResourceLocation(name).getPath()) {
            case "solid" -> BlendMode.SOLID;
            case "cutout" -> BlendMode.CUTOUT;
            case "cutout_mipped" -> BlendMode.CUTOUT_MIPPED;
            case "translucent" -> BlendMode.TRANSLUCENT;
            default -> throw new IllegalArgumentException("Unknown render type " + name);
        };
    }

    @Override
    public Collection<ResourceLocation> getDependencies() {
        var dependencies = new LinkedHashSet<>(shell.getDependencies());
        for (Child child : children) dependencies.addAll(child.model().getDependencies());
        return dependencies;
    }

    @Override
    public void resolveParents(Function<ResourceLocation, UnbakedModel> models) {
        shell.resolveParents(models);
        for (Child child : children) child.model().resolveParents(models);
    }

    @Override
    public @Nullable BakedModel bake(ModelBaker baker, Function<Material, TextureAtlasSprite> sprites,
                                     ModelState state, ResourceLocation location) {
        List<LayeredBakedModel.Part> parts = new ArrayList<>();
        for (Child child : children) {
            parts.add(new LayeredBakedModel.Part(child.model().bake(baker, sprites, state, location), child.layer()));
        }
        return new LayeredBakedModel(parts, sprites.apply(shell.getMaterial("particle")), shell.getTransforms());
    }
}
