package me.pajic.deeper_delvings.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.FixedBiomeSource;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;
//? if >=26.3 {
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
//?}

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntFunction;
import java.util.function.Predicate;

public final class TestWorldgen {

    private static final AtomicInteger REGIONS = new AtomicInteger();
    private static final int REGION_SPACING = 64;

    private TestWorldgen() {}

    public static ChunkPos nextRegion() {
        int index = REGIONS.getAndIncrement();
        return new ChunkPos(4000 + index % 32 * REGION_SPACING, 4000 + index / 32 * REGION_SPACING);
    }

    public static BlockPos nextRegionOrigin(int y) {
        ChunkPos region = nextRegion();
        return new BlockPos(region.getMinBlockX(), y, region.getMinBlockZ());
    }

    public static ResourceKey<Structure> structure(String id) {
        return ResourceKey.create(Registries.STRUCTURE, Identifier.parse(id));
    }

    public static ResourceKey<Biome> biome(String id) {
        return ResourceKey.create(Registries.BIOME, Identifier.parse(id));
    }

    public static ResourceKey<LootTable> lootTable(String id) {
        return ResourceKey.create(Registries.LOOT_TABLE, Identifier.parse(id));
    }

    public static Holder<PlacedFeature> placedFeature(ServerLevel level, String id) {
        return level.registryAccess().lookupOrThrow(Registries.PLACED_FEATURE)
                .getOrThrow(ResourceKey.create(Registries.PLACED_FEATURE, Identifier.parse(id)));
    }

    public static boolean placeFeature(ServerLevel level, Holder<PlacedFeature> feature, long seed, BlockPos pos) {
        return feature.value().place(level, level.getChunkSource().getGenerator(), RandomSource.create(seed), pos);
    }

    public static boolean placeConfiguredFeature(ServerLevel level, Holder<PlacedFeature> feature, long seed, BlockPos pos) {
        return feature.value().feature().value().place(level, level.getChunkSource().getGenerator(), RandomSource.create(seed), pos);
    }

    public static List<BlockPos> positions(ServerLevel level, PlacedFeature feature, PlacementModifier modifier, long seed, BlockPos pos) {
        PlacementContext context = new PlacementContext(level, level.getChunkSource().getGenerator(), Optional.of(feature));
        RandomSource random = RandomSource.create(seed);
        //? if >=26.3 {
        List<BlockPos> positions = new ArrayList<>();
        modifier.modify(context, random, pos, positions::add);
        return positions;
        //?} else {
        /*return modifier.getPositions(context, random, pos).toList();
        *///?}
    }

    public record Generator(ChunkGenerator generator, RandomState randomState) {}

    public static Generator generator(ServerLevel level, ResourceKey<NoiseGeneratorSettings> settings, ResourceKey<Biome> biome) {
        RegistryAccess access = level.registryAccess();
        Holder<NoiseGeneratorSettings> noise = access.lookupOrThrow(Registries.NOISE_SETTINGS).getOrThrow(settings);
        FixedBiomeSource biomeSource = new FixedBiomeSource(access.lookupOrThrow(Registries.BIOME).getOrThrow(biome));
        //? if >=26.3 {
        RandomState randomState = RandomState.create(access.lookupOrThrow(Registries.NOISE), level.getSeed(), noise.value());
        //?} else {
        /*RandomState randomState = RandomState.create(access, settings, level.getSeed());
        *///?}
        return new Generator(new NoiseBasedChunkGenerator(biomeSource, noise), randomState);
    }

