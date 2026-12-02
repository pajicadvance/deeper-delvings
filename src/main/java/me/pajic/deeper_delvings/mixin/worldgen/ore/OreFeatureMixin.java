package me.pajic.deeper_delvings.mixin.worldgen.ore;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import me.pajic.deeper_delvings.worldgen.ore.OreSizeScaling;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.OreFeature;
//? if >=26.3 {
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.BlockReplacement;
//?} else {
/*import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
*///?}
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(OreFeature.class)
public class OreFeatureMixin {

    @Unique private static final ThreadLocal<Integer> DD$SCALED_SIZE = new ThreadLocal<>();

    //? if >=26.3 {
    @WrapMethod(method = "place")
    private boolean scaleOreSize(
            WorldGenLevel level,
            ChunkGenerator chunkGenerator,
            RandomSource random,
            BlockPos origin,
            Operation<Boolean> original
    ) {
        OreFeature self = (OreFeature) (Object) this;
        List<BlockState> targets = self.targetStates().stream().map(BlockReplacement::state).toList();
        Float multiplier = OreSizeScaling.getMultiplier(level, targets, origin.getY());
        if (multiplier != null) DD$SCALED_SIZE.set(Math.round(self.size() * multiplier));
        try {
            return original.call(level, chunkGenerator, random, origin);
        } finally {
            DD$SCALED_SIZE.remove();
        }
    }
    //?} else {
    /*@WrapMethod(method = "place")
    private boolean scaleOreSize(FeaturePlaceContext<OreConfiguration> context, Operation<Boolean> original) {
        OreConfiguration cfg = context.config();
        List<BlockState> targets = cfg.targetStates.stream().map(target -> target.state).toList();
        Float multiplier = OreSizeScaling.getMultiplier(context.level(), targets, context.origin().getY());
        if (multiplier != null) DD$SCALED_SIZE.set(Math.round(cfg.size * multiplier));
        try {
            return original.call(context);
        } finally {
            DD$SCALED_SIZE.remove();
        }
    }
    *///?}

    @ModifyExpressionValue(
            method = {"place", "doPlace"},
            at = @At(
                    value = "FIELD",
                    //~ if <26.3 'feature/OreFeature;' -> 'feature/configurations/OreConfiguration;'
                    target = "Lnet/minecraft/world/level/levelgen/feature/OreFeature;size:I",
                    opcode = Opcodes.GETFIELD
            )
    )
    private int useScaledSize(int original) {
        Integer scaledSize = DD$SCALED_SIZE.get();
        return scaledSize != null ? scaledSize : original;
    }
}
