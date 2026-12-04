package me.pajic.deeper_delvings.platform.neoforge;

//? neoforge {

/*import me.pajic.deeper_delvings.platform.MultiLoaderUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.ModList;

import java.util.Set;
import java.util.function.BiFunction;

public class NeoforgeLoaderUtil implements MultiLoaderUtil {

    @Override
    public boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    @Override
    public <T extends BlockEntity> BlockEntityType<T> createBlockEntityType(
            BiFunction<BlockPos, BlockState, T> factory, Block... blocks
    ) {
        return new BlockEntityType<>(factory::apply, Set.of(blocks));
    }
}
*///?}
