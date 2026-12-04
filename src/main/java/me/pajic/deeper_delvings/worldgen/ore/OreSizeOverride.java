package me.pajic.deeper_delvings.worldgen.ore;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import me.pajic.deeper_delvings.DeeperDelvings;
import me.pajic.deeper_delvings.util.ModCodecs;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import java.util.List;

public record OreSizeOverride(
        HolderSet<Block> blocks,
        List<ResourceKey<Level>> dimensions,
        float topMult,
        float bottomMult,
        int maxY,
        int midY,
        int minY,
        int priority
) {

    public static final ResourceKey<Registry<OreSizeOverride>> REGISTRY = ResourceKey.createRegistryKey(
            DeeperDelvings.id("ore_size")
    );

    private static final Codec<HolderSet<Block>> BLOCKS_CODEC = ModCodecs.holderSet(Registries.BLOCK);

    public static final Codec<OreSizeOverride> CODEC = RecordCodecBuilder.<OreSizeOverride>create(instance -> instance.group(
            BLOCKS_CODEC.fieldOf("blocks").forGetter(OreSizeOverride::blocks),
            ResourceKey.codec(Registries.DIMENSION).listOf()
                    .optionalFieldOf("dimensions", List.of(Level.OVERWORLD))
                    .forGetter(OreSizeOverride::dimensions),
            Codec.floatRange(0F, Float.MAX_VALUE).optionalFieldOf("top_mult", 1F).forGetter(OreSizeOverride::topMult),
            Codec.floatRange(0F, Float.MAX_VALUE).optionalFieldOf("bottom_mult", 1F).forGetter(OreSizeOverride::bottomMult),
            Codec.INT.optionalFieldOf("max_y", 192).forGetter(OreSizeOverride::maxY),
            Codec.INT.optionalFieldOf("mid_y", 96).forGetter(OreSizeOverride::midY),
            Codec.INT.optionalFieldOf("min_y", 0).forGetter(OreSizeOverride::minY),
            ModCodecs.PRIORITY.forGetter(OreSizeOverride::priority)
    ).apply(instance, OreSizeOverride::new)).validate(override -> override.maxY > override.midY && override.midY > override.minY
            ? DataResult.success(override)
            : DataResult.error(() -> "max_y must be greater than mid_y, and mid_y greater than min_y")
    );
}
