package me.pajic.deeper_delvings.pack;

import me.pajic.deeper_delvings.DeeperDelvings;
import me.pajic.deeper_delvings.config.ModConfig;
import me.pajic.deeper_delvings.worldgen.ChestVariant;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class ModDataPacks {

    public static List<BuiltinPack> getPacks() {
        List<BuiltinPack> packs = new ArrayList<>();
        if (DeeperDelvings.mossyDeepslateSetEnabled()) {
            packs.add(new BuiltinPack("mossy_deepslate", false));
        }
        if (DeeperDelvings.CONFIG.deepslateMineshaftVariant.get()) {
            packs.add(new BuiltinPack("deepslate_mineshafts", false));
        }
        if (DeeperDelvings.CONFIG.netherMineshafts.get()) {
            packs.add(new BuiltinPack("nether_mineshafts", false));
        }
        for (ChestVariant variant : ChestVariant.values()) {
            if (variant.enabled()) packs.add(new BuiltinPack(variant.packId(), false));
        }
        ModConfig.ChestVariants variants = DeeperDelvings.CONFIG.chestVariants;
        if (variants.goldenBastionChests.get()) {
            packs.add(new BuiltinPack("golden_bastion_chests", false));
        }
        if (variants.goldenRuinedPortalChests.get()) {
            packs.add(new BuiltinPack("golden_ruined_portal_chests", false));
        }
        if (variants.deepslateAncientCityChests.get()) {
            packs.add(new BuiltinPack("deepslate_ancient_city_chests", false));
        }
        if (variants.fortressCoffers.get()) {
            packs.add(new BuiltinPack("fortress_coffers", false));
        }
        if (variants.endCityReliquaries.get()) {
            packs.add(new BuiltinPack("end_city_reliquaries", false));
        }
        if (variants.mossyStructureChests.get()) {
            packs.add(new BuiltinPack("mossy_structure_chests", false));
        }
        if (variants.overgrownStructureChests.get()) {
            packs.add(new BuiltinPack("overgrown_structure_chests", false));
        }
        if (DeeperDelvings.CONFIG.bonusChests.mansionChests.get()) {
            packs.add(new BuiltinPack("woodland_mansion_bonus_chests", true));
        }
        if (DeeperDelvings.CONFIG.bonusChests.monumentChests.get()) {
            packs.add(new BuiltinPack("ocean_monument_bonus_chests", true));
        }
        return packs;
    }

    public record BuiltinPack(String id, boolean optional) {
        public Component name() {
            return Component.translatable("pack." + DeeperDelvings.MOD_ID + "." + id);
        }
    }
}
