package me.pajic.deeper_delvings.worldgen.placement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import me.pajic.deeper_delvings.DeeperDelvings;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementFilter;
import org.jetbrains.annotations.NotNull;

import java.util.function.BiConsumer;
//? if >=26.3 {
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
//?} else {
/*import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
*///?}

//? if >=26.3 {
public record SpreadFilter(int spacing, int separation, int salt) implements PlacementFilter {
//?} else {
/*public class SpreadFilter extends PlacementFilter {
*///?}

    public static final MapCodec<SpreadFilter> CODEC = RecordCodecBuilder.<SpreadFilter>mapCodec(instance -> instance.group(
            Codec.intRange(1, 4096).fieldOf("spacing").forGetter(SpreadFilter::spacing),
            Codec.intRange(0, 4096).fieldOf("separation").forGetter(SpreadFilter::separation),
            Codec.INT.fieldOf("salt").forGetter(SpreadFilter::salt)
    ).apply(instance, SpreadFilter::new)).validate(filter -> filter.spacing() > filter.separation()
            ? DataResult.success(filter)
            : DataResult.error(() -> "spacing must be greater than separation")
    );

    //? if >=26.3 {
    public static void register(BiConsumer<ResourceKey<MapCodec<? extends PlacementModifier>>, MapCodec<? extends PlacementModifier>> registrar) {
        registrar.accept(ResourceKey.create(Registries.PLACEMENT_MODIFIER_TYPE, DeeperDelvings.id("spread")), CODEC);
    }

    @Override @NotNull
    public MapCodec<SpreadFilter> codec() {
        return CODEC;
    }

    @Override
    public boolean shouldPlace(@NotNull PlacementContext context, @NotNull RandomSource random, @NotNull BlockPos pos) {
        return isSelected(context.getLevel().getSeed(), pos);
    }
    //?} else {
    /*public static final PlacementModifierType<SpreadFilter> TYPE = () -> CODEC;

    private final int spacing;
    private final int separation;
    private final int salt;

    public SpreadFilter(int spacing, int separation, int salt) {
        this.spacing = spacing;
        this.separation = separation;
        this.salt = salt;
    }

    public static void register(BiConsumer<ResourceKey<PlacementModifierType<?>>, PlacementModifierType<?>> registrar) {
        registrar.accept(ResourceKey.create(Registries.PLACEMENT_MODIFIER_TYPE, DeeperDelvings.id("spread")), TYPE);
    }

    public int spacing() {
        return spacing;
    }

    public int separation() {
        return separation;
    }

    public int salt() {
        return salt;
    }

    @Override @NotNull
    public PlacementModifierType<?> type() {
        return TYPE;
    }

    @Override
    protected boolean shouldPlace(@NotNull PlacementContext context, @NotNull RandomSource random, @NotNull BlockPos pos) {
        return isSelected(context.getLevel().getSeed(), pos);
    }
    *///?}

    private boolean isSelected(long seed, BlockPos pos) {
        int chunkX = SectionPos.blockToSectionCoord(pos.getX());
        int chunkZ = SectionPos.blockToSectionCoord(pos.getZ());
        int cellX = Math.floorDiv(chunkX, spacing());
        int cellZ = Math.floorDiv(chunkZ, spacing());
        WorldgenRandom random = new WorldgenRandom(new LegacyRandomSource(0L));
        random.setLargeFeatureWithSalt(seed, cellX, cellZ, salt());
        int range = spacing() - separation();
        return chunkX == cellX * spacing() + random.nextInt(range) && chunkZ == cellZ * spacing() + random.nextInt(range);
    }
}
