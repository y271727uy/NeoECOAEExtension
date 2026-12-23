package cn.dancingsnow.neoecoae.all;


import cn.dancingsnow.neoecoae.recipe.CoolingRecipe;
import cn.dancingsnow.neoecoae.recipe.IntegratedWorkingStationRecipe;
import cn.dancingsnow.neoecoae.recipe.LargeIntegratedWorkingStationRecipe;
import cn.dancingsnow.neoecoae.recipe.StorageCellDisassemblyRecipe;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import com.google.common.base.Suppliers;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public class NERecipeTypes {
    private static final String MOD_ID = "neoecoae";
    private static final List<Supplier<?>> ENTRIES = new ArrayList<>();



    public static final Supplier<RecipeType<CoolingRecipe>> COOLING = registerRecipe("cooling");
    public static final Supplier<RecipeSerializer<CoolingRecipe>> COOLING_SERIALIZER = serializer(
        "cooling",
        CoolingRecipe.Serializer::new
    );

    public static final Supplier<RecipeType<IntegratedWorkingStationRecipe>> INTEGRATED_WORKING_STATION = registerRecipe("integrated_working_station");
    public static final Supplier<RecipeSerializer<IntegratedWorkingStationRecipe>> INTEGRATED_WORKING_STATION_SERIALIZER = serializer(
        "integrated_working_station",
        IntegratedWorkingStationRecipe.Serializer::new
    );

    public static final Supplier<RecipeType<LargeIntegratedWorkingStationRecipe>> LARGE_INTEGRATED_WORKING_STATION = registerRecipe("large_integrated_working_station");
    public static final Supplier<RecipeSerializer<LargeIntegratedWorkingStationRecipe>> LARGE_INTEGRATED_WORKING_STATION_SERIALIZER = serializer(
        "large_integrated_working_station",
        LargeIntegratedWorkingStationRecipe.Serializer::new
    );

    public static final Supplier<RecipeType<StorageCellDisassemblyRecipe>> CELL_DISASSEMBLY = registerRecipe("storage_cell_disassembly");
    public static final Supplier<RecipeSerializer<StorageCellDisassemblyRecipe>> CELL_DISASSEMBLY_SERIALIZER = serializer(
        "storage_cell_disassembly", StorageCellDisassemblyRecipe.Serializer::new);

    private static <T> Supplier<T> entry(Registry<? super T> registry, String name, Supplier<T> factory) {
        Supplier<T> entry = Suppliers.memoize(() -> Registry.register(registry, new ResourceLocation(MOD_ID, name), factory.get()));
        ENTRIES.add(entry);
        return entry;
    }

    private static <T extends Recipe<?>> Supplier<RecipeSerializer<T>> serializer(String name, Supplier<RecipeSerializer<T>> factory) {
        return entry(BuiltInRegistries.RECIPE_SERIALIZER, name, factory);
    }

    private static <T extends Recipe<?>> Supplier<RecipeType<T>> registerRecipe(String name) {
        return entry(BuiltInRegistries.RECIPE_TYPE, name, () -> new RecipeType<>() {
            @Override
            public String toString() {
                return MOD_ID + ":" + name;
            }
        });
    }

    public static void register() {
        ENTRIES.forEach(Supplier::get);
    }
}
