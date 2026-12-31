package uk.blazestone.liquefied.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.ChunkPos;
import uk.blazestone.liquefied.subvoxel.SVONode;
import uk.blazestone.liquefied.subvoxel.VerticalSubvoxelChunk;

public record SubvoxelChange(byte type, long block, long pos, long change) {
	public static final StreamCodec<ByteBuf, SubvoxelChange> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.BYTE, SubvoxelChange::type,
			ByteBufCodecs.VAR_LONG, SubvoxelChange::block,
			ByteBufCodecs.VAR_LONG, SubvoxelChange::pos,
			ByteBufCodecs.VAR_LONG, SubvoxelChange::change,
			SubvoxelChange::new
	);

	public static final byte TYPE_MOVE = 0;
	public static final byte TYPE_CREATE = 1;
	public static final byte TYPE_DELETE = 2;

	public static SubvoxelChange move(ChunkPos chunkPos, int verticalChunk, BlockPos nodePos, BlockPos newNodePos) {
		BlockPos block = new BlockPos(chunkPos.x * 16 + Math.floorDiv(nodePos.getX(), VerticalSubvoxelChunk.SUBVOXELS_PER_VOXEL), verticalChunk * 16 + Math.floorDiv(nodePos.getY(), VerticalSubvoxelChunk.SUBVOXELS_PER_VOXEL), chunkPos.z * 16 + Math.floorDiv(nodePos.getZ(), VerticalSubvoxelChunk.SUBVOXELS_PER_VOXEL));
		BlockPos pos = new BlockPos(Math.floorMod(nodePos.getX(), VerticalSubvoxelChunk.SUBVOXELS_PER_VOXEL), Math.floorMod(nodePos.getY(), VerticalSubvoxelChunk.SUBVOXELS_PER_VOXEL), Math.floorMod(nodePos.getZ(), VerticalSubvoxelChunk.SUBVOXELS_PER_VOXEL));
		BlockPos change = newNodePos.subtract(nodePos);
		return new SubvoxelChange(TYPE_MOVE, block.asLong(), pos.asLong(), change.asLong());
	}

	public static SubvoxelChange create(ChunkPos chunkPos, int verticalChunk, BlockPos nodePos, SVONode node) {
		BlockPos block = new BlockPos(chunkPos.x * 16 + Math.floorDiv(nodePos.getX(), VerticalSubvoxelChunk.SUBVOXELS_PER_VOXEL), verticalChunk * 16 + Math.floorDiv(nodePos.getY(), VerticalSubvoxelChunk.SUBVOXELS_PER_VOXEL), chunkPos.z * 16 + Math.floorDiv(nodePos.getZ(), VerticalSubvoxelChunk.SUBVOXELS_PER_VOXEL));
		BlockPos pos = new BlockPos(Math.floorMod(nodePos.getX(), VerticalSubvoxelChunk.SUBVOXELS_PER_VOXEL), Math.floorMod(nodePos.getY(), VerticalSubvoxelChunk.SUBVOXELS_PER_VOXEL), Math.floorMod(nodePos.getZ(), VerticalSubvoxelChunk.SUBVOXELS_PER_VOXEL));
		long change = node.pack();
		return new SubvoxelChange(TYPE_CREATE, block.asLong(), pos.asLong(), change);
	}

	public static SubvoxelChange delete(ChunkPos chunkPos, int verticalChunk, BlockPos nodePos) {
		BlockPos block = new BlockPos(chunkPos.x * 16 + Math.floorDiv(nodePos.getX(), VerticalSubvoxelChunk.SUBVOXELS_PER_VOXEL), verticalChunk * 16 + Math.floorDiv(nodePos.getY(), VerticalSubvoxelChunk.SUBVOXELS_PER_VOXEL), chunkPos.z * 16 + Math.floorDiv(nodePos.getZ(), VerticalSubvoxelChunk.SUBVOXELS_PER_VOXEL));
		BlockPos pos = new BlockPos(Math.floorMod(nodePos.getX(), VerticalSubvoxelChunk.SUBVOXELS_PER_VOXEL), Math.floorMod(nodePos.getY(), VerticalSubvoxelChunk.SUBVOXELS_PER_VOXEL), Math.floorMod(nodePos.getZ(), VerticalSubvoxelChunk.SUBVOXELS_PER_VOXEL));
		return new SubvoxelChange(TYPE_DELETE, block.asLong(), pos.asLong(), 0);
	}

	public record SubvoxelMove(ChunkPos chunkPos, int verticalChunk, BlockPos nodePos, BlockPos newNodePos) {}

	public SubvoxelMove asMove() {
		if (type != TYPE_MOVE) {
			throw new IllegalStateException("Wrong type");
		}
		BlockPos blockPos = BlockPos.of(block);
		ChunkPos chunkPos = new ChunkPos(Math.floorDiv(blockPos.getX(), 16), Math.floorDiv(blockPos.getZ(), 16));
		int verticalChunk = Math.floorDiv(blockPos.getY(), 16);
		BlockPos posPos = BlockPos.of(pos);
		BlockPos nodePos = posPos.offset(Math.floorMod(blockPos.getX(), 16) * VerticalSubvoxelChunk.SUBVOXELS_PER_VOXEL, Math.floorMod(blockPos.getY(), 16) * VerticalSubvoxelChunk.SUBVOXELS_PER_VOXEL, Math.floorMod(blockPos.getZ(), 16) * VerticalSubvoxelChunk.SUBVOXELS_PER_VOXEL);
		BlockPos changePos = BlockPos.of(change);
		BlockPos newNodePos = new BlockPos(nodePos.getX() + changePos.getX(), nodePos.getY() + changePos.getY(), nodePos.getZ() + changePos.getZ());
		return new SubvoxelMove(chunkPos, verticalChunk, nodePos, newNodePos);
	}

	public record SubvoxelCreate(ChunkPos chunkPos, int verticalChunk, BlockPos nodePos, SVONode node) {}

	public SubvoxelCreate asCreate() {
		if (type != TYPE_CREATE) {
			throw new IllegalStateException("Wrong type");
		}
		BlockPos blockPos = BlockPos.of(block);
		ChunkPos chunkPos = new ChunkPos(Math.floorDiv(blockPos.getX(), 16), Math.floorDiv(blockPos.getZ(), 16));
		int verticalChunk = Math.floorDiv(blockPos.getY(), 16);
		BlockPos posPos = BlockPos.of(pos);
		BlockPos nodePos = posPos.offset(Math.floorMod(blockPos.getX(), 16) * VerticalSubvoxelChunk.SUBVOXELS_PER_VOXEL, Math.floorMod(blockPos.getY(), 16) * VerticalSubvoxelChunk.SUBVOXELS_PER_VOXEL, Math.floorMod(blockPos.getZ(), 16) * VerticalSubvoxelChunk.SUBVOXELS_PER_VOXEL);
		SVONode node = new SVONode();
		node.unpack(change);
		return new SubvoxelCreate(chunkPos, verticalChunk, nodePos, node);
	}

	public record SubvoxelDelete(ChunkPos chunkPos, int verticalChunk, BlockPos nodePos) {}

	public SubvoxelDelete asDelete() {
		if (type != TYPE_DELETE) {
			throw new IllegalStateException("Wrong type");
		}

		BlockPos blockPos = BlockPos.of(block);
		ChunkPos chunkPos = new ChunkPos(Math.floorDiv(blockPos.getX(), 16), Math.floorDiv(blockPos.getZ(), 16));
		int verticalChunk = Math.floorDiv(blockPos.getY(), 16);
		BlockPos posPos = BlockPos.of(pos);
		BlockPos nodePos = posPos.offset(Math.floorMod(blockPos.getX(), 16) * VerticalSubvoxelChunk.SUBVOXELS_PER_VOXEL, Math.floorMod(blockPos.getY(), 16) * VerticalSubvoxelChunk.SUBVOXELS_PER_VOXEL, Math.floorMod(blockPos.getZ(), 16) * VerticalSubvoxelChunk.SUBVOXELS_PER_VOXEL);
		return new SubvoxelDelete(chunkPos, verticalChunk, nodePos);
	}
}
