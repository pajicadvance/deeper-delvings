package me.pajic.deeper_delvings;

import me.fzzyhmstrs.fzzy_config.api.ConfigApiJava;
import me.pajic.deeper_delvings.config.ModConfig;
import net.minecraft.resources.Identifier;

public class DeeperDelvings {

    public static final String MOD_ID = /*$ mod_id*/ "deeper_delvings";
    public static ModConfig CONFIG = ConfigApiJava.registerAndLoadConfig(ModConfig::new);

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public static boolean mossyDeepslateSetEnabled() {
        return CONFIG.deepslateDungeonVariant.get();
    }

    public static boolean fierySpiderEnabled() {
        return CONFIG.netherMineshafts.get() ||
                CONFIG.netherDungeons.netherWastes.get() ||
                !CONFIG.modIntegration.fierySpiderBiomes.get().isEmpty();
    }
}
