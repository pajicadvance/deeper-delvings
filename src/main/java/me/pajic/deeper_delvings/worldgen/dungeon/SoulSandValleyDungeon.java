package me.pajic.deeper_delvings.worldgen.dungeon;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.List;

public class SoulSandValleyDungeon {

    private static final int HALF_LENGTH = 4;
    private static final int HALF_WIDTH = 3;
    private static final int SPINE_HEIGHT = 5;
    private static final float INTEGRITY = 0.9F;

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

        Bones bones = new Bones(level, random, frame, lengthAxis, widthAxis);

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

        int chests = 1 + random.nextInt(2);
        int firstSide = random.nextBoolean() ? 1 : -1;
        List<BlockPos> chestOffsets = new ArrayList<>();
        for (int i = 0; i < chests; i++) {
            chestOffsets.add(new BlockPos((random.nextInt(3) - 1) * 2, 0, (i == 0 ? firstSide : -firstSide) * (HALF_WIDTH - 1)));
        }

        switch (random.nextInt(4)) {
            case 0 -> placeRibcage(bones);
            case 1 -> placeSpineArch(bones);
            case 2 -> placeSkull(bones);
            default -> placeScatteredBones(bones, random, chestOffsets);
        }

        NetherDungeonUtil.placeSpawner(level, origin, type.spawnerMob(random));
        for (BlockPos offset : chestOffsets) {
            BlockPos pos = frame.at(offset.getX(), 0, offset.getZ());
            NetherDungeonUtil.placeChest(level, pos, frame.facingInwards(Integer.signum(offset.getZ())), random, type.lootTable());
        }
        return true;
    }

    private static void placeRibcage(Bones bones) {
        for (int l = -HALF_LENGTH; l <= HALF_LENGTH; l++) bones.lengthwise(l, SPINE_HEIGHT, 0);
        bones.lengthwise(-HALF_LENGTH - 1, SPINE_HEIGHT - 1, 0);
        bones.lengthwise(-HALF_LENGTH - 2, SPINE_HEIGHT - 2, 0);
        bones.lengthwise(HALF_LENGTH + 1, SPINE_HEIGHT - 1, 0);
        bones.lengthwise(HALF_LENGTH + 2, SPINE_HEIGHT - 2, 0);
        for (int l = -HALF_LENGTH + 1; l <= HALF_LENGTH - 1; l += 2) {
            for (int side = -1; side <= 1; side += 2) {
                for (int y = 0; y < SPINE_HEIGHT - 1; y++) bones.vertical(l, y, side * HALF_WIDTH);
                bones.crosswise(l, SPINE_HEIGHT - 1, side * (HALF_WIDTH - 1));
                bones.crosswise(l, SPINE_HEIGHT, side);
            }
        }
        placeSmallSkull(bones, -HALF_LENGTH - 3);
    }

    private static void placeSpineArch(Bones bones) {
        int reach = HALF_LENGTH + 2;
        for (int l = -reach; l <= reach; l++) {
            int height = archHeight(l, reach);
            int inner = l == 0 ? height : Math.max(height, archHeight(l - Integer.signum(l), reach) - 1);
            for (int y = height; y <= inner; y++) {
                if (inner > height) bones.vertical(l, y, 0);
                else bones.lengthwise(l, y, 0);
            }
            if (l % 2 == 0 && height >= 2) {
                bones.crosswise(l, height, -1);
                bones.crosswise(l, height, 1);
                if (height >= 4) bones.vertical(l, height - 1, -2);
                if (height >= 4) bones.vertical(l, height - 1, 2);
            }
        }
        placeSmallSkull(bones, -reach - 1);
    }

    private static int archHeight(int l, int reach) {
        return Math.round(SPINE_HEIGHT * (1F - (float) (l * l) / (reach * reach)));
    }

    private static void placeSkull(Bones bones) {
        for (int l = -HALF_WIDTH; l <= HALF_WIDTH; l++) {
            for (int w = -HALF_WIDTH; w <= HALF_WIDTH; w++) {
                for (int y = 0; y <= SPINE_HEIGHT; y++) {
                    float shape = skullShape(l, y, w);
                    if (shape > 1 || shape < 0.6F) continue;
                    boolean front = l < 0 && skullShape(l - 1, y, w) > 1;
                    boolean mouth = front && y <= 1 && Math.abs(w) <= 1;
                    boolean nose = front && y == 2 && w == 0;
                    boolean eye = front && y == 3 && Math.abs(w) >= 1 && Math.abs(w) <= 2;
                    if (mouth || nose || eye) continue;
                    bones.vertical(l, y, w);
                }
            }
        }
        bones.vertical(-HALF_WIDTH - 1, 0, -2);
        bones.vertical(-HALF_WIDTH - 1, 0, 2);
        for (int l = HALF_WIDTH + 1; l <= HALF_LENGTH + 2; l++) bones.lengthwise(l, l == HALF_WIDTH + 1 ? 1 : 0, 0);
    }

    private static float skullShape(int l, int y, int w) {
        float radius = HALF_WIDTH + 0.5F;
        float height = SPINE_HEIGHT - 0.5F;
        return (l * l + w * w) / (radius * radius) + (y * y) / (height * height);
    }

    private static void placeScatteredBones(Bones bones, RandomSource random, List<BlockPos> chestOffsets) {
        int segments = 6 + random.nextInt(4);
        for (int i = 0; i < segments; i++) {
            int l = random.nextInt(2 * HALF_LENGTH + 3) - HALF_LENGTH - 2;
            int w = random.nextInt(2 * HALF_WIDTH + 1) - HALF_WIDTH;
            int length = 2 + random.nextInt(3);
            int kind = random.nextInt(3);
            for (int j = 0; j < length; j++) {
                int bl = kind == 0 ? l + j : l;
                int bw = kind == 1 ? w + j : w;
                int by = kind == 2 ? j : 0;
                if (Math.abs(bl) <= 1 && Math.abs(bw) <= 1) break;
                if (Math.abs(bw) > HALF_WIDTH || isNearChest(bl, bw, chestOffsets)) break;
                switch (kind) {
                    case 0 -> bones.lengthwise(bl, by, bw);
                    case 1 -> bones.crosswise(bl, by, bw);
                    default -> bones.vertical(bl, by, bw);
                }
            }
        }
        placeSmallSkull(bones, -HALF_LENGTH - 3);
    }

    private static boolean isNearChest(int l, int w, List<BlockPos> chestOffsets) {
        for (BlockPos offset : chestOffsets) {
            if (Math.abs(offset.getX() - l) <= 1 && Math.abs(offset.getZ() - w) <= 1) return true;
        }
        return false;
    }

    private static void placeSmallSkull(Bones bones, int skull) {
        for (int y = 0; y <= 2; y++) {
            for (int w = -1; w <= 1; w++) {
                if (y != 1 || w == 0) bones.vertical(skull, y, w);
                bones.vertical(skull - 1, y, w);
            }
        }
    }

    private record Bones(WorldGenLevel level, RandomSource random, Frame frame, Direction.Axis lengthAxis, Direction.Axis widthAxis) {

        void vertical(int l, int y, int w) {
            place(l, y, w, Direction.Axis.Y);
        }

        void lengthwise(int l, int y, int w) {
            place(l, y, w, lengthAxis);
        }

        void crosswise(int l, int y, int w) {
            place(l, y, w, widthAxis);
        }

        private void place(int l, int y, int w, Direction.Axis axis) {
            if (random.nextFloat() >= INTEGRITY) return;
            NetherDungeonUtil.set(level, frame.at(l, y, w), NetherDungeonUtil.pillar(Blocks.BONE_BLOCK.defaultBlockState(), axis));
        }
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
