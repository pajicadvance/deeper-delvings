package me.pajic.deeper_delvings.pack;

import me.pajic.deeper_delvings.DeeperDelvings;
import me.pajic.deeper_delvings.config.ModConfig;
import me.pajic.deeper_delvings.worldgen.ChestVariant;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class ModDataPacks {

    private static volatile @Nullable Set<String> enabledPackIds;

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
        ModConfig.ModIntegration integration = DeeperDelvings.CONFIG.modIntegration;
        if (integration.cliffTreeCompat.get()) {
            packs.add(new BuiltinPack("clifftree_compat", false));
        }
        if (integration.dungeonsAndTavernsCompat.get()) {
            packs.add(new BuiltinPack("dungeons_and_taverns_compat", false));
        }
        if (integration.enderscapeCompat.get()) {
            packs.add(new BuiltinPack("enderscape_compat", false));
        }
        if (integration.explorifyCompat.get()) {
            packs.add(new BuiltinPack("explorify_compat", false));
        }
        if (integration.formationsNetherCompat.get()) {
            packs.add(new BuiltinPack("formations_nether_compat", false));
        }
        if (integration.formationsOverworldCompat.get()) {
            packs.add(new BuiltinPack("formations_overworld_compat", false));
        }
        return packs;
    }

    public static boolean compatRuleEnabled(Identifier id) {
        if (!id.getNamespace().equals(DeeperDelvings.MOD_ID) || !id.getPath().startsWith("compat/")) return true;
        String[] parts = id.getPath().split("/");
        if (parts.length < 4) return true;
        Set<String> ids = enabledPackIds;
        if (ids == null) {
            ids = getPacks().stream().map(BuiltinPack::id).collect(Collectors.toUnmodifiableSet());
            enabledPackIds = ids;
        }
        return ids.contains(parts[2]);
    }

    public record BuiltinPack(String id, boolean optional) {
        public Component name() {
            return Component.translatable("pack." + DeeperDelvings.MOD_ID + "." + id);
        }
    }
}
