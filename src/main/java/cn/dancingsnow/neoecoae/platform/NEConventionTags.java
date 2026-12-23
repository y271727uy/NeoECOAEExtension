package cn.dancingsnow.neoecoae.platform;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/** Shared {@code c:} tags, named the way AE2 and Fabric API name them on 1.20.1. */
public final class NEConventionTags {
    private NEConventionTags() {}

    public static final TagKey<Item> MINING_TOOLS = item("mining_tools");
    public static final TagKey<Item> BUDDING_ITEMS = item("budding_blocks"), CLUSTER_ITEMS = item("clusters");
    public static final TagKey<Block> BUDDING_BLOCKS = block("budding_blocks"), CLUSTER_BLOCKS = block("clusters");

    public static final class Items {
        public static final TagKey<Item> ORES = item("ores");
        public static final TagKey<Item> RAW_MATERIALS = item("raw_ores");
        public static final TagKey<Item> STORAGE_BLOCKS = item("storage_blocks");
        public static final TagKey<Item> INGOTS = item("ingots");
        public static final TagKey<Item> INGOTS_IRON = item("iron_ingots");
        public static final TagKey<Item> GEMS = item("gems");
        public static final TagKey<Item> DUSTS = item("dusts");
        public static final TagKey<Item> DUSTS_REDSTONE = item("redstone_dusts");
    }

    public static final class Blocks {
        public static final TagKey<Block> ORES = block("ores");
        public static final TagKey<Block> STORAGE_BLOCKS = block("storage_blocks");
    }

    private static TagKey<Item> item(String name) { return TagKey.create(Registries.ITEM, new ResourceLocation("c", name)); }
    private static TagKey<Block> block(String name) { return TagKey.create(Registries.BLOCK, new ResourceLocation("c", name)); }
}
