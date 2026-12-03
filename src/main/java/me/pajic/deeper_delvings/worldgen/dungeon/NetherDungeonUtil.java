package me.pajic.deeper_delvings.worldgen.dungeon;

import me.pajic.deeper_delvings.mixin.worldgen.dungeon.BaseSpawnerAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.InclusiveRange;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.Optional;
import java.util.function.Predicate;

public class NetherDungeonUtil {

    private static final SpawnData.CustomSpawnRules ANY_LIGHT = new SpawnData.CustomSpawnRules(
            new InclusiveRange<>(0, 15), new InclusiveRange<>(0, 15)
    );

    public static void set(WorldGenLevel level, BlockPos pos, BlockState state) {
        if (!level.getBlockState(pos).is(BlockTags.FEATURES_CANNOT_REPLACE)) level.setBlock(pos, state, 2);
    }

    public static BlockState pillar(BlockState state, Direction.Axis axis) {
        return state.setValue(RotatedPillarBlock.AXIS, axis);
    }

    public static boolean isSturdyFloor(WorldGenLevel level, BlockPos pos) {
        return level.getBlockState(pos).isFaceSturdy(level, pos, Direction.UP);
    }

    public static boolean scanToFloor(WorldGenLevel level, BlockPos.MutableBlockPos pos, Predicate<BlockPos> floor) {
        int seaLevel = level.getSeaLevel();
        int ceiling = ceilingY(level);
        if (pos.getY() > ceiling) pos.setY(ceiling);
        while (pos.getY() > seaLevel) {
            if (level.getBlockState(pos).isAir() && floor.test(pos.below())) return true;
            pos.move(Direction.DOWN);
        }
        return false;
    }

    public static int ceilingY(WorldGenLevel level) {
        return level.getMinY() + level.dimensionType().logicalHeight() - 1;
    }

    public static float diskRatio(
            WorldGenLevel level, BlockPos center, float radius, int minDy, int maxDy, Predicate<BlockState> predicate
    ) {
        int r = (int) Math.ceil(radius);
        float radiusSq = radius * radius;
        int matching = 0;
        int total = 0;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                if (dx * dx + dz * dz > radiusSq) continue;
                for (int dy = minDy; dy <= maxDy; dy++) {
                    total++;
                    if (predicate.test(level.getBlockState(pos.setWithOffset(center, dx, dy, dz)))) matching++;
                }
            }
        }
        return total == 0 ? 0 : (float) matching / total;
    }

    public static boolean hasSpawnerNearby(WorldGenLevel level, BlockPos center, int radius) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                for (int dy = -radius / 2; dy <= radius / 2; dy++) {
                    if (level.getBlockState(pos.setWithOffset(center, dx, dy, dz)).is(Blocks.SPAWNER)) return true;
                }
            }
        }
        return false;
    }

    public static boolean isFloorBlock(BlockState state) {
        return state.isSolid() || state.is(Blocks.LAVA);
    }

    public static void placeSpawner(WorldGenLevel level, BlockPos pos, EntityType<?> type) {
        level.setBlock(pos, Blocks.SPAWNER.defaultBlockState(), 2);
        if (!(level.getBlockEntity(pos) instanceof SpawnerBlockEntity spawner)) return;
        CompoundTag entity = new CompoundTag();
        entity.putString("id", BuiltInRegistries.ENTITY_TYPE.getKey(type).toString());
        ((BaseSpawnerAccessor) spawner.getSpawner()).dd$setNextSpawnData(new SpawnData(
                entity, Optional.of(ANY_LIGHT), Optional.empty()
        ));
    }

    public static void placeChest(
            WorldGenLevel level, BlockPos pos, Direction facing, RandomSource random, ResourceKey<LootTable> lootTable
    ) {
        level.setBlock(pos, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing), 2);
        RandomizableContainer.setBlockEntityLootTable(level, random, pos, lootTable);
    }

    public static void placeChestAgainstWall(
            WorldGenLevel level, BlockPos pos, RandomSource random, ResourceKey<LootTable> lootTable
    ) {
        level.setBlock(pos, StructurePiece.reorient(level, pos, Blocks.CHEST.defaultBlockState()), 2);
        RandomizableContainer.setBlockEntityLootTable(level, random, pos, lootTable);
    }

    public static Direction facingTowardsCenter(int dx, int dz) {
        if (Math.abs(dx) >= Math.abs(dz)) return dx > 0 ? Direction.WEST : Direction.EAST;
        return dz > 0 ? Direction.NORTH : Direction.SOUTH;
    }
}
