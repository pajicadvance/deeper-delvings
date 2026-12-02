package me.pajic.deeper_delvings.worldgen.dungeon;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class SoulSandValleyDungeon {

    private static final int HALF_LENGTH = 4;
    private static final int HALF_WIDTH = 3;
    private static final int SPINE_HEIGHT = 5;

    public static boolean place(WorldGenLevel level, RandomSource random, BlockPos start, NetherDungeonType type) {
        BlockPos.MutableBlockPos scan = start.mutable();
        if (!NetherDungeonUtil.scanToFloor(level, scan, pos ->
                level.getBlockState(pos).is(Blocks.SOUL_SAND) || NetherDungeonUtil.isSturdyFloor(level, pos)
        )) return false;
        BlockPos origin = scan.immutable();
        if (NetherDungeonUtil.hasSpawnerNearby(level, origin, 10)) return false;
        Direction.Axis lengthAxis = random.nextBoolean() ? Direction.Axis.X : Direction.Axis.Z;
        Direction.Axis widthAxis = lengthAxis == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X;
        Frame frame = new Frame(origin, lengthAxis);

        int floorSolid = 0;
        int floorTotal = 0;
        int air = 0;
        int volume = 0;
        for (int l = -HALF_LENGTH - 4; l <= HALF_LENGTH + 2; l++) {
            for (int w = -HALF_WIDTH; w <= HALF_WIDTH; w++) {
                floorTotal++;
                if (NetherDungeonUtil.isFloorBlock(level.getBlockState(frame.at(l, -1, w)))) floorSolid++;
                for (int y = 0; y <= SPINE_HEIGHT; y++) {
                    BlockPos pos = frame.at(l, y, w);
                    if (!level.getFluidState(pos).isEmpty()) return false;
                    volume++;
                    if (level.getBlockState(pos).isAir()) air++;
                }
            }
        }
        if ((float) floorSolid / floorTotal < 0.8F || (float) air / volume < 0.8F) return false;

        BlockState vertical = NetherDungeonUtil.pillar(Blocks.BONE_BLOCK.defaultBlockState(), Direction.Axis.Y);
        BlockState lengthwise = NetherDungeonUtil.pillar(Blocks.BONE_BLOCK.defaultBlockState(), lengthAxis);
        BlockState crosswise = NetherDungeonUtil.pillar(Blocks.BONE_BLOCK.defaultBlockState(), widthAxis);

        for (int l = -HALF_LENGTH; l <= HALF_LENGTH; l++) {
            for (int w = -HALF_WIDTH; w <= HALF_WIDTH; w++) {
                NetherDungeonUtil.set(level, frame.at(l, -1, w), random.nextInt(3) == 0 ?
                        Blocks.SOUL_SAND.defaultBlockState() : Blocks.SOUL_SOIL.defaultBlockState());
                if (Math.abs(w) < HALF_WIDTH) {
                    for (int y = 0; y < SPINE_HEIGHT; y++) {
                        NetherDungeonUtil.set(level, frame.at(l, y, w), Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }

        for (int l = -HALF_LENGTH; l <= HALF_LENGTH; l++) {
            NetherDungeonUtil.set(level, frame.at(l, SPINE_HEIGHT, 0), lengthwise);
        }
        NetherDungeonUtil.set(level, frame.at(-HALF_LENGTH - 1, SPINE_HEIGHT - 1, 0), lengthwise);
        NetherDungeonUtil.set(level, frame.at(-HALF_LENGTH - 2, SPINE_HEIGHT - 2, 0), lengthwise);
        NetherDungeonUtil.set(level, frame.at(HALF_LENGTH + 1, SPINE_HEIGHT - 1, 0), lengthwise);
        NetherDungeonUtil.set(level, frame.at(HALF_LENGTH + 2, SPINE_HEIGHT - 2, 0), lengthwise);

        for (int l = -HALF_LENGTH + 1; l <= HALF_LENGTH - 1; l += 2) {
            for (int side = -1; side <= 1; side += 2) {
                for (int y = 0; y < SPINE_HEIGHT - 1; y++) {
                    NetherDungeonUtil.set(level, frame.at(l, y, side * HALF_WIDTH), vertical);
                }
                NetherDungeonUtil.set(level, frame.at(l, SPINE_HEIGHT - 1, side * (HALF_WIDTH - 1)), crosswise);
                NetherDungeonUtil.set(level, frame.at(l, SPINE_HEIGHT, side), crosswise);
            }
        }

        int skull = -HALF_LENGTH - 3;
        for (int y = 0; y <= 2; y++) {
            for (int w = -1; w <= 1; w++) {
                boolean eye = y == 1 && w != 0;
                NetherDungeonUtil.set(level, frame.at(skull, y, w), eye ? Blocks.AIR.defaultBlockState() : vertical);
                NetherDungeonUtil.set(level, frame.at(skull - 1, y, w), vertical);
            }
        }

        NetherDungeonUtil.placeSpawner(level, origin, type.spawnerMob(random), random);
        int chests = 1 + random.nextInt(2);
        int firstSide = random.nextBoolean() ? 1 : -1;
        for (int i = 0; i < chests; i++) {
            int side = i == 0 ? firstSide : -firstSide;
            int l = (random.nextInt(3) - 1) * 2;
            BlockPos pos = frame.at(l, 0, side * (HALF_WIDTH - 1));
            NetherDungeonUtil.placeChest(level, pos, frame.facingInwards(side), random, type.lootTable());
        }
        return true;
    }

    private record Frame(BlockPos origin, Direction.Axis lengthAxis) {

        BlockPos at(int length, int y, int width) {
            return lengthAxis == Direction.Axis.X ? origin.offset(length, y, width) : origin.offset(width, y, length);
        }

        Direction facingInwards(int side) {
            if (lengthAxis == Direction.Axis.X) return side > 0 ? Direction.NORTH : Direction.SOUTH;
            return side > 0 ? Direction.WEST : Direction.EAST;
        }
    }
}
