package me.pajic.deeper_delvings.worldgen.spawnrate;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import me.pajic.deeper_delvings.DeeperDelvings;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
//~ if <26.3 'core.registries.codec.RegistryCodecs;' -> 'core.RegistryCodecs;'
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.StructureSet;

import java.util.Optional;

public record SpawnMultiplierOverride(
        Optional<HolderSet<PlacedFeature>> placedFeatures,
        Optional<HolderSet<StructureSet>> structureSets,
        float multiplier
) {

    public static final ResourceKey<Registry<SpawnMultiplierOverride>> REGISTRY = ResourceKey.createRegistryKey(
            DeeperDelvings.id("spawn_multiplier")
    );

    //~ if <26.3 'RegistryCodecs.holderSet(' -> 'RegistryCodecs.homogeneousList('
    private static final Codec<HolderSet<PlacedFeature>> PLACED_FEATURES_CODEC = RegistryCodecs.holderSet(Registries.PLACED_FEATURE);
    //~ if <26.3 'RegistryCodecs.holderSet(' -> 'RegistryCodecs.homogeneousList('
    private static final Codec<HolderSet<StructureSet>> STRUCTURE_SETS_CODEC = RegistryCodecs.holderSet(Registries.STRUCTURE_SET);

    public static final Codec<SpawnMultiplierOverride> CODEC = RecordCodecBuilder.<SpawnMultiplierOverride>create(instance -> instance.group(
            PLACED_FEATURES_CODEC.optionalFieldOf("placed_features").forGetter(SpawnMultiplierOverride::placedFeatures),
            STRUCTURE_SETS_CODEC.optionalFieldOf("structure_sets").forGetter(SpawnMultiplierOverride::structureSets),
            Codec.floatRange(0F, Float.MAX_VALUE).fieldOf("multiplier").forGetter(SpawnMultiplierOverride::multiplier)
    ).apply(instance, SpawnMultiplierOverride::new)).validate(override -> override.placedFeatures.isPresent() || override.structureSets.isPresent()
            ? DataResult.success(override)
            : DataResult.error(() -> "At least one of placed_features and structure_sets must be set")
    );
}
