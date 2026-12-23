package cn.dancingsnow.neoecoae.integration.clothconfig;

import cn.dancingsnow.neoecoae.platform.NEPlatform;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

/**
 * Optional link with Mod Menu and Cloth Config: with both installed, the mod list's config button opens a Cloth
 * screen built from NeoECO's own config specs. The config files stay TOML; nothing here is stored by Cloth.
 */
public final class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return NEPlatform.isLoaded("cloth-config") ? ClothConfigScreen::create : ModMenuApi.super.getModConfigScreenFactory();
    }
}
