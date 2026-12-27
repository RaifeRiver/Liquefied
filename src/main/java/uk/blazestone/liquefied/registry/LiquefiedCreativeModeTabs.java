package uk.blazestone.liquefied.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredRegister;
import uk.blazestone.liquefied.Liquefied;
import uk.blazestone.liquefied.chemical.*;
import uk.blazestone.liquefied.item.component.MixtureComponent;
import uk.blazestone.liquefied.util.Temperature;

import java.util.List;
import java.util.function.Supplier;

@SuppressWarnings("unused")
public class LiquefiedCreativeModeTabs {
	public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Liquefied.MODID);

	public static final Supplier<CreativeModeTab> CREATIVE_MODE_TAB = CREATIVE_MODE_TABS.register("creative_mode_tab", () -> CreativeModeTab.builder().displayItems((displayParameters, output) -> {
		output.accept(LiquefiedItems.BEAKER_BLOCK_ITEM.toStack());
		output.accept(LiquefiedItems.THERMOMETER_ITEM.toStack());
		output.accept(LiquefiedItems.TEST_TUBE_ITEM.toStack());
		Element.forEachElement((element) -> {
			ItemStack itemStack = LiquefiedItems.TEST_TUBE_ITEM.toStack();
			Mixture mixture = new Mixture(List.of(new MixtureCompound(Compound.fromElement(element), 0.1f)), 0.0f);
			MixtureComponent mixtureComponent = new MixtureComponent(mixture.withThermalEnergy(Temperature.celsiusToKelvin(20.0f) * mixture.getHeatCapacity() * mixture.getMass()));
			itemStack.set(LiquefiedDataComponents.MIXTURE_DATA_COMPONENT.get(), mixtureComponent);
			output.accept(itemStack);
		});
	}).title(Component.translatable("itemGroup." + Liquefied.MODID + ".creative_mode_tab")).icon(LiquefiedItems.TEST_TUBE_ITEM::toStack).build());
}
