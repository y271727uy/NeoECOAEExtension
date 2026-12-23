package cn.dancingsnow.neoecoae.integration.common.xei;

import appeng.api.stacks.AEKey;
import cn.dancingsnow.neoecoae.integration.emi.EmiBookmarkAccess;
import cn.dancingsnow.neoecoae.integration.jei.JeiBookmarkAccess;
import java.util.List;

/** Optional viewer entry point; EMI owns the visible bookmarks when both viewers are installed. */
public final class RecipeViewerBookmarkAccess {
    private RecipeViewerBookmarkAccess() {}

    public static boolean isAvailable() {
        return cn.dancingsnow.neoecoae.platform.NEPlatform.isLoaded("emi") || JeiBookmarkAccess.isAvailable();
    }

    public static List<AEKey> bookmarkedKeys() {
        if (cn.dancingsnow.neoecoae.platform.NEPlatform.isLoaded("emi")) return EmiBookmarkAccess.bookmarkedKeys();
        return JeiBookmarkAccess.bookmarkedKeys();
    }

    public static void addMissingToBookmarks(List<? extends AEKey> keys) {
        if (cn.dancingsnow.neoecoae.platform.NEPlatform.isLoaded("emi")) {
            EmiBookmarkAccess.addMissingToBookmarks(keys);
        } else {
            JeiBookmarkAccess.addMissingToBookmarks(keys);
        }
    }
}
