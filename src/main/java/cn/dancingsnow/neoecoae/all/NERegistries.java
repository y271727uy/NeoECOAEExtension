package cn.dancingsnow.neoecoae.all;

import cn.dancingsnow.neoecoae.NeoECOAE;
import cn.dancingsnow.neoecoae.api.IECOTier;
import cn.dancingsnow.neoecoae.api.storage.ECOCellType;
import net.minecraft.core.Registry;
import net.fabricmc.fabric.api.event.registry.FabricRegistryBuilder;
import net.fabricmc.fabric.api.event.registry.RegistryAttribute;
import net.minecraft.resources.ResourceKey;


public class NERegistries {
    public static Registry<ECOCellType> CELL_TYPE;
    public static Registry<IECOTier> ECO_TIER;

    public static void create() {
        CELL_TYPE = FabricRegistryBuilder.createSimple(Keys.CELL_TYPE).attribute(RegistryAttribute.SYNCED).buildAndRegister();
        ECO_TIER = FabricRegistryBuilder.createSimple(Keys.ECO_TIER).attribute(RegistryAttribute.SYNCED).buildAndRegister();
    }

    public static class Keys {
        public static final ResourceKey<Registry<ECOCellType>> CELL_TYPE = ResourceKey.createRegistryKey(NeoECOAE.id("cell_type"));
        public static final ResourceKey<Registry<IECOTier>> ECO_TIER = ResourceKey.createRegistryKey(NeoECOAE.id("eco_tier"));
    }
}

