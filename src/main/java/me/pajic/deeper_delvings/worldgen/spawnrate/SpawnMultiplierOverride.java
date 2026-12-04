package me.pajic.deeper_delvings.worldgen.spawnrate;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import me.pajic.deeper_delvings.DeeperDelvings;
import me.pajic.deeper_delvings.util.ModCodecs;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.StructureSet;

import java.util.Optional;

public record SpawnMultiplierOverride(
        Optional<HolderSet<PlacedFeature>> placedFeatures,
        Optional<HolderSet<StructureSet>> structureSets,
        float multiplier,
        int priority
) {

    public static final ResourceKey<Registry<SpawnMultiplierOverride>> REGISTRY = ResourceKey.createRegistryKey(
            DeeperDelvings.id("spawn_multiplier")
    );

    private static final Codec<HolderSet<PlacedFeature>> PLACED_FEATURES_CODEC = ModCodecs.holderSet(Registries.PLACED_FEATURE);
    private static final Codec<HolderSet<StructureSet>> STRUCTURE_SETS_CODEC = ModCodecs.holderSet(Registries.STRUCTURE_SET);

    public static final Codec<SpawnMultiplierOverride> CODEC = RecordCodecBuilder.<SpawnMultiplierOverride>create(instance -> instance.group(
            PLACED_FEATURES_CODEC.optionalFieldOf("placed_features").forGetter(SpawnMultiplierOverride::placedFeatures),
            STRUCTURE_SETS_CODEC.optionalFieldOf("structure_sets").forGetter(SpawnMultiplierOverride::structureSets),
            Codec.floatRange(0F, Float.MAX_VALUE).fieldOf("multiplier").forGetter(SpawnMultiplierOverride::multiplier),
            ModCodecs.PRIORITY.forGetter(SpawnMultiplierOverride::priority)
    ).apply(instance, SpawnMultiplierOverride::new)).validate(override -> override.placedFeatures.isPresent() || override.structureSets.isPresent()
            ? DataResult.success(override)
            : DataResult.error(() -> "At least one of placed_features and structure_sets must be set")
    );
}
