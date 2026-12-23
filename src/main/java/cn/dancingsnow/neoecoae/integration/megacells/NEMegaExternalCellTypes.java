package cn.dancingsnow.neoecoae.integration.megacells;

import cn.dancingsnow.neoecoae.api.storage.ECOCellType;
import cn.dancingsnow.neoecoae.registration.NECellTypeEntry;
import net.minecraft.network.chat.Component;

import java.util.function.Supplier;

import static cn.dancingsnow.neoecoae.NeoECOAE.REGISTRATE;
/** Lazily registers each channel type only when that channel's integration is present. */
final class NEMegaExternalCellTypes {
    private NEMegaExternalCellTypes() {
    }

    static Supplier<ECOCellType> mana() {
        return Mana.TYPE;
    }

    private static final class Mana {
        // NELangGenerator also supplies this name when the optional Mana integration is absent.
        private static final NECellTypeEntry TYPE = REGISTRATE.cellType("mega_mana")
            .desc(Component.translatable("cell_type.neoecoae.mega_mana").withStyle(style -> style.withColor(0x50c878)))
            .typeCount(1)
            .register();
    }
}
