package uk.blazestone.liquified.registry;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import uk.blazestone.liquified.Liquified;
import uk.blazestone.liquified.chemical.Mixture;
import uk.blazestone.liquified.item.TestTubeItem;
import uk.blazestone.liquified.item.ThermometerItem;
import uk.blazestone.liquified.item.component.MixtureComponent;
import uk.blazestone.liquified.util.Temperature;

import java.util.ArrayList;

@SuppressWarnings("unused")
public class LiquifiedItems {
	public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Liquified.MODID);

	public static final DeferredItem<BlockItem> BEAKER_BLOCK_ITEM = ITEMS.registerSimpleBlockItem("beaker", LiquifiedBlocks.BEAKER_BLOCK);

	public static final DeferredItem<ThermometerItem> THERMOMETER_ITEM = ITEMS.registerItem("thermometer", ThermometerItem::new);

	public static final DeferredItem<TestTubeItem> TEST_TUBE_ITEM = ITEMS.register("test_tube", () -> new TestTubeItem(new Item.Properties().component(LiquifiedDataComponents.MIXTURE_DATA_COMPONENT.get(), new MixtureComponent(new Mixture(new ArrayList<>(), Temperature.celsiusToKelvin(20.0f)))).stacksTo(1)));
}
