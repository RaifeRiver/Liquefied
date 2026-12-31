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
import uk.blazestone.liquefied.subvoxel.SVONode;
import uk.blazestone.liquefied.subvoxel.SubvoxelChunk;
import uk.blazestone.liquefied.subvoxel.VerticalSubvoxelChunk;

import java.util.List;

public record SubvoxelChangePayload(List<SubvoxelChange> changes) implements CustomPacketPayload {
	public static final Type<SubvoxelChangePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Liquefied.MODID, "subvoxel_change"));

	public static final StreamCodec<ByteBuf, SubvoxelChangePayload> STREAM_CODEC = StreamCodec.composite(
			SubvoxelChange.STREAM_CODEC.apply(ByteBufCodecs.list()), SubvoxelChangePayload::changes,
			SubvoxelChangePayload::new
	);

	@Override
	public @NotNull Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public void handlePayload(IPayloadContext payloadContext) {
		Level level = payloadContext.player().level();
		for (SubvoxelChange change : changes) {
			if (change.type() == SubvoxelChange.TYPE_MOVE) {
				SubvoxelChange.SubvoxelMove move = change.asMove();
				ChunkPos chunkPos = move.chunkPos();
				LevelChunk chunk = level.getChunk(chunkPos.x, chunkPos.z);
				if (!chunk.hasData(LiquefiedAttachmentTypes.SUBVOXEL_CHUNK_ATTACHMENT_TYPE)) {
					chunk.setData(LiquefiedAttachmentTypes.SUBVOXEL_CHUNK_ATTACHMENT_TYPE, new SubvoxelChunk((chunk.getHeight() + 15) / 16));
				}
				SubvoxelChunk subvoxelChunk = chunk.getData(LiquefiedAttachmentTypes.SUBVOXEL_CHUNK_ATTACHMENT_TYPE);
				VerticalSubvoxelChunk[] subvoxelChunks = subvoxelChunk.getVerticalChunks();
				VerticalSubvoxelChunk verticalChunk = subvoxelChunks[move.verticalChunk()];
				SVONode node = verticalChunk.getNode(move.nodePos().getX(), move.nodePos().getY(), move.nodePos().getZ());
				SVONode emptyNode = new SVONode();
				emptyNode.setLeafNode(true);
				emptyNode.setFirstChildIndex(0);
				verticalChunk.setNode(move.nodePos(), emptyNode);
				if (node == null) {
					continue;
				}
				int y = move.newNodePos().getY() + move.verticalChunk() * VerticalSubvoxelChunk.SUBVOXELS_PER_CHUNK;
				if (move.newNodePos().getX() >= 0 && move.newNodePos().getZ() >= 0 && move.newNodePos().getX() < VerticalSubvoxelChunk.SUBVOXELS_PER_CHUNK && move.newNodePos().getZ() < VerticalSubvoxelChunk.SUBVOXELS_PER_CHUNK) {
					int verticalChunkIndex2 = y / VerticalSubvoxelChunk.SUBVOXELS_PER_CHUNK;
					VerticalSubvoxelChunk verticalChunk2 = subvoxelChunks[verticalChunkIndex2];
					verticalChunk2.setNode(move.newNodePos().getX(), y % VerticalSubvoxelChunk.SUBVOXELS_PER_CHUNK, move.newNodePos().getZ(), node);
					SubvoxelRenderer.SUBVOXEL_MESHES.computeIfPresent(chunkPos, (key, value) -> {
						if (value[verticalChunkIndex2] != null) {
							value[verticalChunkIndex2].generateMesh(verticalChunk2);
						}
						return value;
					});
				}
				else {
					int chunkX = chunk.getPos().x + Math.floorDiv(move.newNodePos().getX(), VerticalSubvoxelChunk.SUBVOXELS_PER_CHUNK);
					int chunkZ = chunk.getPos().z + Math.floorDiv(move.newNodePos().getZ(), VerticalSubvoxelChunk.SUBVOXELS_PER_CHUNK);
					LevelChunk offsetChunk = chunk.getLevel().getChunkSource().getChunkNow(chunkX, chunkZ);
					if (offsetChunk == null) {
						continue;
					}
					if (!offsetChunk.hasData(LiquefiedAttachmentTypes.SUBVOXEL_CHUNK_ATTACHMENT_TYPE)) {
						offsetChunk.setData(LiquefiedAttachmentTypes.SUBVOXEL_CHUNK_ATTACHMENT_TYPE, new SubvoxelChunk((chunk.getHeight() + 15) / 16));
					}
					SubvoxelChunk subvoxelChunk2 = offsetChunk.getData(LiquefiedAttachmentTypes.SUBVOXEL_CHUNK_ATTACHMENT_TYPE);
					int verticalChunkIndex2 = y / VerticalSubvoxelChunk.SUBVOXELS_PER_CHUNK;
					VerticalSubvoxelChunk verticalChunk2 = subvoxelChunk2.getVerticalChunks()[verticalChunkIndex2];
					verticalChunk2.setNode(Math.floorMod(move.newNodePos().getX(), VerticalSubvoxelChunk.SUBVOXELS_PER_CHUNK), y % VerticalSubvoxelChunk.SUBVOXELS_PER_CHUNK, Math.floorMod(move.newNodePos().getZ(), VerticalSubvoxelChunk.SUBVOXELS_PER_CHUNK), node);
					offsetChunk.setUnsaved(true);
					SubvoxelRenderer.SUBVOXEL_MESHES.computeIfPresent(new ChunkPos(chunkX, chunkZ), (key, value) -> {
						if (value[verticalChunkIndex2] != null) {
							value[verticalChunkIndex2].generateMesh(verticalChunk2);
						}
						return value;
					});
				}
				chunk.setUnsaved(true);
				SubvoxelRenderer.SUBVOXEL_MESHES.computeIfPresent(chunkPos, (key, value) -> {
					if (value[move.verticalChunk()] != null) {
						value[move.verticalChunk()].generateMesh(verticalChunk);
					}
					return value;
				});
			}
			else if (change.type() == SubvoxelChange.TYPE_CREATE) {
				SubvoxelChange.SubvoxelCreate create = change.asCreate();
				ChunkPos chunkPos = create.chunkPos();
				LevelChunk chunk = level.getChunk(chunkPos.x, chunkPos.z);
				if (!chunk.hasData(LiquefiedAttachmentTypes.SUBVOXEL_CHUNK_ATTACHMENT_TYPE)) {
					chunk.setData(LiquefiedAttachmentTypes.SUBVOXEL_CHUNK_ATTACHMENT_TYPE, new SubvoxelChunk((chunk.getHeight() + 15) / 16));
				}
				SubvoxelChunk subvoxelChunk = chunk.getData(LiquefiedAttachmentTypes.SUBVOXEL_CHUNK_ATTACHMENT_TYPE);
				VerticalSubvoxelChunk[] subvoxelChunks = subvoxelChunk.getVerticalChunks();
				VerticalSubvoxelChunk verticalChunk = subvoxelChunks[create.verticalChunk()];
				verticalChunk.setNode(create.nodePos(), create.node());
				chunk.setUnsaved(true);
				SubvoxelRenderer.SUBVOXEL_MESHES.computeIfPresent(chunkPos, (key, value) -> {
					if (value[create.verticalChunk()] != null) {
						value[create.verticalChunk()].generateMesh(verticalChunk);
					}
					return value;
				});
			}
			else if (change.type() == SubvoxelChange.TYPE_DELETE) {
				SubvoxelChange.SubvoxelDelete delete = change.asDelete();
				ChunkPos chunkPos = delete.chunkPos();
				LevelChunk chunk = level.getChunk(chunkPos.x, chunkPos.z);
				if (!chunk.hasData(LiquefiedAttachmentTypes.SUBVOXEL_CHUNK_ATTACHMENT_TYPE)) {
					continue;
				}
				SubvoxelChunk subvoxelChunk = chunk.getData(LiquefiedAttachmentTypes.SUBVOXEL_CHUNK_ATTACHMENT_TYPE);
				VerticalSubvoxelChunk[] subvoxelChunks = subvoxelChunk.getVerticalChunks();
				VerticalSubvoxelChunk verticalChunk = subvoxelChunks[delete.verticalChunk()];
				SVONode emptyNode = new SVONode();
				emptyNode.setLeafNode(true);
				emptyNode.setFirstChildIndex(0);
				verticalChunk.setNode(delete.nodePos(), emptyNode);
				chunk.setUnsaved(true);
				SubvoxelRenderer.SUBVOXEL_MESHES.computeIfPresent(chunkPos, (key, value) -> {
					if (value[delete.verticalChunk()] != null) {
						value[delete.verticalChunk()].generateMesh(verticalChunk);
					}
					return value;
				});
			}
		}
	}
}
