package uk.blazestone.liquified.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredRegister;
import uk.blazestone.liquified.Liquified;
import uk.blazestone.liquified.chemical.*;
import uk.blazestone.liquified.item.component.MixtureComponent;
import uk.blazestone.liquified.util.Temperature;

import java.util.List;
import java.util.function.Supplier;

@SuppressWarnings("unused")
public class LiquifiedCreativeModeTabs {
	public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Liquified.MODID);

	public static final Supplier<CreativeModeTab> CREATIVE_MODE_TAB = CREATIVE_MODE_TABS.register("creative_mode_tab", () -> CreativeModeTab.builder().displayItems((displayParameters, output) -> {
		output.accept(LiquifiedItems.BEAKER_BLOCK_ITEM.toStack());
		output.accept(LiquifiedItems.THERMOMETER_ITEM.toStack());
		output.accept(LiquifiedItems.TEST_TUBE_ITEM.toStack());
		Element.forEachElement((element) -> {
			ItemStack itemStack = LiquifiedItems.TEST_TUBE_ITEM.toStack();
			Mixture mixture = new Mixture(List.of(new MixtureCompound(Compound.fromElement(element), 0.1f)), 0.0f);
			MixtureComponent mixtureComponent = new MixtureComponent(mixture.withThermalEnergy(Temperature.celsiusToKelvin(20.0f) * mixture.getHeatCapacity() * mixture.getMass()));
			itemStack.set(LiquifiedDataComponents.MIXTURE_DATA_COMPONENT.get(), mixtureComponent);
			output.accept(itemStack);
		});
	}).title(Component.translatable("itemGroup." + Liquified.MODID + ".creative_mode_tab")).icon(LiquifiedItems.TEST_TUBE_ITEM::toStack).build());
}
