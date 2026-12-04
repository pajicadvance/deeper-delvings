package me.pajic.deeper_delvings.platform.neoforge;

//? neoforge {

/*import me.pajic.deeper_delvings.DeeperDelvings;
import me.pajic.deeper_delvings.block.ModBlockEntities;
import me.pajic.deeper_delvings.block.ModChestRenderer;
import me.pajic.deeper_delvings.block.VesselRenderer;
import me.pajic.deeper_delvings.entity.FierySpiderRenderer;
import me.pajic.deeper_delvings.entity.ModEntities;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.MinecartRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = DeeperDelvings.MOD_ID, value = Dist.CLIENT)
public class NeoforgeClientEventSubscriber {

	@SubscribeEvent
	public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerEntityRenderer(ModEntities.FIERY_SPIDER, FierySpiderRenderer::new);
		ModEntities.CHEST_MINECARTS.forEach(type -> event.registerEntityRenderer(
		        type, context -> new MinecartRenderer(context, ModelLayers.CHEST_MINECART)
        ));
		event.registerBlockEntityRenderer(ModBlockEntities.CHEST, ModChestRenderer::new);
		event.registerBlockEntityRenderer(ModBlockEntities.VESSEL, VesselRenderer::new);
	}
}
*///?}
