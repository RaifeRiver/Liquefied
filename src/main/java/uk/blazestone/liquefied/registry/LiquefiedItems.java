package uk.blazestone.liquefied.registry;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import uk.blazestone.liquefied.Liquefied;
import uk.blazestone.liquefied.chemical.Mixture;
import uk.blazestone.liquefied.item.TestTubeItem;
import uk.blazestone.liquefied.item.ThermometerItem;
import uk.blazestone.liquefied.item.component.MixtureComponent;
import uk.blazestone.liquefied.util.Temperature;

import java.util.ArrayList;

@SuppressWarnings("unused")
public class LiquefiedItems {
	public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Liquefied.MODID);

	public static final DeferredItem<BlockItem> BEAKER_BLOCK_ITEM = ITEMS.registerSimpleBlockItem("beaker", LiquefiedBlocks.BEAKER_BLOCK);

	public static final DeferredItem<ThermometerItem> THERMOMETER_ITEM = ITEMS.registerItem("thermometer", ThermometerItem::new);

	public static final DeferredItem<TestTubeItem> TEST_TUBE_ITEM = ITEMS.register("test_tube", () -> new TestTubeItem(new Item.Properties().component(LiquefiedDataComponents.MIXTURE_DATA_COMPONENT.get(), new MixtureComponent(new Mixture(new ArrayList<>(), Temperature.celsiusToKelvin(20.0f)))).stacksTo(1)));
}
