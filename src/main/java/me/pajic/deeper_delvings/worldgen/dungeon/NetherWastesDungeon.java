package me.pajic.deeper_delvings.worldgen.dungeon;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class NetherWastesDungeon {

    private static final int HEIGHT = 3;

    public static boolean place(WorldGenLevel level, RandomSource random, BlockPos origin, NetherDungeonType type) {
        int xRadius = random.nextInt(2) + 2;
        int zRadius = random.nextInt(2) + 2;
        int minX = -xRadius - 1;
        int maxX = xRadius + 1;
        int minZ = -zRadius - 1;
        int maxZ = zRadius + 1;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        int openings = 0;
        for (int dx = minX; dx <= maxX; dx++) {
            for (int dy = -1; dy <= HEIGHT + 1; dy++) {
                for (int dz = minZ; dz <= maxZ; dz++) {
                    pos.setWithOffset(origin, dx, dy, dz);
                    if (!level.getFluidState(pos).isEmpty()) return false;
                    boolean solid = level.getBlockState(pos).isSolid();
                    if ((dy == -1 || dy == HEIGHT + 1) && !solid) return false;
                    boolean wall = dx == minX || dx == maxX || dz == minZ || dz == maxZ;
                    if (wall && dy == 0 && level.isEmptyBlock(pos) && level.isEmptyBlock(pos.above())) openings++;
                }
            }
        }
        if (openings < 1 || openings > 8) return false;
        if (NetherDungeonUtil.hasSpawnerNearby(level, origin, 8)) return false;

        for (int dx = minX; dx <= maxX; dx++) {
            for (int dy = HEIGHT + 1; dy >= -1; dy--) {
                for (int dz = minZ; dz <= maxZ; dz++) {
                    pos.setWithOffset(origin, dx, dy, dz);
                    BlockState state = level.getBlockState(pos);
                    boolean edge = dx == minX || dx == maxX || dz == minZ || dz == maxZ || dy == -1 || dy == HEIGHT + 1;
                    if (!edge) {
                        if (!state.is(Blocks.CHEST) && !state.is(Blocks.SPAWNER)) {
                            NetherDungeonUtil.set(level, pos, Blocks.AIR.defaultBlockState());
                        }
                    } else if (dy != -1 && dy != HEIGHT + 1 && !level.getBlockState(pos.below()).isSolid()) {
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                    } else if (state.isSolid() && !state.is(Blocks.CHEST)) {
                        int crackedChance = dy == -1 ? 3 : 5;
                        NetherDungeonUtil.set(level, pos, random.nextInt(crackedChance) == 0 ?
                                Blocks.CRACKED_NETHER_BRICKS.defaultBlockState() :
                                Blocks.NETHER_BRICKS.defaultBlockState());
                    }
                }
            }
        }

        for (int chest = 0; chest < 2; chest++) {
            for (int attempt = 0; attempt < 3; attempt++) {
                pos.setWithOffset(
                        origin,
                        random.nextInt(xRadius * 2 + 1) - xRadius,
                        0,
                        random.nextInt(zRadius * 2 + 1) - zRadius
                );
                if (!level.isEmptyBlock(pos)) continue;
                int walls = 0;
                for (Direction direction : Direction.Plane.HORIZONTAL) {
                    if (level.getBlockState(pos.relative(direction)).isSolid()) walls++;
                }
                if (walls == 1) {
                    NetherDungeonUtil.placeChestAgainstWall(level, pos.immutable(), random, type.lootTable());
                    break;
                }
            }
        }

        NetherDungeonUtil.placeSpawner(level, origin, type.spawnerMob(random), random);
        return true;
    }
}
