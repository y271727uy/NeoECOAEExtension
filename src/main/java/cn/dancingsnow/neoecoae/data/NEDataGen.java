package cn.dancingsnow.neoecoae.data;


import cn.dancingsnow.neoecoae.data.lang.NELangGenerator;
import cn.dancingsnow.neoecoae.data.provider.NELangMergerProvider;
import cn.dancingsnow.neoecoae.data.provider.NERegistryProvider;
import cn.dancingsnow.neoecoae.data.recipe.NERecipeGenerator;
import cn.dancingsnow.neoecoae.data.tag.NETagGenerator;
import com.tterrag.registrate.providers.ProviderType;
import io.github.fabricators_of_create.porting_lib.data.ExistingFileHelper;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;

import static cn.dancingsnow.neoecoae.NeoECOAE.REGISTRATE;

public class NEDataGen implements DataGeneratorEntrypoint {
    public static void configureDataGen() {
        REGISTRATE.addDataGenerator(ProviderType.LANG, NELangGenerator::accept);
        REGISTRATE.addDataGenerator(ProviderType.RECIPE, NERecipeGenerator::accept);
        REGISTRATE.addDataGenerator(ProviderType.ITEM_TAGS, NETagGenerator::itemTag);
    }

    @Override
    public void onInitializeDataGenerator(FabricDataGenerator generator) {
        var pack = generator.createPack();
        REGISTRATE.setupDatagen(pack, ExistingFileHelper.withResourcesFromArg());
        pack.addProvider((output, registries) -> new NERegistryProvider(output, registries));
        pack.addProvider((FabricDataGenerator.Pack.Factory<NELangMergerProvider>) NELangMergerProvider::new);
    }
}
