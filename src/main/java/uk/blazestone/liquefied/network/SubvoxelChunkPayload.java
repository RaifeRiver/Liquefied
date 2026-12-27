package uk.blazestone.liquefied.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;
import uk.blazestone.liquefied.Liquefied;
import uk.blazestone.liquefied.client.render.SubvoxelRenderer;
import uk.blazestone.liquefied.registry.LiquefiedAttachmentTypes;
import uk.blazestone.liquefied.subvoxel.SubvoxelChunk;
import uk.blazestone.liquefied.subvoxel.VerticalSubvoxelChunk;

public record SubvoxelChunkPayload(VerticalSubvoxelChunk verticalChunk, int index, ChunkPos chunkPos) implements CustomPacketPayload {
	public static final Type<SubvoxelChunkPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Liquefied.MODID, "subvoxel_chunk"));

	public static final StreamCodec<ByteBuf, SubvoxelChunkPayload> STREAM_CODEC = StreamCodec.composite(
			VerticalSubvoxelChunk.STREAM_CODEC, SubvoxelChunkPayload::verticalChunk,
			ByteBufCodecs.INT, SubvoxelChunkPayload::index,
			ByteBufCodecs.VAR_LONG.map(ChunkPos::new, ChunkPos::toLong), SubvoxelChunkPayload::chunkPos,
			SubvoxelChunkPayload::new
	);

	@Override
	public @NotNull Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public void handlePayload(IPayloadContext payloadContext) {
		Level level = payloadContext.player().level();
		LevelChunk chunk = level.getChunk(chunkPos.x, chunkPos.z);
		if (!chunk.hasData(LiquefiedAttachmentTypes.SUBVOXEL_CHUNK_ATTACHMENT_TYPE)) {
			chunk.setData(LiquefiedAttachmentTypes.SUBVOXEL_CHUNK_ATTACHMENT_TYPE, new SubvoxelChunk((chunk.getHeight() + 15) / 16));
		}
		SubvoxelChunk subvoxelChunk = chunk.getData(LiquefiedAttachmentTypes.SUBVOXEL_CHUNK_ATTACHMENT_TYPE);
		subvoxelChunk.getVerticalChunks()[index] = verticalChunk;
		chunk.setUnsaved(true);
		SubvoxelRenderer.SUBVOXEL_MESHES.computeIfPresent(chunkPos, (key, value) -> {
			if (value[index] != null) {
				value[index].generateMesh(verticalChunk);
			}
			return value;
		});
	}
}
