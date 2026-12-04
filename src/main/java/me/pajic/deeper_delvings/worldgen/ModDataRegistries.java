package me.pajic.deeper_delvings.worldgen;

import com.mojang.serialization.Codec;
import me.pajic.deeper_delvings.worldgen.bonuschest.BonusChestPlacement;
import me.pajic.deeper_delvings.worldgen.chest.ChestVariantRule;
import me.pajic.deeper_delvings.worldgen.ore.OreSizeOverride;
import me.pajic.deeper_delvings.worldgen.spawnrate.SpawnMultiplierOverride;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

public class ModDataRegistries {

    public static void register(Registrar registrar) {
        registrar.register(BonusChestPlacement.REGISTRY, BonusChestPlacement.CODEC);
        registrar.register(ChestVariantRule.REGISTRY, ChestVariantRule.CODEC);
        registrar.register(OreSizeOverride.REGISTRY, OreSizeOverride.CODEC);
        registrar.register(SpawnMultiplierOverride.REGISTRY, SpawnMultiplierOverride.CODEC);
    }

    @FunctionalInterface
    public interface Registrar {
        <T> void register(ResourceKey<Registry<T>> key, Codec<T> codec);
    }
}
