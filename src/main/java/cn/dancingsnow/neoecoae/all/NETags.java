package cn.dancingsnow.neoecoae.all;

import cn.dancingsnow.neoecoae.NeoECOAE;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;

public class NETags {
    public static final class Items {
        public static final TagKey<Item> IRON_DUST = common("iron_dusts");
        public static final TagKey<Item> SKY_STONE_DUST = common("sky_stone_dusts");

        public static final TagKey<Item> ALUMINUM_ORE = common("aluminum_ores");
        public static final TagKey<Item> RAW_ALUMINUM_STORAGE_BLOCK = common("raw_aluminum_blocks");
        public static final TagKey<Item> ALUMINUM_STORAGE_BLOCK = common("aluminum_blocks");
        public static final TagKey<Item> ALUMINUM_RAW = common("raw_aluminum_ores");
        public static final TagKey<Item> ALUMINUM_INGOT = common("aluminum_ingots");
        public static final TagKey<Item> ALUMINUM_DUST = common("aluminum_dusts");

        public static final TagKey<Item> TUNGSTEN_ORE = common("tungsten_ores");
        public static final TagKey<Item> RAW_TUNGSTEN_STORAGE_BLOCK = common("raw_tungsten_blocks");
        public static final TagKey<Item> TUNGSTEN_STORAGE_BLOCK = common("tungsten_blocks");
        public static final TagKey<Item> TUNGSTEN_RAW = common("raw_tungsten_ores");
        public static final TagKey<Item> TUNGSTEN_INGOT = common("tungsten_ingots");
        public static final TagKey<Item> TUNGSTEN_DUST = common("tungsten_dusts");

        public static final TagKey<Item> ALUMINUM_ALLOY_STORAGE_BLOCK = common("aluminum_alloy_blocks");
        public static final TagKey<Item> ALUMINUM_ALLOY_INGOT = common("aluminum_alloy_ingots");
        public static final TagKey<Item> ALUMINUM_ALLOY_DUST = common("aluminum_alloy_dusts");

        public static final TagKey<Item> BLACK_TUNGSTEN_ALLOY_STORAGE_BLOCK = common("black_tungsten_alloy_blocks");
        public static final TagKey<Item> BLACK_TUNGSTEN_ALLOY_INGOT = common("black_tungsten_alloy_ingots");
        public static final TagKey<Item> BLACK_TUNGSTEN_ALLOY_DUST = common("black_tungsten_alloy_dusts");

        public static final TagKey<Item> OBSIDIAN_INGOT = common("obsidian_ingots");
        public static final TagKey<Item> DATA_CRYSTAL = common("data_crystal");

        public static final TagKey<Item> ENERGIZED_CRYSTAL = common("energized_crystal");
        public static final TagKey<Item> ENERGIZED_CRYSTAL_DUST = common("energized_crystal_dusts");
        public static final TagKey<Item> ENERGIZED_CRYSTAL_BLOCK = common("energized_crystal_blocks");

        public static final TagKey<Item> ENERGIZED_FLUIX_CRYSTAL = common("energized_fluix_crystal");
        public static final TagKey<Item> ENERGIZED_FLUIX_CRYSTAL_DUST = common("energized_fluix_crystal_dusts");
        public static final TagKey<Item> ENERGIZED_FLUIX_CRYSTAL_BLOCK = common("energized_fluix_crystal_blocks");

        // 用于制作水晶锭的基底
        public static final TagKey<Item> CRYSTAL_INGOT_BASE = mod("crystal_ingot_base");
        // 用于制作超导锭的基底
        public static final TagKey<Item> SUPERCONDUCTIVE_INGOT_BASE = mod("superconductive_ingot_base");
        public static final TagKey<Item> INFINITE_CELL_COMPONENTS = mod("infinite_cell_components");

        private static TagKey<Item> mod(String path) {
            return TagKey.create(Registries.ITEM, NeoECOAE.id(path));
        }

        private static TagKey<Item> common(String path) {
            return TagKey.create(Registries.ITEM, new ResourceLocation("c", path));
        }
    }

    public static final class Blocks {
        public static final TagKey<Block> BUDDING = common("budding");

        public static final TagKey<Block> ALUMINUM_ORE = common("aluminum_ores");
        public static final TagKey<Block> RAW_ALUMINUM_STORAGE_BLOCK = common("raw_aluminum_blocks");
        public static final TagKey<Block> ALUMINUM_STORAGE_BLOCK = common("aluminum_blocks");

        public static final TagKey<Block> TUNGSTEN_ORE = common("tungsten_ores");
        public static final TagKey<Block> RAW_TUNGSTEN_STORAGE_BLOCK = common("raw_tungsten_blocks");
        public static final TagKey<Block> TUNGSTEN_STORAGE_BLOCK = common("tungsten_blocks");

        public static final TagKey<Block> ALUMINUM_ALLOY_STORAGE_BLOCK = common("aluminum_alloy_blocks");
        public static final TagKey<Block> BLACK_TUNGSTEN_ALLOY_STORAGE_BLOCK = common("black_tungsten_alloy_blocks");

        public static final TagKey<Block> ENERGIZED_CRYSTAL_STORAGE_BLOCK = common("energized_crystal_blocks");
        public static final TagKey<Block> ENERGIZED_FLUIX_CRYSTAL_BLOCK = common("energized_fluix_crystal_blocks");

        private static TagKey<Block> mod(String path) {
            return TagKey.create(Registries.BLOCK, NeoECOAE.id(path));
        }

        private static TagKey<Block> common(String path) {
            return TagKey.create(Registries.BLOCK, new ResourceLocation("c", path));
        }
    }

    public static final class Fluids {
        public static final TagKey<Fluid> STEAM = common("steam");

        private static TagKey<Fluid> mod(String path) {
            return TagKey.create(Registries.FLUID, NeoECOAE.id(path));
        }

        private static TagKey<Fluid> common(String path) {
            return TagKey.create(Registries.FLUID, new ResourceLocation("c", path));
        }
    }
}
