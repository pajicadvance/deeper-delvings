package me.pajic.deeper_delvings.mixin.worldgen.chest;

import me.pajic.deeper_delvings.worldgen.chest.ChestRuleContext;
import me.pajic.deeper_delvings.worldgen.chest.ChestVariantRules;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ServerLevel.class)
public class ServerLevelMixin {

    @ModifyVariable(
            method = "addFreshEntity",
            at = @At("HEAD"),
            argsOnly = true,
            name = "entity"
    )
    private Entity replaceChestMinecartVariant(Entity entity) {
        if (!ChestRuleContext.active()) return entity;
        ServerLevel level = (ServerLevel) (Object) this;
        return ChestVariantRules.replaceMinecart(level.registryAccess(), entity, level);
    }
}
