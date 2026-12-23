package cn.dancingsnow.neoecoae.client.model;

import cn.dancingsnow.neoecoae.NeoECOAE;
import cn.dancingsnow.neoecoae.all.NEBlocks;
import cn.dancingsnow.neoecoae.api.ECOCellModels;
import cn.dancingsnow.neoecoae.blocks.ECOIntegratedWorkingStation;
import cn.dancingsnow.neoecoae.blocks.NEBlock;
import cn.dancingsnow.neoecoae.client.all.NEBuiltinModels;
import cn.dancingsnow.neoecoae.client.all.NEExtraModels;
import cn.dancingsnow.neoecoae.api.workstation.ECOWorkstationModules;
import com.google.gson.JsonObject;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.UnaryOperator;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelModifier;
import net.fabricmc.fabric.api.client.model.loading.v1.PreparableModelLoadingPlugin;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** Extra models, the Forge model formats used by this mod's assets, and the wrappers of formed multiblocks. */
public final class NEModelLoading {
    private NEModelLoading() {}

    public static void register() {
        PreparableModelLoadingPlugin.register(
            (resources, executor) -> CompletableFuture.supplyAsync(() -> CompositeModel.find(resources, NeoECOAE.MOD_ID), executor),
            NEModelLoading::initialize);
    }

    private static void initialize(Map<ResourceLocation, JsonObject> composites, ModelLoadingPlugin.Context context) {
        context.addModels(NEExtraModels.all());
        context.addModels(ECOCellModels.getDeferredModels().values());
        context.addModels(ECOCellModels.DEFAULT_MODEL);
        for (var module : ECOWorkstationModules.registered()) {
            if (module.idleModel() != null) context.addModels(module.idleModel());
            if (module.workingModel() != null) context.addModels(module.workingModel());
        }

        context.resolveModel().register(resolving -> {
            var builtin = NEBuiltinModels.getUnbakedModel(resolving.id());
            if (builtin != null) return builtin;
            var composite = composites.get(resolving.id());
            return composite == null ? null : CompositeModel.parse(composite);
        });

        Map<ResourceLocation, UnaryOperator<BakedModel>> wrappers = new HashMap<>();
        wrapFormed(wrappers, NEBlock.FORMED, CoolingControllerBakedModel::new,
            NEBlocks.COMPUTATION_COOLING_CONTROLLER_L4.get(), NEBlocks.COMPUTATION_COOLING_CONTROLLER_L6.get(),
            NEBlocks.COMPUTATION_COOLING_CONTROLLER_L9.get());
        wrapFormed(wrappers, ECOIntegratedWorkingStation.FORMED, WorkstationModuleBakedModel::new,
            NEBlocks.INTEGRATED_WORKING_STATION.get());
        context.modifyModelAfterBake().register(ModelModifier.WRAP_PHASE, (model, baking) -> {
            if (model == null) return null;
            var wrapper = wrappers.get(baking.id());
            if (wrapper != null) return wrapper.apply(model);
            // Only vanilla's plain models hold faces of their own; other mods' models may not be readable yet.
            return model instanceof SimpleBakedModel ? LayeredBakedModel.withEmissiveFaces(model) : model;
        });
    }

    private static void wrapFormed(Map<ResourceLocation, UnaryOperator<BakedModel>> wrappers, BooleanProperty formed,
                                   UnaryOperator<BakedModel> wrapper, Block... blocks) {
        for (Block block : blocks) {
            for (var state : block.getStateDefinition().getPossibleStates()) {
                if (state.getValue(formed)) wrappers.put(BlockModelShaper.stateToModelLocation(state), wrapper);
            }
        }
    }
}
