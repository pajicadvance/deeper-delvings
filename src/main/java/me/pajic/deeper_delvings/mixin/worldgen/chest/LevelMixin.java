package me.pajic.deeper_delvings.mixin.worldgen.chest;

import me.pajic.deeper_delvings.worldgen.chest.ChestRuleContext;
import me.pajic.deeper_delvings.worldgen.chest.ChestVariantRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Level.class)
public class LevelMixin {

    @ModifyVariable(
            method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z",
            at = @At("HEAD"),
            argsOnly = true,
            name = "blockState"
    )
    private BlockState replaceChestVariant(BlockState blockState) {
        if (!ChestRuleContext.active()) return blockState;
        return ChestVariantRules.replaceBlock(((Level) (Object) this).registryAccess(), blockState, null);
    }
}
