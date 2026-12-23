package cn.dancingsnow.neoecoae.integration.ae2;

import appeng.api.crafting.IPatternDetails;
import appeng.crafting.pattern.AEProcessingPattern;
import cn.dancingsnow.neoecoae.api.me.pattern.ECOPatternWrappers;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/** Provider lookup follows explicit registered contracts, never guessed method names. */
public final class ECOProviderPatternIntrospection {
    private ECOProviderPatternIntrospection() {}

    public static List<Object> wrapperChain(Object original) {
        return ECOPatternWrappers.wrapperChain(original);
    }

    public static boolean isProcessingPattern(IPatternDetails pattern) {
        return unwrap(pattern) instanceof AEProcessingPattern;
    }

    @Nullable
    public static IPatternDetails unwrap(@Nullable IPatternDetails original) {
        return ECOPatternWrappers.unwrap(original);
    }
}
