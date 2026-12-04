package me.pajic.deeper_delvings.worldgen.spawnrate;

import com.google.common.base.Suppliers;
import me.pajic.deeper_delvings.DeeperDelvings;
import me.pajic.deeper_delvings.util.RegistryUtil;
import me.pajic.deeper_delvings.worldgen.dungeon.NetherDungeonFeature;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.feature.MonsterRoomFeature;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.structures.MineshaftStructure;
//? if >=26.3 {
import net.minecraft.world.level.levelgen.structure.placement.AbstractSpreadingStructurePlacement;
//?} else {
/*import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
*///?}

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public class SpawnRateMultipliers {

    public static boolean isDungeon(PlacedFeature feature) {
        //? if >=26.3 {
        return feature.feature().value() instanceof MonsterRoomFeature ||
                feature.feature().value() instanceof NetherDungeonFeature;
        //?} else {
        /*return feature.feature().value().feature() instanceof MonsterRoomFeature ||
                feature.feature().value().feature() instanceof NetherDungeonFeature;
        *///?}
    }

    public static boolean isMineshaftSet(StructureSet structureSet) {
        return structureSet.structures().stream().anyMatch(entry ->
                entry.structure().value() instanceof MineshaftStructure
        );
    }

    private static volatile Map<Object, Float> overrides = Map.of();

    public static void loadOverrides(RegistryAccess registryAccess) {
        Map<Object, Float> loaded = new IdentityHashMap<>();
        registryAccess.lookup(SpawnMultiplierOverride.REGISTRY).ifPresent(registry ->
                RegistryUtil.sortByPriority(registry, SpawnMultiplierOverride::priority).forEach(override -> {
                    override.placedFeatures().ifPresent(features -> features.forEach(holder ->
                            loaded.putIfAbsent(holder.value(), override.multiplier())
                    ));
                    override.structureSets().ifPresent(sets -> sets.forEach(holder ->
                            loaded.putIfAbsent(holder.value(), override.multiplier())
                    ));
                })
        );
        overrides = loaded;
    }

    public static void onEntryRegistered(ResourceKey<?> key, Object value) {
        if (key.isFor(Registries.PLACED_FEATURE)) {
            PlacedFeature feature = (PlacedFeature) value;
            Supplier<Float> multiplier = multiplier(
                    feature,
                    () -> isDungeon(feature),
                    DeeperDelvings.CONFIG.structureSpawnMultipliers.dungeonChanceMult
            );
            feature.placement().forEach(modifier -> {
                if (modifier instanceof CountPlacement) {
                    ((SpawnRateScalable) modifier).dd$setSpawnRateMultiplier(multiplier);
                }
            });
        } else if (key.isFor(Registries.STRUCTURE_SET)) {
            StructureSet structureSet = (StructureSet) value;
            //? if >=26.3 {
            if (structureSet.placement() instanceof AbstractSpreadingStructurePlacement placement) {
            //?} else {
            /*if (structureSet.placement() instanceof StructurePlacement placement) {
            *///?}
                ((SpawnRateScalable) placement).dd$setSpawnRateMultiplier(multiplier(
                        structureSet,
                        () -> isMineshaftSet(structureSet),
                        DeeperDelvings.CONFIG.structureSpawnMultipliers.mineshaftChanceMult
                ));
            }
        }
    }

    private static Supplier<Float> multiplier(Object target, BooleanSupplier isVariant, Supplier<Float> global) {
        Supplier<Boolean> variant = Suppliers.memoize(isVariant::getAsBoolean);
        return () -> {
            Float override = overrides.get(target);
            if (override != null) return override;
            return variant.get() ? global.get() : 1F;
        };
    }

    public static int scaleCount(int count, float multiplier, RandomSource random) {
        double scaled = count * (double) multiplier;
        int whole = (int) scaled;
        double fraction = scaled - whole;
        return fraction > 0 && random.nextDouble() < fraction ? whole + 1 : whole;
    }
}
