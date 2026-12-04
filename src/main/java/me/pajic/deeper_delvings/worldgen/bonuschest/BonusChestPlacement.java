package me.pajic.deeper_delvings.worldgen.bonuschest;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import me.pajic.deeper_delvings.DeeperDelvings;
import me.pajic.deeper_delvings.util.ModCodecs;
import me.pajic.deeper_delvings.worldgen.ChestVariants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.world.level.storage.loot.LootTable;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

public record BonusChestPlacement(
        HolderSet<Structure> structures,
        HolderSet<Block> floorBlocks,
        Optional<HolderSet<Block>> spaceBlocks,
        float chance,
        ResourceKey<LootTable> lootTable,
        Block chestBlock
) {

    public static final ResourceKey<Registry<BonusChestPlacement>> REGISTRY = ResourceKey.createRegistryKey(
            DeeperDelvings.id("bonus_chest")
    );

    private static final Codec<HolderSet<Structure>> STRUCTURES_CODEC = ModCodecs.holderSet(Registries.STRUCTURE);
    private static final Codec<HolderSet<Block>> BLOCKS_CODEC = ModCodecs.holderSet(Registries.BLOCK);

    public static final Codec<BonusChestPlacement> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            STRUCTURES_CODEC.fieldOf("structures").forGetter(BonusChestPlacement::structures),
            BLOCKS_CODEC.fieldOf("floor_blocks").forGetter(BonusChestPlacement::floorBlocks),
            BLOCKS_CODEC.optionalFieldOf("space_blocks").forGetter(BonusChestPlacement::spaceBlocks),
            Codec.floatRange(0F, 1F).fieldOf("chance").forGetter(BonusChestPlacement::chance),
            ResourceKey.codec(Registries.LOOT_TABLE).fieldOf("loot_table").forGetter(BonusChestPlacement::lootTable),
            BuiltInRegistries.BLOCK.byNameCodec().optionalFieldOf("chest_block", Blocks.CHEST).forGetter(BonusChestPlacement::chestBlock)
    ).apply(instance, BonusChestPlacement::new));

    public static void placeAll(
            WorldGenLevel level, RandomSource random, BoundingBox chunkBB, Structure structure, PiecesContainer pieces
    ) {
        level.registryAccess().lookup(REGISTRY).ifPresent(placements -> {
            if (placements.size() == 0) return;
            Holder<Structure> holder = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).wrapAsHolder(structure);
            BoundingBox structureBB = null;
            for (BonusChestPlacement placement : placements) {
                if (!placement.structures().contains(holder)) continue;
                if (structureBB == null) structureBB = pieces.calculateBoundingBox();
                placement.place(level, random, chunkBB, structureBB);
            }
        });
    }

    private void place(WorldGenLevel level, RandomSource random, BoundingBox chunkBB, BoundingBox structureBB) {
        if (!chunkBB.intersects(structureBB)) return;
        int minX = Math.max(chunkBB.minX(), structureBB.minX());
        int maxX = Math.min(chunkBB.maxX(), structureBB.maxX());
        int minY = Math.max(chunkBB.minY(), structureBB.minY());
        int maxY = Math.min(chunkBB.maxY(), structureBB.maxY());
        int minZ = Math.max(chunkBB.minZ(), structureBB.minZ());
        int maxZ = Math.min(chunkBB.maxZ(), structureBB.maxZ());
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y < maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    pos.set(x, y, z);
                    if (level.getBlockState(pos).is(floorBlocks)) {
                        BlockPos pos1 = pos.above();
                        if (isSpace(level.getBlockState(pos1)) && isEnclosed(pos1, level, structureBB)) {
                            Direction dir = checkSides(pos1, level);
                            if (dir != null && random.nextFloat() < chance) {
                                createChest(level, chunkBB, random, pos1, dir);
                            }
                        }
                    }
                }
            }
        }
    }

    private boolean isSpace(BlockState state) {
        return spaceBlocks.map(state::is).orElseGet(() -> state.is(BlockTags.AIR));
    }

    private boolean isEnclosed(BlockPos pos, WorldGenLevel level, BoundingBox structureBoundingBox) {
        BlockPos.MutableBlockPos pos1 = pos.mutable().move(Direction.UP);
        while (structureBoundingBox.isInside(pos1)) {
            BlockState state = level.getBlockState(pos1);
            if (!isSpace(state) && state.isFaceSturdy(level, pos1, Direction.DOWN)) return true;
            pos1.move(Direction.UP);
        }
        return false;
    }

    @Nullable
    private Direction checkSides(BlockPos pos, WorldGenLevel level) {
        Map<Direction, Boolean> states = new EnumMap<>(Direction.class);
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            states.put(dir, isSpace(level.getBlockState(pos.relative(dir))));
        }
        if (states.containsValue(false)) {
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                if (states.get(dir) && !states.get(dir.getOpposite())) return dir;
            }
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                if (states.get(dir)) return dir;
            }
        }
        return null;
    }

    private void createChest(
            WorldGenLevel level, BoundingBox chunkBB, RandomSource random, BlockPos pos, Direction facing
    ) {
        Block block = ChestVariants.configuredChest(chestBlock);
        if (!chunkBB.isInside(pos) || level.getBlockState(pos).is(block)) return;
        level.setBlock(pos, block.defaultBlockState()
                .trySetValue(BlockStateProperties.HORIZONTAL_FACING, facing)
                .trySetValue(BlockStateProperties.WATERLOGGED, level.getFluidState(pos).is(FluidTags.WATER)), 2);
        RandomizableContainer.setBlockEntityLootTable(level, random, pos, lootTable);
    }
}
