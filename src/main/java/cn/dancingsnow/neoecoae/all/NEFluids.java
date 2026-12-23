package cn.dancingsnow.neoecoae.all;

import com.tterrag.registrate.util.entry.FluidEntry;
import net.minecraft.resources.ResourceLocation;
import com.tterrag.registrate.fabric.SimpleFlowableFluid;

import static cn.dancingsnow.neoecoae.NeoECOAE.REGISTRATE;

public class NEFluids {
    public static final FluidEntry<SimpleFlowableFluid.Flowing> CRYOTHEUM_SOLUTION = REGISTRATE
        .object("cryotheum_solution")
        .fluid("cryotheum_solution")
        .fluidProperties(p -> p.tickRate(2).flowSpeed(0))
        .source(SimpleFlowableFluid.Source::new)
        .bucket()
        .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), "item/generated")
            .texture("layer0", new ResourceLocation("item/bucket"))
            .texture("layer1", prov.modLoc("item/" + ctx.getName() + "_fluid")))
        .build()
        .register();

    public static void register() {

    }
}
