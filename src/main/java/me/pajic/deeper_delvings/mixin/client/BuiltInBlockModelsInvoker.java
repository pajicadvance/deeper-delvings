package me.pajic.deeper_delvings.mixin.client;

import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.renderer.block.BuiltInBlockModels;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.CompositeBlockModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(BuiltInBlockModels.class)
public interface BuiltInBlockModelsInvoker {

    @Invoker("createChest")
    static BlockModel.Unbaked dd$callCreateChest(Identifier texture, ChestType chestType, Direction facing) {
        throw new AssertionError();
    }

    @Invoker("combineSpecialAndBlockModels")
    static CompositeBlockModel.Unbaked dd$callCombineSpecialAndBlockModels(
            BlockModel.Unbaked specialModel, BlockColors blockColors, BlockState blockState
    ) {
        throw new AssertionError();
    }
}
