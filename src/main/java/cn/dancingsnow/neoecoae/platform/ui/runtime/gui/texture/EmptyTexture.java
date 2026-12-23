package cn.dancingsnow.neoecoae.platform.ui.runtime.gui.texture;

import net.minecraft.client.gui.GuiGraphics;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/** Shared empty texture metadata; rendering exists only on the physical client. */
final class EmptyTexture implements IGuiTexture {
    @Override
    @Environment(EnvType.CLIENT)
    public void draw(GuiGraphics graphics, float mouseX, float mouseY, float x,
        float y, float width, float height, float partialTicks) {}
}
