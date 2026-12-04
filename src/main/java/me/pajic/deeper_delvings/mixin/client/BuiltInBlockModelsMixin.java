package me.pajic.deeper_delvings.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import me.pajic.deeper_delvings.block.ModBlocks;
import me.pajic.deeper_delvings.block.ModChestBlock;
import me.pajic.deeper_delvings.block.ModChestRenderer;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.renderer.MultiblockChestResources;
import net.minecraft.client.renderer.block.BuiltInBlockModels;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.HashMap;
import java.util.Map;

@Mixin(BuiltInBlockModels.class)
public class BuiltInBlockModelsMixin {

    @ModifyReturnValue(
            method = "createBlockModels",
            at = @At("RETURN")
    )
    private static Map<BlockState, BlockModel.Unbaked> addChestModels(
            Map<BlockState, BlockModel.Unbaked> original, BlockColors blockColors
    ) {
        Map<BlockState, BlockModel.Unbaked> models = new HashMap<>(original);
        ModBlocks.getBlocks().values().forEach(block -> {
            if (!(block instanceof ModChestBlock chest)) return;
            MultiblockChestResources<Identifier> textures = ModChestRenderer.textures(chest);
            for (BlockState state : chest.getStateDefinition().getPossibleStates()) {
                ChestType type = state.getValue(ChestBlock.TYPE);
                BlockModel.Unbaked special = BuiltInBlockModelsInvoker.dd$callCreateChest(
                        textures.select(type), type, state.getValue(ChestBlock.FACING)
                );
                models.put(state, BuiltInBlockModelsInvoker.dd$callCombineSpecialAndBlockModels(special, blockColors, state));
            }
        });
        return Map.copyOf(models);
    }
}
