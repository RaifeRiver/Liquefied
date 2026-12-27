package uk.blazestone.liquified;

import com.mojang.logging.LogUtils;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.level.ChunkWatchEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.MainThreadPayloadHandler;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.slf4j.Logger;
import uk.blazestone.liquified.command.LiquifiedCommand;
import uk.blazestone.liquified.network.SubvoxelChunkPayload;
import uk.blazestone.liquified.registry.*;
import uk.blazestone.liquified.subvoxel.SubvoxelChunk;
import uk.blazestone.liquified.subvoxel.VerticalSubvoxelChunk;

@EventBusSubscriber(modid = Liquified.MODID)
@Mod(Liquified.MODID)
public class Liquified {
	public static final String MODID = "liquified";

	public static final Logger LOGGER = LogUtils.getLogger();

	public Liquified(IEventBus modEventBus) {
		LiquifiedAttachmentTypes.ATTACHMENT_TYPES.register(modEventBus);
		LiquifiedBlocks.BLOCKS.register(modEventBus);
		LiquifiedBlockEntityTypes.BLOCK_ENTITY_TYPES.register(modEventBus);
		LiquifiedDataComponents.DATA_COMPONENTS.register(modEventBus);
		LiquifiedItems.ITEMS.register(modEventBus);
		LiquifiedCreativeModeTabs.CREATIVE_MODE_TABS.register(modEventBus);
	}

	@SubscribeEvent
	public static void registerCommands(RegisterCommandsEvent event) {
		LiquifiedCommand.register(event);
	}

	@SubscribeEvent
	public static void registerPayloadHandlers(RegisterPayloadHandlersEvent event) {
		PayloadRegistrar payloadRegistrar = event.registrar("1");
		payloadRegistrar.playToClient(SubvoxelChunkPayload.TYPE, SubvoxelChunkPayload.STREAM_CODEC, new MainThreadPayloadHandler<>(SubvoxelChunkPayload::handlePayload));
	}

	@SubscribeEvent
	public static void onChunkWatch(ChunkWatchEvent.Sent event) {
		LevelChunk chunk = event.getChunk();
		if (chunk.hasData(LiquifiedAttachmentTypes.SUBVOXEL_CHUNK_ATTACHMENT_TYPE)) {
			SubvoxelChunk subvoxelChunk = chunk.getData(LiquifiedAttachmentTypes.SUBVOXEL_CHUNK_ATTACHMENT_TYPE);
			VerticalSubvoxelChunk[] verticalChunks = subvoxelChunk.getVerticalChunks();
			for (int i = 0; i < verticalChunks.length; i++) {
				PacketDistributor.sendToPlayer(event.getPlayer(), new SubvoxelChunkPayload(verticalChunks[i], i, chunk.getPos()));
			}
		}
	}
}
