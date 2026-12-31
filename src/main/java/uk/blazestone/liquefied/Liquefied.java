package uk.blazestone.liquefied;

import com.mojang.logging.LogUtils;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.level.ChunkWatchEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.MainThreadPayloadHandler;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.slf4j.Logger;
import uk.blazestone.liquefied.client.config.LiquefiedClientConfig;
import uk.blazestone.liquefied.command.LiquefiedCommand;
import uk.blazestone.liquefied.config.LiquefiedServerConfig;
import uk.blazestone.liquefied.network.SubvoxelChunkPayload;
import uk.blazestone.liquefied.registry.*;
import uk.blazestone.liquefied.subvoxel.SubvoxelChunk;
import uk.blazestone.liquefied.subvoxel.VerticalSubvoxelChunk;

@EventBusSubscriber(modid = Liquefied.MODID)
@Mod(Liquefied.MODID)
public class Liquefied {
	public static final String MODID = "liquefied";

	public static final Logger LOGGER = LogUtils.getLogger();

	public Liquefied(IEventBus modEventBus, ModContainer modContainer) {
		modContainer.registerConfig(ModConfig.Type.SERVER, LiquefiedServerConfig.CONFIG_SPEC);
		modContainer.registerConfig(ModConfig.Type.CLIENT, LiquefiedClientConfig.CONFIG_SPEC);
		modContainer.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);

		LiquefiedAttachmentTypes.ATTACHMENT_TYPES.register(modEventBus);
		LiquefiedBlocks.BLOCKS.register(modEventBus);
		LiquefiedBlockEntityTypes.BLOCK_ENTITY_TYPES.register(modEventBus);
		LiquefiedDataComponents.DATA_COMPONENTS.register(modEventBus);
		LiquefiedItems.ITEMS.register(modEventBus);
		LiquefiedCreativeModeTabs.CREATIVE_MODE_TABS.register(modEventBus);
	}

	@SubscribeEvent
	public static void registerCommands(RegisterCommandsEvent event) {
		LiquefiedCommand.register(event);
	}

	@SubscribeEvent
	public static void registerPayloadHandlers(RegisterPayloadHandlersEvent event) {
		PayloadRegistrar payloadRegistrar = event.registrar("1");
		payloadRegistrar.playToClient(SubvoxelChunkPayload.TYPE, SubvoxelChunkPayload.STREAM_CODEC, new MainThreadPayloadHandler<>(SubvoxelChunkPayload::handlePayload));
	}

	@SubscribeEvent
	public static void onChunkWatch(ChunkWatchEvent.Sent event) {
		LevelChunk chunk = event.getChunk();
		if (chunk.hasData(LiquefiedAttachmentTypes.SUBVOXEL_CHUNK_ATTACHMENT_TYPE)) {
			SubvoxelChunk subvoxelChunk = chunk.getData(LiquefiedAttachmentTypes.SUBVOXEL_CHUNK_ATTACHMENT_TYPE);
			VerticalSubvoxelChunk[] verticalChunks = subvoxelChunk.getVerticalChunks();
			for (int i = 0; i < verticalChunks.length; i++) {
				PacketDistributor.sendToPlayer(event.getPlayer(), new SubvoxelChunkPayload(verticalChunks[i], i, chunk.getPos()));
			}
		}
	}
}
