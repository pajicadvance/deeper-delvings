package me.pajic.deeper_delvings.worldgen.dungeon;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.feature.Feature;
import org.jetbrains.annotations.NotNull;

import java.util.function.BiConsumer;
//? if >=26.3 {
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;

import java.util.EnumMap;
import java.util.Map;
//?} else {
/*import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
*///?}

//? if >=26.3 {
public record NetherDungeonFeature(NetherDungeonType type) implements Feature {

    private static final Map<NetherDungeonType, MapCodec<NetherDungeonFeature>> CODECS = new EnumMap<>(NetherDungeonType.class);

    static {
        for (NetherDungeonType type : NetherDungeonType.values()) {
            CODECS.put(type, MapCodec.unit(new NetherDungeonFeature(type)));
        }
    }

    public static void register(BiConsumer<ResourceKey<MapCodec<? extends Feature>>, MapCodec<? extends Feature>> registrar) {
        CODECS.forEach((type, codec) -> registrar.accept(
                ResourceKey.create(Registries.FEATURE_TYPE, type.id()), codec
        ));
    }

    @Override @NotNull
    public MapCodec<NetherDungeonFeature> codec() {
        return CODECS.get(type);
    }

    @Override
    public boolean place(
            @NotNull WorldGenLevel level,
            @NotNull ChunkGenerator chunkGenerator,
            @NotNull RandomSource random,
            @NotNull BlockPos origin
    ) {
        return type.place(level, random, origin);
    }
}
//?} else {
/*public class NetherDungeonFeature extends Feature<NoneFeatureConfiguration> {

    private final NetherDungeonType type;

    public NetherDungeonFeature(NetherDungeonType type) {
        super(NoneFeatureConfiguration.CODEC);
        this.type = type;
    }

    public static void register(BiConsumer<ResourceKey<Feature<?>>, Feature<?>> registrar) {
        for (NetherDungeonType type : NetherDungeonType.values()) {
            registrar.accept(ResourceKey.create(Registries.FEATURE, type.id()), new NetherDungeonFeature(type));
        }
    }

    @Override
    public boolean place(@NotNull FeaturePlaceContext<NoneFeatureConfiguration> context) {
        return type.place(context.level(), context.random(), context.origin());
    }
}
*///?}
