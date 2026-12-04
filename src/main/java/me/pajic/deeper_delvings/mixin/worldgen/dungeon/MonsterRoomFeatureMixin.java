package me.pajic.deeper_delvings.mixin.worldgen.dungeon;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import me.pajic.deeper_delvings.block.ModBlocks;
import me.pajic.deeper_delvings.worldgen.ChestVariants;
import me.pajic.deeper_delvings.worldgen.dungeon.DeepslateDungeon;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.MonsterRoomFeature;
import net.minecraft.world.level.storage.loot.LootTable;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(MonsterRoomFeature.class)
public class MonsterRoomFeatureMixin {

    @ModifyExpressionValue(
            method = "place",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/world/level/block/Blocks;MOSSY_COBBLESTONE:Lnet/minecraft/world/level/block/Block;",
                    opcode = Opcodes.GETSTATIC
            )
    )
    //~ if <26.3 '@Local(argsOnly = true, name = "origin")' -> '@Local(name = "origin")'
    private Block useMossyCobbledDeepslate(Block original, @Local(argsOnly = true, name = "origin") BlockPos origin) {
        return DeepslateDungeon.useDeepslateVariant(origin) ? ModBlocks.MOSSY_COBBLED_DEEPSLATE : original;
    }

    @ModifyExpressionValue(
            method = "place",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/world/level/block/Blocks;COBBLESTONE:Lnet/minecraft/world/level/block/Block;",
                    opcode = Opcodes.GETSTATIC
            )
    )
    //~ if <26.3 '@Local(argsOnly = true, name = "origin")' -> '@Local(name = "origin")'
    private Block useCobbledDeepslate(Block original, @Local(argsOnly = true, name = "origin") BlockPos origin) {
        return DeepslateDungeon.useDeepslateVariant(origin) ? Blocks.COBBLED_DEEPSLATE : original;
    }

    @ModifyArg(
            method = "place",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/levelgen/structure/StructurePiece;reorient(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/world/level/block/state/BlockState;"
            ),
            index = 2
    )
    private BlockState useDeepslateChest(
            //~ if <26.3 '@Local(argsOnly = true, name = "origin")' -> '@Local(name = "origin")'
            BlockState original, @Local(argsOnly = true, name = "origin") BlockPos origin
    ) {
        if (DeepslateDungeon.useDeepslateVariant(origin)) {
            return ChestVariants.copyChestProperties(ChestVariants.configuredChest(ModBlocks.MOSSY_DEEPSLATE_CHEST), original);
        }
        return original;
    }

    @ModifyExpressionValue(
            method = "place",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/world/level/storage/loot/BuiltInLootTables;SIMPLE_DUNGEON:Lnet/minecraft/resources/ResourceKey;",
                    opcode = Opcodes.GETSTATIC
            )
    )
    private ResourceKey<LootTable> useDeepslateDungeonLoot(
            //~ if <26.3 '@Local(argsOnly = true, name = "origin")' -> '@Local(name = "origin")'
            ResourceKey<LootTable> original, @Local(argsOnly = true, name = "origin") BlockPos origin
    ) {
        return DeepslateDungeon.useDeepslateVariant(origin) ? DeepslateDungeon.LOOT_TABLE : original;
    }
}
