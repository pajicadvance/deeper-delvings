package me.pajic.deeper_delvings.platform.fabric;

//? fabric {

import me.pajic.deeper_delvings.platform.MultiLoaderUtil;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.BiFunction;
//? if >=26.3 {
import java.util.Set;
//?} else {
/*import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
*///?}

public class FabricLoaderUtil implements MultiLoaderUtil {

    @Override
    public boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    @Override
    public <T extends BlockEntity> BlockEntityType<T> createBlockEntityType(
            BiFunction<BlockPos, BlockState, T> factory, Block... blocks
    ) {
        //? if >=26.3 {
        return new BlockEntityType<>(factory::apply, Set.of(blocks));
        //?} else {
        /*return FabricBlockEntityTypeBuilder.<T>create(factory::apply, blocks).build();
        *///?}
    }
}
//?}
