package me.pajic.deeper_delvings.worldgen.ore;

import me.pajic.deeper_delvings.DeeperDelvings;
import me.pajic.deeper_delvings.config.ModConfig;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public class OreSizeScaling {

    private static final TagKey<Block> ORES = TagKey.create(
            Registries.BLOCK, Identifier.fromNamespaceAndPath("c", "ores")
    );

    public static @Nullable Float getMultiplier(WorldGenLevel level, List<BlockState> targets, int y) {
        ResourceKey<Level> dimension = level.getLevel().dimension();
        Optional<Registry<OreSizeOverride>> overrides = level.registryAccess().lookup(OreSizeOverride.REGISTRY);
        if (overrides.isPresent()) {
            for (OreSizeOverride override : overrides.get()) {
                if (!override.dimensions().contains(dimension)) continue;
                if (targets.stream().noneMatch(target -> target.is(override.blocks()))) continue;
                return getMultiplier(
                        y, override.topMult(), override.bottomMult(), override.maxY(), override.midY(), override.minY()
                );
            }
        }
        if (dimension != Level.OVERWORLD || targets.stream().noneMatch(target -> target.is(ORES))) return null;
        ModConfig.OreSizeMultipliers config = DeeperDelvings.CONFIG.oreSizeMultipliers;
        return getMultiplier(
                y,
                config.minMult.get(),
                config.maxMult.get(),
                config.multMaxY.get(),
                config.multMidY.get(),
                config.multMinY.get()
        );
    }

    private static float getMultiplier(int y, float topMult, float bottomMult, int maxY, int midY, int minY) {
        if (y >= maxY) return topMult;
        if (y <= minY) return bottomMult;
        if (y >= midY) return Mth.lerp((float) (y - midY) / (maxY - midY), 1.0F, topMult);
        return Mth.lerp((float) (midY - y) / (midY - minY), 1.0F, bottomMult);
    }
}
