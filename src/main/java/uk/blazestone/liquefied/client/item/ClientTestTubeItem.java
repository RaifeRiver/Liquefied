package uk.blazestone.liquefied.client.item;

import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import uk.blazestone.liquefied.Liquefied;
import uk.blazestone.liquefied.item.component.MixtureComponent;
import uk.blazestone.liquefied.registry.LiquefiedDataComponents;
import uk.blazestone.liquefied.registry.LiquefiedItems;

public class ClientTestTubeItem {
	public static void registerItemRenderProperties() {
		ItemProperties.register(LiquefiedItems.TEST_TUBE_ITEM.get(), ResourceLocation.fromNamespaceAndPath(Liquefied.MODID, "fill_level"), (itemStack, level, entity, seed) -> {
			MixtureComponent mixtureComponent = itemStack.get(LiquefiedDataComponents.MIXTURE_DATA_COMPONENT);
			if (mixtureComponent == null) {
				return 0.0f;
			}
			return Math.round(mixtureComponent.mixture().getTotalMoles() / 0.1f * 11.0f);
		});
	}

	public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
		event.register((itemStack, index) -> {
			if (index == 0) {
				MixtureComponent mixtureComponent = itemStack.get(LiquefiedDataComponents.MIXTURE_DATA_COMPONENT);
				if (mixtureComponent != null) {
					return mixtureComponent.mixture().getRGBColour();
				}
				return 0x00FFFFFF;
			}
			return 0xFFFFFFFF;
		}, LiquefiedItems.TEST_TUBE_ITEM);
	}
}
