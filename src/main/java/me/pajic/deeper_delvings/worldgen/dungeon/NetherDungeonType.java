package me.pajic.deeper_delvings.worldgen.dungeon;

import me.pajic.deeper_delvings.DeeperDelvings;
import me.pajic.deeper_delvings.entity.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
//~ if <26.2 'entity.EntityTypes;' -> 'entity.EntityType;'
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.storage.loot.LootTable;

public enum NetherDungeonType {
    NETHER_WASTES("nether_wastes", Biomes.NETHER_WASTES, GenerationStep.Decoration.UNDERGROUND_STRUCTURES, NetherWastesDungeon::place, 1),
    SOUL_SAND_VALLEY("soul_sand_valley", Biomes.SOUL_SAND_VALLEY, GenerationStep.Decoration.VEGETAL_DECORATION, SoulSandValleyDungeon::place, 12),
    BASALT_DELTAS("basalt_deltas", Biomes.BASALT_DELTAS, GenerationStep.Decoration.VEGETAL_DECORATION, BasaltDeltasDungeon::place, 24),
    CRIMSON_FOREST("crimson_forest", Biomes.CRIMSON_FOREST, GenerationStep.Decoration.VEGETAL_DECORATION, FungusDungeon::place, 12),
    WARPED_FOREST("warped_forest", Biomes.WARPED_FOREST, GenerationStep.Decoration.VEGETAL_DECORATION, FungusDungeon::place, 12);

    private final String name;
    private final ResourceKey<Biome> biome;
    private final GenerationStep.Decoration step;
    private final Generator generator;
    private final int attempts;

    NetherDungeonType(String name, ResourceKey<Biome> biome, GenerationStep.Decoration step, Generator generator, int attempts) {
        this.name = name;
        this.biome = biome;
        this.step = step;
        this.generator = generator;
        this.attempts = attempts;
    }

    public Identifier id() {
        return Identifier.fromNamespaceAndPath(DeeperDelvings.MOD_ID, name + "_dungeon");
    }

    public ResourceKey<Biome> biome() {
        return biome;
    }

    public GenerationStep.Decoration step() {
        return step;
    }

    public ResourceKey<PlacedFeature> placedFeature() {
        return ResourceKey.create(Registries.PLACED_FEATURE, id());
    }

    public ResourceKey<LootTable> lootTable() {
        return ResourceKey.create(Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath(
                DeeperDelvings.MOD_ID, "chests/" + name + "_dungeon"
        ));
    }

    public EntityType<?> spawnerMob(RandomSource random) {
        return switch (this) {
            case NETHER_WASTES -> random.nextFloat() < DeeperDelvings.CONFIG.netherDungeons.netherWastesBlazeChance.get() ?
                    //~ if <26.2 'EntityTypes.BLAZE' -> 'EntityType.BLAZE'
                    EntityTypes.BLAZE : ModEntities.FIERY_SPIDER;
            case SOUL_SAND_VALLEY -> random.nextFloat() < DeeperDelvings.CONFIG.netherDungeons.soulSandValleyWitherSkeletonChance.get() ?
                    //~ if <26.2 'EntityTypes.WITHER_SKELETON' -> 'EntityType.WITHER_SKELETON'
                    EntityTypes.WITHER_SKELETON :
                    //~ if <26.2 'EntityTypes.SKELETON' -> 'EntityType.SKELETON'
                    EntityTypes.SKELETON;
            //~ if <26.2 'EntityTypes.MAGMA_CUBE' -> 'EntityType.MAGMA_CUBE'
            case BASALT_DELTAS -> EntityTypes.MAGMA_CUBE;
            //~ if <26.2 'EntityTypes.HOGLIN' -> 'EntityType.HOGLIN'
            case CRIMSON_FOREST -> EntityTypes.HOGLIN;
            //~ if <26.2 'EntityTypes.ENDERMAN' -> 'EntityType.ENDERMAN'
            case WARPED_FOREST -> EntityTypes.ENDERMAN;
        };
    }

    public boolean isEnabled() {
        return switch (this) {
            case NETHER_WASTES -> DeeperDelvings.CONFIG.netherDungeons.netherWastes.get();
            case SOUL_SAND_VALLEY -> DeeperDelvings.CONFIG.netherDungeons.soulSandValley.get();
            case BASALT_DELTAS -> DeeperDelvings.CONFIG.netherDungeons.basaltDeltas.get();
            case CRIMSON_FOREST -> DeeperDelvings.CONFIG.netherDungeons.crimsonForest.get();
            case WARPED_FOREST -> DeeperDelvings.CONFIG.netherDungeons.warpedForest.get();
        };
    }

    public boolean place(WorldGenLevel level, RandomSource random, BlockPos origin) {
        if (!isEnabled()) return false;
        int chunkX = SectionPos.blockToSectionCoord(origin.getX());
        int chunkZ = SectionPos.blockToSectionCoord(origin.getZ());
        for (int attempt = 0; attempt < attempts; attempt++) {
            BlockPos pos = attempt == 0 ? origin : new BlockPos(
                    SectionPos.sectionToBlockCoord(chunkX, random.nextInt(16)),
                    Mth.randomBetweenInclusive(random, level.getSeaLevel() + 1, NetherDungeonUtil.ceilingY(level)),
                    SectionPos.sectionToBlockCoord(chunkZ, random.nextInt(16))
            );
            if (attempt > 0 && !level.getBiome(pos).is(biome)) continue;
            if (generator.place(level, random, pos, this)) return true;
        }
        return false;
    }

    @FunctionalInterface
    public interface Generator {
        boolean place(WorldGenLevel level, RandomSource random, BlockPos origin, NetherDungeonType type);
    }
}
