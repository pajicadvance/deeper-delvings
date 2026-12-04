package me.pajic.deeper_delvings.mixin.worldgen.chest;

import me.pajic.deeper_delvings.worldgen.chest.ChestRuleContext;
import me.pajic.deeper_delvings.worldgen.chest.ChestVariantRules;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(WorldGenRegion.class)
public class WorldGenRegionMixin {

    @ModifyVariable(
            method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z",
            at = @At("HEAD"),
            argsOnly = true,
            name = "blockState"
    )
    private BlockState replaceChestVariant(BlockState blockState) {
        if (!ChestRuleContext.active()) return blockState;
        return ChestVariantRules.replaceBlock(((WorldGenRegion) (Object) this).registryAccess(), blockState, null);
    }

    @ModifyVariable(
            method = "addFreshEntity",
            at = @At("HEAD"),
            argsOnly = true,
            name = "entity"
    )
    private Entity replaceChestMinecartVariant(Entity entity) {
        if (!ChestRuleContext.active()) return entity;
        WorldGenRegion region = (WorldGenRegion) (Object) this;
        return ChestVariantRules.replaceMinecart(region.registryAccess(), entity, region.getLevel());
    }
}
