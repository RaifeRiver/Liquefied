package uk.blazestone.liquefied.registry;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.DataPackRegistryEvent;
import uk.blazestone.liquefied.Liquefied;
import uk.blazestone.liquefied.chemical.BondType;
import uk.blazestone.liquefied.chemical.Element;

@EventBusSubscriber(modid = Liquefied.MODID)
@SuppressWarnings("unused")
public class LiquefiedRegistries {
	public static final ResourceKey<Registry<Element>> ELEMENT_REGISTRY_KEY = ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(Liquefied.MODID, "element"));
	public static final TagKey<Element> ELEMENT_TAG = TagKey.create(ELEMENT_REGISTRY_KEY, ResourceLocation.fromNamespaceAndPath(Liquefied.MODID, "element"));

	public static final ResourceKey<Registry<BondType>> BOND_TYPE_REGISTRY_KEY = ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(Liquefied.MODID, "bond_type"));
	public static final TagKey<BondType> BOND_TYPE_TAG = TagKey.create(BOND_TYPE_REGISTRY_KEY, ResourceLocation.fromNamespaceAndPath(Liquefied.MODID, "bond_type"));

	@SubscribeEvent
	public static void registerDatapackRegistries(DataPackRegistryEvent.NewRegistry event) {
		event.dataPackRegistry(ELEMENT_REGISTRY_KEY, Element.CODEC, Element.CODEC);
		event.dataPackRegistry(BOND_TYPE_REGISTRY_KEY, BondType.CODEC, BondType.CODEC);
	}
}
