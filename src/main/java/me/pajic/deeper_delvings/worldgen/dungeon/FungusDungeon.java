package me.pajic.deeper_delvings.worldgen.dungeon;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

public class FungusDungeon {

    private static final float TRUNK_RADIUS_SQ = 5.0F;
    private static final float ROOT_RADIUS_SQ = 8.0F;
    private static final float CAP_RADIUS = 7.5F;
    private static final float CAP_HEIGHT = 8.0F;
    private static final float ROOM_RADIUS = 6.0F;
    private static final float ROOM_HEIGHT = 6.5F;
    private static final float FOLIAGE_RADIUS = 4.0F;
    private static final int SKIRT_DEPTH = 2;
    private static final int OPENING_HEIGHT = 3;

    public static boolean place(WorldGenLevel level, RandomSource random, BlockPos start, NetherDungeonType type) {
        boolean crimson = type == NetherDungeonType.CRIMSON_FOREST;
        Block nylium = crimson ? Blocks.CRIMSON_NYLIUM : Blocks.WARPED_NYLIUM;
        BlockPos.MutableBlockPos scan = start.mutable();
        if (!NetherDungeonUtil.scanToFloor(level, scan, pos -> level.getBlockState(pos).is(nylium))) return false;
        BlockPos origin = scan.immutable();
        int trunkHeight = 9 + random.nextInt(4);
        BlockPos floor = origin.above(trunkHeight);
        if (NetherDungeonUtil.hasSpawnerNearby(level, floor.above(), 12)) return false;
        if (NetherDungeonUtil.diskRatio(
                level, origin, 2.5F, -1, -1, NetherDungeonUtil::isFloorBlock
        ) < 0.8F) return false;
        if (NetherDungeonUtil.diskRatio(
                level, origin, 3.0F, 0, trunkHeight - SKIRT_DEPTH - 1, FungusDungeon::isOpen
        ) < 0.75F) return false;
        if (NetherDungeonUtil.diskRatio(
                level, floor, CAP_RADIUS + 0.5F, -SKIRT_DEPTH, (int) CAP_HEIGHT + 1, FungusDungeon::isOpen
        ) < 0.7F) return false;

        BlockState stem = NetherDungeonUtil.pillar(
                (crimson ? Blocks.CRIMSON_STEM : Blocks.WARPED_STEM).defaultBlockState(), Direction.Axis.Y
        );
        BlockState hyphae = NetherDungeonUtil.pillar(
                (crimson ? Blocks.CRIMSON_HYPHAE : Blocks.WARPED_HYPHAE).defaultBlockState(), Direction.Axis.Y
        );
        BlockState wart = (crimson ? Blocks.NETHER_WART_BLOCK : Blocks.WARPED_WART_BLOCK).defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                int distanceSq = dx * dx + dz * dz;
                if (distanceSq <= TRUNK_RADIUS_SQ) {
                    NetherDungeonUtil.set(level, pos.setWithOffset(origin, dx, -1, dz), nylium.defaultBlockState());
                    for (int dy = 0; dy < trunkHeight; dy++) NetherDungeonUtil.set(
                            level, pos.setWithOffset(origin, dx, dy, dz), stem
                    );
                } else if (distanceSq <= ROOT_RADIUS_SQ && random.nextInt(3) != 0) {
                    int rootHeight = 1 + random.nextInt(2);
                    for (int dy = 0; dy < rootHeight; dy++) NetherDungeonUtil.set(
                            level, pos.setWithOffset(origin, dx, dy, dz), stem
                    );
                }
            }
        }

        int openings = 2 + random.nextInt(2);
        float firstAngle = random.nextFloat() * Mth.TWO_PI;
        float[] openingAngles = new float[openings];
        for (int i = 0; i < openings; i++) openingAngles[i] = firstAngle + i * Mth.TWO_PI / openings;

        int capRadius = (int) Math.ceil(CAP_RADIUS);
        List<BlockPos> skirtEdge = new ArrayList<>();
        for (int dx = -capRadius; dx <= capRadius; dx++) {
            for (int dz = -capRadius; dz <= capRadius; dz++) {
                float horizontalSq = dx * dx + dz * dz;
                if (horizontalSq > CAP_RADIUS * CAP_RADIUS) continue;
                boolean inOpening = isInOpening(dx, dz, openingAngles);
                if (horizontalSq <= ROOM_RADIUS * ROOM_RADIUS) {
                    NetherDungeonUtil.set(level, pos.setWithOffset(floor, dx, 0, dz), hyphae);
                } else {
                    for (int dy = -SKIRT_DEPTH; dy <= 0; dy++) {
                        if (dy == -SKIRT_DEPTH && random.nextInt(3) == 0) continue;
                        placeCapBlock(level, random, pos.setWithOffset(floor, dx, dy, dz), wart);
                    }
                    skirtEdge.add(new BlockPos(dx, -SKIRT_DEPTH - 1, dz));
                }
                for (int dy = 1; dy <= CAP_HEIGHT; dy++) {
                    float outer = horizontalSq / (CAP_RADIUS * CAP_RADIUS) + (dy * dy) / (CAP_HEIGHT * CAP_HEIGHT);
                    float inner = horizontalSq / (ROOM_RADIUS * ROOM_RADIUS) + (dy * dy) / (ROOM_HEIGHT * ROOM_HEIGHT);
                    pos.setWithOffset(floor, dx, dy, dz);
                    if (inner <= 1 || (inOpening && dy <= OPENING_HEIGHT)) {
                        if (outer <= 1 || inner <= 1) NetherDungeonUtil.set(level, pos, Blocks.AIR.defaultBlockState());
                    } else if (outer <= 1) {
                        placeCapBlock(level, random, pos, wart);
                    }
                }
            }
        }

        decorateRoom(level, random, floor, nylium.defaultBlockState(), openingAngles, crimson);

        for (BlockPos offset : skirtEdge) {
            if (random.nextInt(crimson ? 3 : 8) != 0) continue;
            if (crimson) {
                hangWeepingVines(
                        level,
                        pos.setWithOffset(floor, offset.getX(), offset.getY(), offset.getZ()),
                        2 + random.nextInt(5)
                );
            }
        }
        if (!crimson) {
            for (int i = 0; i < 6; i++) {
                float angle = random.nextFloat() * Mth.TWO_PI;
                int dx = Math.round(Mth.cos(angle) * 3.5F);
                int dz = Math.round(Mth.sin(angle) * 3.5F);
                growTwistingVines(level, pos.setWithOffset(origin, dx, 0, dz), 2 + random.nextInt(6));
            }
        }

        BlockPos spawner = floor.above();
        NetherDungeonUtil.placeSpawner(level, spawner, type.spawnerMob(random), random);
        int chests = 1 + random.nextInt(2);
        for (int i = 0; i < chests; i++) {
            float angle = firstAngle + Mth.PI / openings + i * Mth.TWO_PI / openings;
            int dx = Math.round(Mth.cos(angle) * 4.5F);
            int dz = Math.round(Mth.sin(angle) * 4.5F);
            NetherDungeonUtil.placeChest(
                    level,
                    spawner.offset(dx, 0, dz),
                    NetherDungeonUtil.facingTowardsCenter(dx, dz),
                    random,
                    type.lootTable()
            );
        }
        return true;
    }

    private static boolean isInOpening(int dx, int dz, float[] angles) {
        for (float angle : angles) {
            float along = dx * Mth.cos(angle) + dz * Mth.sin(angle);
            float across = -dx * Mth.sin(angle) + dz * Mth.cos(angle);
            if (along > ROOM_RADIUS - 2 && Math.abs(across) <= 1.2F) return true;
        }
        return false;
    }

    private static void decorateRoom(
            WorldGenLevel level, RandomSource random, BlockPos floor, BlockState nylium, float[] openingAngles, boolean crimson
    ) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int roomRadius = (int) ROOM_RADIUS;
        for (int dx = -roomRadius; dx <= roomRadius; dx++) {
            for (int dz = -roomRadius; dz <= roomRadius; dz++) {
                float horizontalSq = dx * dx + dz * dz;
                if (horizontalSq < FOLIAGE_RADIUS * FOLIAGE_RADIUS) continue;
                if (horizontalSq / (ROOM_RADIUS * ROOM_RADIUS) + 1 / (ROOM_HEIGHT * ROOM_HEIGHT) > 1) continue;
                if (random.nextInt(4) == 0) continue;
                NetherDungeonUtil.set(level, pos.setWithOffset(floor, dx, 0, dz), nylium);
                if (isInOpening(dx, dz, openingAngles) || random.nextInt(2) == 0) continue;
                pos.move(Direction.UP);
                if (level.getBlockState(pos).isAir()) level.setBlock(pos, foliage(random, crimson), 2);
            }
        }
    }

    private static BlockState foliage(RandomSource random, boolean crimson) {
        int roll = random.nextInt(10);
        if (crimson) return (roll < 7 ? Blocks.CRIMSON_ROOTS : Blocks.CRIMSON_FUNGUS).defaultBlockState();
        if (roll < 5) return Blocks.WARPED_ROOTS.defaultBlockState();
        return (roll < 8 ? Blocks.NETHER_SPROUTS : Blocks.WARPED_FUNGUS).defaultBlockState();
    }

    private static void hangWeepingVines(WorldGenLevel level, BlockPos.MutableBlockPos pos, int length) {
        if (!level.getBlockState(pos.above()).isFaceSturdy(level, pos.above(), Direction.DOWN)) return;
        for (int i = 0; i < length; i++) {
            if (!level.getBlockState(pos).isAir()) return;
            boolean tip = i == length - 1 || !level.getBlockState(pos.below()).isAir();
            level.setBlock(pos, (tip ? Blocks.WEEPING_VINES : Blocks.WEEPING_VINES_PLANT).defaultBlockState(), 2);
            if (tip) return;
            pos.move(Direction.DOWN);
        }
    }

    private static void growTwistingVines(WorldGenLevel level, BlockPos.MutableBlockPos pos, int length) {
        if (!level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)) return;
        for (int i = 0; i < length; i++) {
            if (!level.getBlockState(pos).isAir()) return;
            boolean tip = i == length - 1 || !level.getBlockState(pos.above()).isAir();
            level.setBlock(pos, (tip ? Blocks.TWISTING_VINES : Blocks.TWISTING_VINES_PLANT).defaultBlockState(), 2);
            if (tip) return;
            pos.move(Direction.UP);
        }
    }

    private static boolean isOpen(BlockState state) {
        return state.isAir() || state.is(BlockTags.REPLACEABLE) || state.is(BlockTags.WART_BLOCKS) ||
                state.is(Blocks.SHROOMLIGHT) || state.is(Blocks.WEEPING_VINES) || state.is(Blocks.WEEPING_VINES_PLANT) ||
                state.is(Blocks.TWISTING_VINES) || state.is(Blocks.TWISTING_VINES_PLANT);
    }

    private static void placeCapBlock(WorldGenLevel level, RandomSource random, BlockPos pos, BlockState wart) {
        NetherDungeonUtil.set(level, pos, random.nextInt(10) == 0 ? Blocks.SHROOMLIGHT.defaultBlockState() : wart);
    }
}
