package cn.dancingsnow.neoecoae.platform.ui;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.util.FormattedCharSequence;

/** Text at fractional positions; vanilla's GuiGraphics only accepts whole pixels. */
public final class GuiText {
    private GuiText() {}

    public static void draw(GuiGraphics graphics, Font font, String text, float x, float y, int color, boolean shadow) {
        font.drawInBatch(text, x, y, color, shadow, graphics.pose().last().pose(), graphics.bufferSource(),
            Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT, font.isBidirectional());
        graphics.flush();
    }

    public static void draw(GuiGraphics graphics, Font font, FormattedCharSequence text, float x, float y, int color, boolean shadow) {
        font.drawInBatch(text, x, y, color, shadow, graphics.pose().last().pose(), graphics.bufferSource(),
            Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
        graphics.flush();
    }
}
