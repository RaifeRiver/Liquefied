package uk.blazestone.liquified.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import uk.blazestone.liquified.Liquified;

import java.util.concurrent.CompletableFuture;

@EventBusSubscriber(modid = Liquified.MODID)
public class LiquifiedDatagen {
	@SubscribeEvent
	public static void gatherData(GatherDataEvent event) {
		DataGenerator generator = event.getGenerator();
		PackOutput output = generator.getPackOutput();
		CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();
		ExistingFileHelper existingFileHelper = event.getExistingFileHelper();

		generator.addProvider(true, new LiquifiedBondTypeProvider(output, lookupProvider, existingFileHelper));
		generator.addProvider(true, new LiquifiedElementProvider(output, lookupProvider, existingFileHelper));

		generator.addProvider(event.includeClient(), new LiquifiedItemModelProvider(output, existingFileHelper));
	}
}
