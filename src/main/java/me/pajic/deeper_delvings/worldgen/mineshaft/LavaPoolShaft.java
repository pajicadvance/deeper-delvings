package me.pajic.deeper_delvings.worldgen.mineshaft;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

public class LavaPoolShaft {

    private static final float CHANCE = 0.5F;
    private static final int MAX_LENGTH = 24;
    private static final int LAVA_POOL_RADIUS = 5;
    private static final int LAVA_POOL_MIN_SOURCES = 60;
    private static final int LAVA_POOL_MIN_DEPTH = 3;

    public static void place(WorldGenLevel level, BoundingBox chunkBB, BoundingBox roomBB, BlockState pillar) {
        int centerX = (roomBB.minX() + roomBB.maxX()) / 2;
        int centerZ = (roomBB.minZ() + roomBB.maxZ()) / 2;
        int chunkMinX = SectionPos.sectionToBlockCoord(SectionPos.blockToSectionCoord(centerX));
        int chunkMinZ = SectionPos.sectionToBlockCoord(SectionPos.blockToSectionCoord(centerZ));
        BlockPos ladderBase = new BlockPos(
                Math.clamp(centerX, chunkMinX + 1, chunkMinX + 14),
                roomBB.minY() + 1,
                Math.clamp(centerZ, chunkMinZ + 1, chunkMinZ + 14)
        );
        if (!chunkBB.isInside(ladderBase)) return;
        RandomSource random = RandomSource.create(
                level.getSeed() ^ BlockPos.asLong(roomBB.minX(), roomBB.minY(), roomBB.minZ())
        );
        if (random.nextFloat() >= CHANCE) return;
        Direction facing = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        BlockPos pillarBase = ladderBase.relative(facing.getOpposite());

        BlockPos.MutableBlockPos pos = ladderBase.mutable();
        if (!level.getBlockState(pos).isAir()) return;
        while (level.getBlockState(pos).isAir()) {
            if (pos.getY() > roomBB.maxY()) return;
            pos.move(Direction.UP);
        }
        int roomCeiling = pos.getY();
        int lavaBottom = -1;
        for (int y = roomCeiling; y <= roomCeiling + MAX_LENGTH; y++) {
            pos.setY(y);
            BlockState state = level.getBlockState(pos);
            if (isLavaSource(state.getFluidState())) {
                lavaBottom = y;
                break;
            }
            if (state.isAir() || !state.getFluidState().isEmpty()) return;
        }
        if (lavaBottom < 0 || !isLargeLavaPool(level, pos.setY(lavaBottom))) return;

        for (int y = ladderBase.getY(); y < lavaBottom; y++) {
            BlockPos ladderPos = ladderBase.atY(y);
            BlockPos supportPos = pillarBase.atY(y);
            if (y < roomCeiling) {
                level.setBlock(supportPos, pillar, 2);
            } else {
                for (Direction direction : Direction.Plane.HORIZONTAL) {
                    BlockPos wallPos = ladderPos.relative(direction);
                    if (!level.getBlockState(wallPos).isFaceSturdy(level, wallPos, direction.getOpposite())) {
                        level.setBlock(wallPos, Blocks.NETHERRACK.defaultBlockState(), 2);
                    }
                }
            }
            level.setBlock(
                    ladderPos, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, facing), 2
            );
        }
    }

    private static boolean isLargeLavaPool(WorldGenLevel level, BlockPos bottom) {
        BlockPos.MutableBlockPos surface = bottom.mutable();
        while (isLavaSource(level.getFluidState(surface.above()))) surface.move(Direction.UP);
        if (surface.getY() - bottom.getY() + 1 < LAVA_POOL_MIN_DEPTH) return false;
        int sources = 0;
        BlockPos layer = surface.immutable();
        for (BlockPos pos : BlockPos.betweenClosed(
                layer.offset(-LAVA_POOL_RADIUS, 0, -LAVA_POOL_RADIUS),
                layer.offset(LAVA_POOL_RADIUS, 0, LAVA_POOL_RADIUS)
        )) {
            if (isLavaSource(level.getFluidState(pos))) sources++;
        }
        return sources >= LAVA_POOL_MIN_SOURCES;
    }

    private static boolean isLavaSource(FluidState fluidState) {
        return fluidState.is(Fluids.LAVA) && fluidState.isSource();
    }
}
