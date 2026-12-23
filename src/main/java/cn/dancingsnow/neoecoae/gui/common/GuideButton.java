package cn.dancingsnow.neoecoae.gui.common;

import cn.dancingsnow.neoecoae.gui.theme.ECOIcon;
import appeng.core.AppEng;
import appeng.core.localization.ButtonToolTips;
import cn.dancingsnow.neoecoae.gui.theme.AETextures;
import cn.dancingsnow.neoecoae.platform.ui.runtime.gui.ui.elements.Button;
import cn.dancingsnow.neoecoae.platform.ui.runtime.gui.ui.event.HoverTooltips;
import cn.dancingsnow.neoecoae.platform.ui.runtime.gui.ui.event.UIEvents;
import appeng.client.guidebook.PageAnchor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.ChatFormatting;
import net.minecraft.world.entity.player.Player;

import java.util.List;

/** Creates a host toolbar button that opens a page of AE2's guidebook. */
public final class GuideButton {
    private GuideButton() {
    }

    public static Button create(Player player, String page) {
        Button button = HostSideButtonBar.createButton()
            .noText()
            .addPostIcon(AETextures.icon(ECOIcon.HELP));
        button.setOnClick(ignored -> AppEng.instance().openGuideAtAnchor(PageAnchor.page(new ResourceLocation(page))))
            .addEventListener(UIEvents.HOVER_TOOLTIPS, event -> event.hoverTooltips = new HoverTooltips(
                List.of(
                    ButtonToolTips.OpenGuide.text().withStyle(neColor -> neColor.withColor(-1)),
                    ButtonToolTips.OpenGuideDetail.text().withStyle(ChatFormatting.GRAY)),
                null,
                null,
                null));
        return button;
    }
}
