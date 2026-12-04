package me.pajic.deeper_delvings.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class ModChestBlockEntity extends ChestBlockEntity {

    public ModChestBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CHEST, pos, state);
    }
}
