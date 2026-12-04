package me.pajic.deeper_delvings.block;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

public enum VesselType implements StringRepresentable {
    SOUL_URN("soul_urn", 0.85, 0, Shapes.or(
            Block.box(3, 0, 3, 13, 10, 13),
            Block.box(4, 10, 4, 12, 13, 12)
    )),
    BASALT_CRUCIBLE("basalt_crucible", 0.6, 0, Shapes.or(
            Block.box(2, 0, 2, 14, 7, 14),
            Block.box(1, 7, 1, 15, 9, 15),
            Block.box(3, 9, 3, 13, 10, 13)
    )),
    NETHER_BRICK_COFFER("nether_brick_coffer", 0.7, 0, Shapes.or(
            Block.box(1, 0, 1, 15, 8, 15),
            Block.box(0, 8, 0, 16, 11, 16)
    )),
    PURPUR_RELIQUARY("purpur_reliquary", 0.75, 10, Shapes.or(
            Block.box(1, 0, 1, 15, 12, 15),
            Block.box(2, 12, 2, 14, 14, 14)
    ));

    public static final Codec<VesselType> CODEC = StringRepresentable.fromEnum(VesselType::values);

    private final String name;
    private final double mouthY;
    private final int closeSoundLead;
    private final VoxelShape shape;
    private final Component containerName;

    VesselType(String name, double mouthY, int closeSoundLead, VoxelShape shape) {
        this.name = name;
        this.mouthY = mouthY;
        this.closeSoundLead = closeSoundLead;
        this.shape = shape;
        this.containerName = Component.translatable("container.deeper_delvings." + name);
    }

    public int closeSoundLead() {
        return closeSoundLead;
    }

    public VoxelShape shape() {
        return shape;
    }

    public Component containerName() {
        return containerName;
    }

    public void onOpen(Level level, BlockPos pos) {
        double x = pos.getX() + 0.5;
        double y = pos.getY() + mouthY;
        double z = pos.getZ() + 0.5;
        float pitch = pitch(level);
        switch (this) {
            case SOUL_URN -> {
                level.playSound(null, x, y, z, SoundEvents.DECORATED_POT_INSERT, SoundSource.BLOCKS, 0.6F, pitch);
                level.playSound(null, x, y, z, SoundEvents.SOUL_ESCAPE, SoundSource.BLOCKS, 0.8F, pitch);
                if (level instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.SOUL, x, y, z, 4, 0.12, 0.05, 0.12, 0.02);
                    serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, x, y, z, 3, 0.1, 0.02, 0.1, 0.01);
                }
            }
            case BASALT_CRUCIBLE -> {
                level.playSound(null, x, y, z, SoundEvents.BASALT_PLACE, SoundSource.BLOCKS, 0.7F, pitch * 0.8F);
                level.playSound(null, x, y, z, SoundEvents.LAVA_POP, SoundSource.BLOCKS, 0.8F, pitch);
                level.playSound(null, x, y, z, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 0.2F, pitch * 1.4F);
                if (level instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.LAVA, x, y, z, 2, 0.2, 0.02, 0.2, 0.0);
                    serverLevel.sendParticles(ParticleTypes.SMOKE, x, y + 0.1, z, 5, 0.2, 0.05, 0.2, 0.01);
                }
            }
            case NETHER_BRICK_COFFER -> {
                level.playSound(null, x, y, z, SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, 0.7F, pitch * 0.8F);
                level.playSound(null, x, y, z, SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 0.8F, pitch);
                if (level instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.SMOKE, x, y, z, 6, 0.3, 0.02, 0.3, 0.01);
                }
            }
            case PURPUR_RELIQUARY -> {
                level.playSound(null, x, y, z, SoundEvents.SHULKER_BOX_OPEN, SoundSource.BLOCKS, 0.6F, pitch * 0.8F);
                level.playSound(null, x, y, z, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.8F, pitch * 0.7F);
                if (level instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.END_ROD, x, y, z, 4, 0.2, 0.05, 0.2, 0.02);
                }
            }
        }
    }

    public void onClose(Level level, BlockPos pos) {
        double x = pos.getX() + 0.5;
        double y = pos.getY() + mouthY;
        double z = pos.getZ() + 0.5;
        float pitch = pitch(level);
        switch (this) {
            case SOUL_URN -> level.playSound(null, x, y, z, SoundEvents.DECORATED_POT_INSERT, SoundSource.BLOCKS, 0.6F, pitch);
            case BASALT_CRUCIBLE -> level.playSound(null, x, y, z, SoundEvents.BASALT_PLACE, SoundSource.BLOCKS, 0.7F, pitch * 0.8F);
            case NETHER_BRICK_COFFER -> {
                level.playSound(null, x, y, z, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.7F, pitch * 0.8F);
                level.playSound(null, x, y, z, SoundEvents.CHAIN_HIT, SoundSource.BLOCKS, 0.6F, pitch);
            }
            case PURPUR_RELIQUARY -> level.playSound(null, x, y, z, SoundEvents.SHULKER_BOX_CLOSE, SoundSource.BLOCKS, 0.6F, pitch * 0.8F);
        }
    }

    @Override @NotNull
    public String getSerializedName() {
        return name;
    }

    private static float pitch(Level level) {
        return level.getRandom().nextFloat() * 0.1F + 0.9F;
    }
}
