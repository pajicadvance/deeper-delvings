package me.pajic.deeper_delvings.pack;

import me.pajic.deeper_delvings.DeeperDelvings;

import java.util.ArrayList;
import java.util.List;

public class ModDataPacks {

    public static List<BuiltinPack> getPacks() {
        List<BuiltinPack> packs = new ArrayList<>();
        if (DeeperDelvings.mossyDeepslateSetEnabled()) {
            packs.add(new BuiltinPack("mossy_deepslate", "Mossy deepslate", false));
        }
        if (DeeperDelvings.CONFIG.deepslateMineshaftVariant.get()) {
            packs.add(new BuiltinPack("deepslate_mineshafts", "Deepslate mineshafts", false));
        }
        if (DeeperDelvings.CONFIG.netherMineshafts.get()) {
            packs.add(new BuiltinPack("nether_mineshafts", "Nether mineshafts", false));
        }
        if (DeeperDelvings.CONFIG.bonusChests.mansionChests.get()) {
            packs.add(new BuiltinPack("woodland_mansion_bonus_chests", "Woodland mansion bonus chests", true));
        }
        if (DeeperDelvings.CONFIG.bonusChests.monumentChests.get()) {
            packs.add(new BuiltinPack("ocean_monument_bonus_chests", "Ocean monument bonus chests", true));
        }
        return packs;
    }

    public record BuiltinPack(String id, String name, boolean optional) {}
}
