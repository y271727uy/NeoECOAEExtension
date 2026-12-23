package cn.dancingsnow.neoecoae.client.model;

import cn.dancingsnow.neoecoae.blocks.ECOIntegratedWorkingStation;
import cn.dancingsnow.neoecoae.api.workstation.ECOWorkstationModules;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.blockview.v2.FabricBlockView;
import net.fabricmc.fabric.api.renderer.v1.mesh.MutableQuadView;
import net.fabricmc.fabric.api.renderer.v1.model.ForwardingBakedModel;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.joml.Vector3f;

/** Replaces the formed workstation with the model of an installed addon module; the host supplies the module id. */
public final class WorkstationModuleBakedModel extends ForwardingBakedModel {
    public WorkstationModuleBakedModel(BakedModel original) {
        this.wrapped = original;
    }

    @Override public boolean isVanillaAdapter() { return false; }

    @Override
    public void emitBlockQuads(BlockAndTintGetter level, BlockState state, BlockPos pos,
                               Supplier<RandomSource> random, RenderContext context) {
        var data = ((FabricBlockView) level).getBlockEntityRenderData(pos);
        BakedModel model = data instanceof ResourceLocation module ? selected(state, module) : null;
        if (model == null) {
            super.emitBlockQuads(level, state, pos, random, context);
            return;
        }
        Direction facing = state.getOptionalValue(BlockStateProperties.HORIZONTAL_FACING).orElse(Direction.NORTH);
        int turns = switch (facing) { case EAST -> 1; case SOUTH -> 2; case WEST -> 3; default -> 0; };
        context.pushTransform(quad -> rotate(quad, turns));
        model.emitBlockQuads(level, state, pos, random, context);
        context.popTransform();
    }

    private static BakedModel selected(BlockState state, ResourceLocation id) {
        var module = ECOWorkstationModules.find(id);
        if (module == null) return null;
        boolean working = state.getOptionalValue(ECOIntegratedWorkingStation.WORKING).orElse(false);
        ResourceLocation location = working && module.workingModel() != null ? module.workingModel() : module.idleModel();
        if (location == null) return null;
        var models = Minecraft.getInstance().getModelManager();
        BakedModel model = models.getModel(location);
        return model == models.getMissingModel() ? null : model;
    }

    /** Module models face north; turns them clockwise around the block's vertical axis. */
    private static boolean rotate(MutableQuadView quad, int turns) {
        if (turns == 0) return true;
        var vector = new Vector3f();
        for (int vertex = 0; vertex < 4; vertex++) {
            quad.copyPos(vertex, vector);
            for (int i = 0; i < turns; i++) vector.set(1 - vector.z, vector.y, vector.x);
            quad.pos(vertex, vector);
            if (quad.hasNormal(vertex)) {
                quad.copyNormal(vertex, vector);
                for (int i = 0; i < turns; i++) vector.set(-vector.z, vector.y, vector.x);
                quad.normal(vertex, vector);
            }
        }
        Direction nominal = turn(quad.nominalFace(), turns);
        // Setting the cull face also sets the nominal face.
        quad.cullFace(turn(quad.cullFace(), turns));
        quad.nominalFace(nominal);
        return true;
    }

    private static Direction turn(Direction direction, int turns) {
        if (direction == null || direction.getAxis().isVertical()) return direction;
        for (int i = 0; i < turns; i++) direction = direction.getClockWise();
        return direction;
    }
}
