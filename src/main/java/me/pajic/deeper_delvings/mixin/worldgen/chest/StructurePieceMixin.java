package me.pajic.deeper_delvings.mixin.worldgen.chest;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import me.pajic.deeper_delvings.worldgen.chest.ChestVariantRules;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.storage.loot.LootTable;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(StructurePiece.class)
public abstract class StructurePieceMixin {

    @WrapMethod(
            method = "createChest(Lnet/minecraft/world/level/ServerLevelAccessor;Lnet/minecraft/world/level/levelgen/structure/BoundingBox;Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/BlockPos;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/world/level/block/state/BlockState;)Z"
    )
    private boolean placeChestVariant(
            ServerLevelAccessor level, BoundingBox chunkBB, RandomSource random, BlockPos pos,
            ResourceKey<LootTable> lootTable, @Nullable BlockState blockState, Operation<Boolean> original
    ) {
        if (!chunkBB.isInside(pos)) return original.call(level, chunkBB, random, pos, lootTable, blockState);
        BlockState chest = blockState != null ? blockState : StructurePiece.reorient(level, pos, Blocks.CHEST.defaultBlockState());
        BlockState replaced = ChestVariantRules.replaceBlock(level.registryAccess(), chest, lootTable);
        if (replaced == chest) return original.call(level, chunkBB, random, pos, lootTable, blockState);
        if (level.getBlockState(pos).is(replaced.getBlock())) return false;
        level.setBlock(pos, replaced, 2);
        RandomizableContainer.setBlockEntityLootTable(level, random, pos, lootTable);
        return true;
    }
}
