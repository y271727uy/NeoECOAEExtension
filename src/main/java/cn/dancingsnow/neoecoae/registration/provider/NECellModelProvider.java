package cn.dancingsnow.neoecoae.registration.provider;

import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.providers.RegistrateProvider;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.data.PackOutput;
import net.fabricmc.api.EnvType;
import io.github.fabricators_of_create.porting_lib.models.generators.ModelProvider;
import io.github.fabricators_of_create.porting_lib.models.generators.block.BlockModelBuilder;
import io.github.fabricators_of_create.porting_lib.data.ExistingFileHelper;

import javax.annotation.ParametersAreNonnullByDefault;

@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class NECellModelProvider extends ModelProvider<BlockModelBuilder> implements RegistrateProvider {

    private final AbstractRegistrate<?> parent;

    public NECellModelProvider(AbstractRegistrate<?> parent, PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, parent.getModid(), "block/cell", BlockModelBuilder::new, existingFileHelper);
        this.parent = parent;
    }

    @Override
    protected void registerModels() {
        parent.genData(NEProviderTypes.CELL_MODEL, this);
    }

    @Override
    public String getName() {
        return "Cell Models";
    }

    @Override
    public EnvType getSide() {
        return EnvType.CLIENT;
    }
}
