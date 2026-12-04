package me.pajic.deeper_delvings.platform.fabric;

//? fabric {

import dev.kikugie.fletching_table.annotation.fabric.Entrypoint;
import me.pajic.deeper_delvings.block.ModBlockEntities;
import me.pajic.deeper_delvings.block.ModChestRenderer;
import me.pajic.deeper_delvings.block.VesselRenderer;
import me.pajic.deeper_delvings.entity.FierySpiderRenderer;
import me.pajic.deeper_delvings.entity.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.MinecartRenderer;

@Entrypoint("client")
public class FabricClientEntrypoint implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		EntityRenderers.register(ModEntities.FIERY_SPIDER, FierySpiderRenderer::new);
		ModEntities.CHEST_MINECARTS.forEach(type -> EntityRenderers.register(
                type, context -> new MinecartRenderer(context, ModelLayers.CHEST_MINECART)
        ));
		BlockEntityRenderers.register(ModBlockEntities.CHEST, ModChestRenderer::new);
		BlockEntityRenderers.register(ModBlockEntities.VESSEL, VesselRenderer::new);
	}
}
//?}
