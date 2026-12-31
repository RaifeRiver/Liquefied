package uk.blazestone.liquefied.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import uk.blazestone.liquefied.Liquefied;
import uk.blazestone.liquefied.blockentity.renderer.BeakerBlockEntityRenderer;
import uk.blazestone.liquefied.client.config.LiquefiedClientConfig;
import uk.blazestone.liquefied.client.item.ClientTestTubeItem;
import uk.blazestone.liquefied.client.item.ClientThermometerItem;
import uk.blazestone.liquefied.registry.LiquefiedBlockEntityTypes;

@EventBusSubscriber(modid = Liquefied.MODID, value = Dist.CLIENT)
@Mod(value = Liquefied.MODID, dist = Dist.CLIENT)
public class LiquefiedClient {
	public LiquefiedClient(ModContainer modContainer) {
		modContainer.registerConfig(ModConfig.Type.CLIENT, LiquefiedClientConfig.CONFIG_SPEC);
		modContainer.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
	}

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
