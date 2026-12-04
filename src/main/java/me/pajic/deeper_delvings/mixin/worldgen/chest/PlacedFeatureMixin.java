package me.pajic.deeper_delvings.mixin.worldgen.chest;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import me.pajic.deeper_delvings.worldgen.chest.ChestRuleContext;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import org.spongepowered.asm.mixin.Mixin;
//? if >=26.3 {
import net.minecraft.world.level.levelgen.placement.FeaturePlacer;
//?} else {
/*import net.minecraft.world.level.levelgen.placement.PlacementContext;
*///?}

//? if >=26.3 {
@Mixin(FeaturePlacer.class)
//?} else {
/*@Mixin(PlacedFeature.class)
*///?}
public class PlacedFeatureMixin {

    //? if >=26.3 {
    @WrapMethod(
            method = "place(Lnet/minecraft/world/level/levelgen/placement/PlacedFeature;Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/BlockPos;Z)Z"
    )
    private boolean trackFeature(
            PlacedFeature placedFeature, RandomSource random, BlockPos origin, boolean biomeCheck, Operation<Boolean> original
    ) {
        return ChestRuleContext.withFeature(placedFeature, () -> original.call(placedFeature, random, origin, biomeCheck));
    }
    //?} else {
    /*@WrapMethod(method = "placeWithContext")
    private boolean trackFeature(
            PlacementContext context, RandomSource random, BlockPos origin, Operation<Boolean> original
    ) {
        return ChestRuleContext.withFeature((PlacedFeature) (Object) this, () -> original.call(context, random, origin));
    }
    *///?}
}
