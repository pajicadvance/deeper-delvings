package me.pajic.deeper_delvings.block;

import net.minecraft.client.renderer.MultiblockChestResources;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.renderer.blockentity.state.ChestRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ModChestRenderer extends ChestRenderer<ModChestBlockEntity> {

    public ModChestRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    public static MultiblockChestResources<Identifier> textures(ModChestBlock block) {
        Identifier texture = block.texture();
        return new MultiblockChestResources<>(texture, texture.withSuffix("_left"), texture.withSuffix("_right"));
    }

    @Override @NotNull
    public ChestRenderState createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(
            @NotNull ModChestBlockEntity blockEntity,
            @NotNull ChestRenderState state,
            float partialTicks,
            @NotNull Vec3 cameraPosition,
            @Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress
    ) {
        super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        if (state instanceof State chestState && blockEntity.getBlockState().getBlock() instanceof ModChestBlock block) {
            chestState.sprites = textures(block).map(Sheets.CHEST_MAPPER::apply);
        }
    }

    public static class State extends ChestRenderState {

        public @Nullable MultiblockChestResources<SpriteId> sprites;
    }
}
