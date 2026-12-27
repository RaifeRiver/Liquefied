package uk.blazestone.liquefied;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import uk.blazestone.liquefied.blockentity.renderer.BeakerBlockEntityRenderer;
import uk.blazestone.liquefied.client.item.ClientTestTubeItem;
import uk.blazestone.liquefied.client.item.ClientThermometerItem;
import uk.blazestone.liquefied.registry.LiquefiedBlockEntityTypes;

@EventBusSubscriber(modid = Liquefied.MODID, value = Dist.CLIENT)
public class LiquefiedClient {
	@SubscribeEvent
	public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerBlockEntityRenderer(LiquefiedBlockEntityTypes.BEAKER_BLOCK_ENTITY_TYPE.get(), (context) -> new BeakerBlockEntityRenderer());
	}

	@SubscribeEvent
	public static void onClientSetup(FMLClientSetupEvent event) {
		event.enqueueWork(() -> {
			ClientTestTubeItem.registerItemRenderProperties();
			ClientThermometerItem.registerItemRenderProperties();
		});
	}

	@SubscribeEvent
	public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
		ClientTestTubeItem.registerItemColors(event);
	}
}