    public static @Nullable StructureStart generate(ServerLevel level, Generator generator, ResourceKey<Structure> key, ChunkPos pos) {
        Holder<Structure> structure = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).getOrThrow(key);
        StructureStart start = structure.value().generate(
                structure,
                level.dimension(),
                level.registryAccess(),
                generator.generator(),
                generator.generator().getBiomeSource(),
                //? if >=26.3 {
                generator.randomState().createClimateSampler(SamplerContext.EMPTY_UNCACHED),
                //?}
                generator.randomState(),
                //~ if <26.3 'getStructureTemplateManager' -> 'getStructureManager'
                level.getStructureTemplateManager(),
                level.getSeed(),
                pos,
                0,
                level,
                biome -> true
        );
        return start.isValid() ? start : null;
    }

    public static List<StructureStart> generateAll(
            ServerLevel level, Generator generator, ResourceKey<Structure> key, int attempts, Predicate<StructureStart> filter
    ) {
        List<StructureStart> starts = new ArrayList<>();
        ChunkPos region = nextRegion();
        for (int i = 0; i < attempts; i++) {
            ChunkPos pos = new ChunkPos(
                    SectionPos.blockToSectionCoord(region.getMinBlockX()) + i % 8 * 3,
                    SectionPos.blockToSectionCoord(region.getMinBlockZ()) + i / 8 * 3
            );
            StructureStart start = generate(level, generator, key, pos);
            if (start != null && filter.test(start)) starts.add(start);
        }
        return starts;
    }

    public static StructureStart find(
            GameTestHelper helper, Generator generator, ResourceKey<Structure> key, Predicate<StructureStart> filter
    ) {
        for (int attempt = 0; attempt < 8; attempt++) {
            List<StructureStart> starts = generateAll(helper.getLevel(), generator, key, 16, filter);
            if (!starts.isEmpty()) return starts.getFirst();
        }
        helper.fail("Could not generate " + key.identifier());
        throw new IllegalStateException();
    }

    public static void place(ServerLevel level, Generator generator, StructureStart start, long seed) {
        RandomSource random = RandomSource.create(seed);
        chunks(start.getBoundingBox()).forEach(chunk -> start.placeInChunk(
                level,
                level.structureManager(),
                generator.generator(),
                random,
                new BoundingBox(
                        chunk.getMinBlockX(), level.getMinY(), chunk.getMinBlockZ(),
                        chunk.getMaxBlockX(), level.getMaxY(), chunk.getMaxBlockZ()
                ),
                chunk
        ));
    }

    public static List<ChunkPos> chunks(BoundingBox box) {
        return ChunkPos.rangeClosed(
                new ChunkPos(SectionPos.blockToSectionCoord(box.minX()), SectionPos.blockToSectionCoord(box.minZ())),
                new ChunkPos(SectionPos.blockToSectionCoord(box.maxX()), SectionPos.blockToSectionCoord(box.maxZ()))
        ).toList();
    }

    public static void forceLoad(ServerLevel level, BoundingBox box) {
        for (ChunkPos chunk : chunks(box)) level.setChunkForced(
                SectionPos.blockToSectionCoord(chunk.getMinBlockX()),
                SectionPos.blockToSectionCoord(chunk.getMinBlockZ()),
                true
        );
    }

    public static void release(ServerLevel level, BoundingBox box) {
        for (Entity entity : level.getEntities((Entity) null, AABB.of(box).inflate(2), entity -> true)) {
            entity.discard();
        }
        for (ChunkPos chunk : chunks(box)) level.setChunkForced(
                SectionPos.blockToSectionCoord(chunk.getMinBlockX()),
                SectionPos.blockToSectionCoord(chunk.getMinBlockZ()),
                false
        );
    }

    public static void fill(ServerLevel level, BoundingBox box, IntFunction<BlockState> stateAtY) {
        int minY = Math.max(box.minY(), level.getMinY());
        int maxY = Math.min(box.maxY(), level.getMaxY());
        for (ChunkPos chunkPos : chunks(box)) {
            LevelChunk chunk = level.getChunk(
                    SectionPos.blockToSectionCoord(chunkPos.getMinBlockX()), SectionPos.blockToSectionCoord(chunkPos.getMinBlockZ())
            );
            int minX = Math.max(box.minX(), chunkPos.getMinBlockX());
            int maxX = Math.min(box.maxX(), chunkPos.getMaxBlockX());
            int minZ = Math.max(box.minZ(), chunkPos.getMinBlockZ());
            int maxZ = Math.min(box.maxZ(), chunkPos.getMaxBlockZ());
            for (int y = minY; y <= maxY; y++) {
                BlockState state = stateAtY.apply(y);
                LevelChunkSection section = chunk.getSection(chunk.getSectionIndex(y));
                for (int x = minX; x <= maxX; x++) {
                    for (int z = minZ; z <= maxZ; z++) {
                        section.setBlockState(x & 15, y & 15, z & 15, state, false);
                    }
                }
            }
            Heightmap.primeHeightmaps(chunk, EnumSet.allOf(Heightmap.Types.class));
        }
    }

    public static void raiseGround(ServerLevel level, BoundingBox box, int surface, BlockState state) {
        BoundingBox area = new BoundingBox(
                box.minX() - 8, level.getMinY() + 1, box.minZ() - 8,
                box.maxX() + 8, surface, box.maxZ() + 8
        );
        fill(level, area, y -> state);
    }

    public static void fillBlocks(ServerLevel level, BlockPos from, BlockPos to, BlockState state) {
        for (BlockPos pos : BlockPos.betweenClosed(from, to)) {
            level.setBlock(pos, state, 2);
        }
    }

    public record Container(BlockPos pos, BlockState state, @Nullable ResourceKey<LootTable> lootTable) {}

    public static List<Container> chests(ServerLevel level, BoundingBox box) {
        List<Container> containers = new ArrayList<>();
        for (ChunkPos chunkPos : chunks(box)) {
            LevelChunk chunk = level.getChunk(
                    SectionPos.blockToSectionCoord(chunkPos.getMinBlockX()), SectionPos.blockToSectionCoord(chunkPos.getMinBlockZ())
            );
            for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                BlockState state = blockEntity.getBlockState();
                if (!(blockEntity instanceof RandomizableContainer container) || !state.hasProperty(ChestBlock.FACING)) continue;
                containers.add(new Container(blockEntity.getBlockPos(), state, container.getLootTable()));
            }
        }
        return containers;
    }

    public static <T> List<T> entities(ServerLevel level, Class<T> type, BoundingBox box) {
        List<T> entities = new ArrayList<>();
        for (Entity entity : level.getEntities((Entity) null, AABB.of(box).inflate(2), type::isInstance)) {
            entities.add(type.cast(entity));
        }
        return entities;
    }
}
