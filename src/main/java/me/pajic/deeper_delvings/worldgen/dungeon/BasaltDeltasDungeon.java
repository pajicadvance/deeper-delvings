package me.pajic.deeper_delvings.worldgen.dungeon;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

public class BasaltDeltasDungeon {

    private static final float OUTER_RADIUS = 4.9F;
    private static final float RING_RADIUS = 3.9F;
    private static final float POOL_RADIUS = 2.0F;
    private static final int CLEAR_HEIGHT = 4;

    public static boolean place(WorldGenLevel level, RandomSource random, BlockPos start, NetherDungeonType type) {
        BlockPos.MutableBlockPos scan = start.mutable();
        if (!NetherDungeonUtil.scanToFloor(level, scan, pos -> NetherDungeonUtil.isSturdyFloor(level, pos))) return false;
        BlockPos origin = scan.immutable();
        if (NetherDungeonUtil.hasSpawnerNearby(level, origin, 10)) return false;
        if (NetherDungeonUtil.diskRatio(level, origin, OUTER_RADIUS, -1, -1, NetherDungeonUtil::isFloorBlock) < 0.75F) return false;
        if (NetherDungeonUtil.diskRatio(level, origin, OUTER_RADIUS, 0, CLEAR_HEIGHT, BlockState::isAir) < 0.6F) return false;

        BlockState basalt = NetherDungeonUtil.pillar(Blocks.BASALT.defaultBlockState(), Direction.Axis.Y);
        BlockState rim = Blocks.POLISHED_BLACKSTONE.defaultBlockState();
        float gapAngle = random.nextFloat() * Mth.TWO_PI;
        int r = (int) Math.ceil(OUTER_RADIUS);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        List<BlockPos> chestSpots = new ArrayList<>();

        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                float distance = Mth.sqrt(dx * dx + dz * dz);
                if (distance > OUTER_RADIUS) continue;
                for (int dy = 0; dy <= CLEAR_HEIGHT; dy++) {
                    NetherDungeonUtil.set(level, pos.setWithOffset(origin, dx, dy, dz), Blocks.AIR.defaultBlockState());
                }
                pos.setWithOffset(origin, dx, -1, dz);
                if (dx == 0 && dz == 0) {
                    NetherDungeonUtil.set(level, pos, Blocks.MAGMA_BLOCK.defaultBlockState());
                } else if (distance <= POOL_RADIUS) {
                    NetherDungeonUtil.set(level, pos, Blocks.LAVA.defaultBlockState());
                    BlockPos below = pos.below();
                    if (!level.getBlockState(below).isSolid()) NetherDungeonUtil.set(level, below, basalt);
                } else {
                    NetherDungeonUtil.set(level, pos, rim);
                }
                if (distance >= RING_RADIUS) {
                    float angle = (float) Mth.atan2(dz, dx);
                    float angleFromGap = Math.abs(Mth.wrapDegrees((angle - gapAngle) * Mth.RAD_TO_DEG));
                    boolean inGap = angleFromGap < 22 || angleFromGap > 158;
                    if (!inGap) {
                        int height = 3 + random.nextInt(4);
                        for (int dy = 0; dy < height; dy++) {
                            NetherDungeonUtil.set(level, pos.setWithOffset(origin, dx, dy, dz), basalt);
                        }
                    }
                } else if (distance > POOL_RADIUS + 0.5F && distance < RING_RADIUS - 0.5F) {
                    chestSpots.add(new BlockPos(dx, 0, dz));
                }
            }
        }

        NetherDungeonUtil.placeSpawner(level, origin, type.spawnerMob(random), random);
        int chests = 1 + random.nextInt(2);
        for (int i = 0; i < chests && !chestSpots.isEmpty(); i++) {
            BlockPos offset = chestSpots.remove(random.nextInt(chestSpots.size()));
            NetherDungeonUtil.placeChest(
                    level, origin.offset(offset),
                    NetherDungeonUtil.facingTowardsCenter(offset.getX(), offset.getZ()),
                    random, type.lootTable()
            );
            chestSpots.removeIf(spot -> spot.distManhattan(offset) < 3);
        }
        return true;
    }
}
