package uk.blazestone.liquefied.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import uk.blazestone.liquefied.Liquefied;

import java.util.concurrent.CompletableFuture;

@EventBusSubscriber(modid = Liquefied.MODID)
public class LiquefiedDatagen {
	@SubscribeEvent
	public static void gatherData(GatherDataEvent event) {
		DataGenerator generator = event.getGenerator();
		PackOutput output = generator.getPackOutput();
		CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();
		ExistingFileHelper existingFileHelper = event.getExistingFileHelper();

		generator.addProvider(true, new LiquefiedBondTypeProvider(output, lookupProvider, existingFileHelper));
		generator.addProvider(true, new LiquefiedElementProvider(output, lookupProvider, existingFileHelper));

		generator.addProvider(event.includeClient(), new LiquefiedItemModelProvider(output, existingFileHelper));
	}
}
