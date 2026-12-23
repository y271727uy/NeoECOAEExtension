package cn.dancingsnow.neoecoae.all;

import cn.dancingsnow.neoecoae.NeoECOAE;
import cn.dancingsnow.neoecoae.menu.LargeIntegratedWorkingStationPatternProviderMenu;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

/** NeoECOAE-owned registration for the copied AE2 pattern-provider menu. */
public final class NEMenus {
    private NEMenus() {}

    public static void register() {
        Registry.register(BuiltInRegistries.MENU, NeoECOAE.id("large_integrated_working_station_interface"),
            LargeIntegratedWorkingStationPatternProviderMenu.TYPE);
    }
}
