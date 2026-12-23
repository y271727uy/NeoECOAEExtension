package cn.dancingsnow.neoecoae.data.worldgen;

import java.util.List;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

/** Adds the End ores to the vanilla End biomes. */
public final class NEBiomeModifiers {
    private NEBiomeModifiers() {}

    public static void register() {
        var end = BiomeSelectors.includeByKey(Biomes.THE_END, Biomes.END_HIGHLANDS, Biomes.END_MIDLANDS,
            Biomes.SMALL_END_ISLANDS, Biomes.END_BARRENS);
        for (ResourceKey<PlacedFeature> ore : List.of(NEPlacedFeatures.ORE_ALUMINUM, NEPlacedFeatures.ORE_ALUMINUM_SMALL,
                NEPlacedFeatures.ORE_TUNGSTEN, NEPlacedFeatures.ORE_TUNGSTEN_SMALL)) {
            BiomeModifications.addFeature(end, GenerationStep.Decoration.UNDERGROUND_ORES, ore);
        }
    }
}
