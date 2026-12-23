package cn.dancingsnow.neoecoae.client.gui.workstation;


import cn.dancingsnow.neoecoae.gui.workstation.LargeWorkstationUI;
import cn.dancingsnow.neoecoae.platform.ui.runtime.gui.ui.ModularUI;
import com.lowdragmc.lowdraglib.gui.modular.ModularUIContainer;
import cn.dancingsnow.neoecoae.integration.jei.NeoECOAEJeiPlugin;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;

import cn.dancingsnow.neoecoae.platform.ui.runtime.gui.ui.RetainedUIGuiContainer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

public final class LargeWorkstationClientUI {
    private LargeWorkstationClientUI() {}

    public static void register() {
        ScreenEvents.AFTER_INIT.register((minecraft, screen, width, height) -> {
            if (!(screen instanceof AbstractContainerScreen<?> container)
                || !(container.getMenu() instanceof ModularUIContainer)) return;
            ScreenEvents.beforeRender(screen).register((rendered, graphics, mouseX, mouseY, delta) -> advanceFrame(rendered));
            if (cn.dancingsnow.neoecoae.platform.NEPlatform.isLoaded("jei")) {
                ScreenKeyboardEvents.allowKeyPress(screen).register((pressed, key, scanCode, modifiers) ->
                    !openTaskRecipe(pressed, key, scanCode));
            }
        });
    }

    private static void advanceFrame(Screen screen) {
        if (screen instanceof AbstractContainerScreen<?> container
            && container.getMenu() instanceof ModularUIContainer menu) {
            ModularUI ui = ModularUI.from(menu);
            if (ui != null) LargeWorkstationUI.advanceFrame(ui);
        }
    }

    /** Opens the recipe of the task under the cursor when one of JEI's keys is pressed. */
    private static boolean openTaskRecipe(Screen screen, int key, int scanCode) {
        if (!(screen instanceof RetainedUIGuiContainer container)) return false;
        var ui = ModularUI.from(container.getMenu());
        if (ui == null) return false;
        var minecraft = Minecraft.getInstance();
        var window = minecraft.getWindow();
        float mouseX = (float) (minecraft.mouseHandler.xpos() * window.getGuiScaledWidth() / window.getScreenWidth());
        float mouseY = (float) (minecraft.mouseHandler.ypos() * window.getGuiScaledHeight() / window.getScreenHeight());
        var recipeId = LargeWorkstationUI.taskRecipeAt(ui, (float) container.toLogical(mouseX), (float) container.toLogical(mouseY));
        return recipeId != null && NeoECOAEJeiPlugin.openLargeWorkstationRecipe(recipeId, InputConstants.getKey(key, scanCode));
    }
}
