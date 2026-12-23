package cn.dancingsnow.neoecoae.integration.jei;

import io.github.fabricators_of_create.porting_lib.fluids.FluidStack;
import java.util.Arrays;
import java.util.List;
import mezz.jei.api.fabric.ingredients.fluids.IJeiFluidIngredient;
import mezz.jei.api.fabric.ingredients.fluids.JeiFluidIngredient;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;

/** JEI's Fabric fluid ingredients; amounts are droplets, like everywhere else. */
public final class JeiFluids {
    /** The tank size drawn for a workstation fluid slot. */
    public static final long TANK = 16 * FluidConstants.BUCKET;

    private JeiFluids() {}

    public static List<IJeiFluidIngredient> of(FluidStack... stacks) {
        return Arrays.stream(stacks).<IJeiFluidIngredient>map(stack ->
            new JeiFluidIngredient(stack.getFluid(), stack.getAmount(), stack.getTag())).toList();
    }
}
