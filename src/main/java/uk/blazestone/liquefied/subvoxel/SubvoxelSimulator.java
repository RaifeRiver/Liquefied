package uk.blazestone.liquefied.subvoxel;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import uk.blazestone.liquefied.Liquefied;
import uk.blazestone.liquefied.network.SubvoxelChange;
import uk.blazestone.liquefied.network.SubvoxelChangePayload;
import uk.blazestone.liquefied.registry.LiquefiedAttachmentTypes;

import java.util.*;

@EventBusSubscriber(modid = Liquefied.MODID)
public class SubvoxelSimulator {
	public static final HashMap<ResourceKey<Level>, ArrayList<ChunkPos>> LOADED_CHUNKS = new HashMap<>();
	private static final HashSet<ChunkPos> DIRTY_CHUNKS = new HashSet<>();
	private static final Random RANDOM = new Random();
	private static final int[][] INDEX_CHOICES = new int[][] {
			{0, 1, 4, 5}, {0, 1, 5, 4},
			{0, 4, 1, 5}, {0, 4, 5, 1},
			{0, 5, 1, 4}, {0, 5, 4, 1},
			{1, 0, 4, 5}, {1, 0, 5, 4},
			{1, 4, 0, 5}, {1, 4, 5, 0},
			{1, 5, 0, 4}, {1, 5, 4, 0},
			{4, 0, 1, 5}, {4, 0, 5, 1},
			{4, 1, 0, 5}, {4, 1, 5, 0},
			{4, 5, 0, 1}, {4, 5, 1, 0},
			{5, 0, 1, 4}, {5, 0, 4, 1},
			{5, 1, 0, 4}, {5, 1, 4, 0},
			{5, 4, 0, 1}, {5, 4, 1, 0}
	};
	private static final List<SubvoxelChange> SUBVOXEL_CHANGES = new ArrayList<>();
	public static final int RAIN_SPAWN_DISTANCE = 2;

	@SubscribeEvent
	public static void onChunkLoad(ChunkEvent.Load event) {
		if (!(event.getLevel() instanceof ServerLevel level)) {
			return;
		}
		LOADED_CHUNKS.computeIfAbsent(level.dimension(), (key) -> new ArrayList<>()).add(event.getChunk().getPos());
	}

	@SubscribeEvent
	public static void onChunkUnload(ChunkEvent.Unload event) {
		if (!(event.getLevel() instanceof ServerLevel level)) {
			return;
		}
		LOADED_CHUNKS.computeIfPresent(level.dimension(), (key, value) -> {
			value.remove(event.getChunk().getPos());
			return value.isEmpty() ? null : value;
		});
	}

	private static boolean isEmpty(BlockPos nodePos, int verticalChunkIndex, LevelChunk chunk) {
		int y = nodePos.getY() + verticalChunkIndex * VerticalSubvoxelChunk.SUBVOXELS_PER_CHUNK;
		BlockState blockState = null;
		Level level = chunk.getLevel();
		BlockPos blockPos = null;
		ChunkPos chunkPos;
		if (nodePos.getX() >= 0 && nodePos.getZ() >= 0 && nodePos.getX() < VerticalSubvoxelChunk.SUBVOXELS_PER_CHUNK && nodePos.getZ() < VerticalSubvoxelChunk.SUBVOXELS_PER_CHUNK) {
			blockPos = new BlockPos(Math.floorDiv(nodePos.getX(), VerticalSubvoxelChunk.SUBVOXELS_PER_VOXEL), y / VerticalSubvoxelChunk.SUBVOXELS_PER_VOXEL + chunk.getMinBuildHeight(), Math.floorDiv(nodePos.getZ(), VerticalSubvoxelChunk.SUBVOXELS_PER_VOXEL));
			blockState = chunk.getBlockState(blockPos);
			chunkPos = chunk.getPos();
		}
		else {
			int chunkX = chunk.getPos().x + Math.floorDiv(nodePos.getX(), VerticalSubvoxelChunk.SUBVOXELS_PER_CHUNK);
			int chunkZ = chunk.getPos().z + Math.floorDiv(nodePos.getZ(), VerticalSubvoxelChunk.SUBVOXELS_PER_CHUNK);
			chunkPos = new ChunkPos(chunkX, chunkZ);
			LevelChunk offsetChunk = level.getChunkSource().getChunkNow(chunkX, chunkZ);
			if (offsetChunk != null) {
				blockPos = new BlockPos(Math.floorDiv(nodePos.getX(), VerticalSubvoxelChunk.SUBVOXELS_PER_VOXEL) & 15, y / VerticalSubvoxelChunk.SUBVOXELS_PER_VOXEL + chunk.getMinBuildHeight(), Math.floorDiv(nodePos.getZ(), VerticalSubvoxelChunk.SUBVOXELS_PER_VOXEL) & 15);
				blockState = offsetChunk.getBlockState(blockPos);
			}
		}
		if (blockState == null || blockState.isAir()) {
			return true;
		}
		BlockPos worldBlockPos = blockPos.offset(chunkPos.x * 16, 0, chunkPos.z * 16);
		if (blockState.isCollisionShapeFullBlock(level, worldBlockPos)) {
			return false;
		}
		double startX = Math.floorMod(nodePos.getX(), VerticalSubvoxelChunk.SUBVOXELS_PER_VOXEL) * VerticalSubvoxelChunk.VOXELS_PER_SUBVOXEL;
		double startY = (nodePos.getY() % VerticalSubvoxelChunk.SUBVOXELS_PER_VOXEL) * VerticalSubvoxelChunk.VOXELS_PER_SUBVOXEL;
		double startZ = Math.floorMod(nodePos.getZ(), VerticalSubvoxelChunk.SUBVOXELS_PER_VOXEL) * VerticalSubvoxelChunk.VOXELS_PER_SUBVOXEL;
		return !Shapes.joinIsNotEmpty(blockState.getCollisionShape(level, worldBlockPos), Shapes.create(startX, startY, startZ, startX + VerticalSubvoxelChunk.VOXELS_PER_SUBVOXEL, startY + VerticalSubvoxelChunk.VOXELS_PER_SUBVOXEL, startZ + VerticalSubvoxelChunk.VOXELS_PER_SUBVOXEL), BooleanOp.AND);
	}

	private static void setNode(BlockPos nodePos, SVONode node, VerticalSubvoxelChunk[] subvoxelChunks, int verticalChunkIndex, LevelChunk chunk) {
		int y = nodePos.getY() + verticalChunkIndex * VerticalSubvoxelChunk.SUBVOXELS_PER_CHUNK;
		if (nodePos.getX() >= 0 && nodePos.getZ() >= 0 && nodePos.getX() < VerticalSubvoxelChunk.SUBVOXELS_PER_CHUNK && nodePos.getZ() < VerticalSubvoxelChunk.SUBVOXELS_PER_CHUNK) {
			subvoxelChunks[y / VerticalSubvoxelChunk.SUBVOXELS_PER_CHUNK].setNode(nodePos.getX(), y % VerticalSubvoxelChunk.SUBVOXELS_PER_CHUNK, nodePos.getZ(), node);
		}
		else {
			int chunkX = chunk.getPos().x + Math.floorDiv(nodePos.getX(), VerticalSubvoxelChunk.SUBVOXELS_PER_CHUNK);
			int chunkZ = chunk.getPos().z + Math.floorDiv(nodePos.getZ(), VerticalSubvoxelChunk.SUBVOXELS_PER_CHUNK);
			LevelChunk offsetChunk = chunk.getLevel().getChunkSource().getChunkNow(chunkX, chunkZ);
			if (offsetChunk == null) {
				return;
			}
			if (!offsetChunk.hasData(LiquefiedAttachmentTypes.SUBVOXEL_CHUNK_ATTACHMENT_TYPE)) {
				offsetChunk.setData(LiquefiedAttachmentTypes.SUBVOXEL_CHUNK_ATTACHMENT_TYPE, new SubvoxelChunk((chunk.getHeight() + 15) / 16));
			}
			SubvoxelChunk subvoxelChunk = offsetChunk.getData(LiquefiedAttachmentTypes.SUBVOXEL_CHUNK_ATTACHMENT_TYPE);
			subvoxelChunk.getVerticalChunks()[y / VerticalSubvoxelChunk.SUBVOXELS_PER_CHUNK].setNode(Math.floorMod(nodePos.getX(), VerticalSubvoxelChunk.SUBVOXELS_PER_CHUNK), y % VerticalSubvoxelChunk.SUBVOXELS_PER_CHUNK, Math.floorMod(nodePos.getZ(), VerticalSubvoxelChunk.SUBVOXELS_PER_CHUNK), node);
			DIRTY_CHUNKS.add(offsetChunk.getPos());
		}
	}

	private static SVONode getNode(BlockPos nodePos, VerticalSubvoxelChunk[] subvoxelChunks, int verticalChunkIndex, LevelChunk chunk) {
		int y = nodePos.getY() + verticalChunkIndex * VerticalSubvoxelChunk.SUBVOXELS_PER_CHUNK;
		if (nodePos.getX() >= 0 && nodePos.getZ() >= 0 && nodePos.getX() < VerticalSubvoxelChunk.SUBVOXELS_PER_CHUNK && nodePos.getZ() < VerticalSubvoxelChunk.SUBVOXELS_PER_CHUNK) {
			int verticalChunkIndex2 = y / VerticalSubvoxelChunk.SUBVOXELS_PER_CHUNK;
			if (verticalChunkIndex2 >= subvoxelChunks.length) {
				return null;
			}
			return subvoxelChunks[verticalChunkIndex2].getNode(nodePos.getX(), y % VerticalSubvoxelChunk.SUBVOXELS_PER_CHUNK, nodePos.getZ());
		}
		else {
			int chunkX = chunk.getPos().x + Math.floorDiv(nodePos.getX(), VerticalSubvoxelChunk.SUBVOXELS_PER_CHUNK);
			int chunkZ = chunk.getPos().z + Math.floorDiv(nodePos.getZ(), VerticalSubvoxelChunk.SUBVOXELS_PER_CHUNK);
			LevelChunk offsetChunk = chunk.getLevel().getChunkSource().getChunkNow(chunkX, chunkZ);
			if (offsetChunk == null || !offsetChunk.hasData(LiquefiedAttachmentTypes.SUBVOXEL_CHUNK_ATTACHMENT_TYPE)) {
				return null;
			}
			SubvoxelChunk subvoxelChunk = offsetChunk.getData(LiquefiedAttachmentTypes.SUBVOXEL_CHUNK_ATTACHMENT_TYPE);
			VerticalSubvoxelChunk[] verticalChunks = subvoxelChunk.getVerticalChunks();
			int verticalChunkIndex2 = y / VerticalSubvoxelChunk.SUBVOXELS_PER_CHUNK;
			if (verticalChunkIndex2 >= verticalChunks.length) {
				return null;
			}
			return verticalChunks[verticalChunkIndex2].getNode(Math.floorMod(nodePos.getX(), VerticalSubvoxelChunk.SUBVOXELS_PER_CHUNK), y % VerticalSubvoxelChunk.SUBVOXELS_PER_CHUNK, Math.floorMod(nodePos.getZ(), VerticalSubvoxelChunk.SUBVOXELS_PER_CHUNK));
		}
	}

	private static byte getRandomSide(BlockPos blockPos, VerticalSubvoxelChunk[] subvoxelChunks, int verticalChunkIndex, LevelChunk chunk, byte lastSide) {
		ArrayList<Byte> emptyPositions = new ArrayList<>();
		BlockPos northPos = blockPos.north();
		if (isEmpty(northPos, verticalChunkIndex, chunk)) {
			SVONode northNode = getNode(northPos, subvoxelChunks, verticalChunkIndex, chunk);
			if (northNode == null || northNode.isLeafNode() && northNode.getFirstChildIndex() != 1) {
				if (lastSide == SVONode.LAST_DIRECTION_NORTH && RANDOM.nextBoolean()) {
					return SVONode.LAST_DIRECTION_NORTH;
				}
				emptyPositions.add(SVONode.LAST_DIRECTION_NORTH);
			}
		}
		BlockPos southPos = blockPos.south();
		if (isEmpty(southPos, verticalChunkIndex, chunk)) {
			SVONode southNode = getNode(southPos, subvoxelChunks, verticalChunkIndex, chunk);
			if (southNode == null || southNode.isLeafNode() && southNode.getFirstChildIndex() != 1) {
				if (lastSide == SVONode.LAST_DIRECTION_SOUTH && RANDOM.nextBoolean()) {
					return SVONode.LAST_DIRECTION_SOUTH;
				}
				emptyPositions.add(SVONode.LAST_DIRECTION_SOUTH);
			}
		}
		BlockPos eastPos = blockPos.east();
		if (isEmpty(eastPos, verticalChunkIndex, chunk)) {
			SVONode eastNode = getNode(eastPos, subvoxelChunks, verticalChunkIndex, chunk);
			if (eastNode == null || eastNode.isLeafNode() && eastNode.getFirstChildIndex() != 1) {
				if (lastSide == SVONode.LAST_DIRECTION_EAST && RANDOM.nextBoolean()) {
					return SVONode.LAST_DIRECTION_EAST;
				}
				emptyPositions.add(SVONode.LAST_DIRECTION_EAST);
			}
		}
		BlockPos westPos = blockPos.west();
		if (isEmpty(westPos, verticalChunkIndex, chunk)) {
			SVONode westNode = getNode(westPos, subvoxelChunks, verticalChunkIndex, chunk);
			if (westNode == null || westNode.isLeafNode() && westNode.getFirstChildIndex() != 1) {
				if (lastSide == SVONode.LAST_DIRECTION_WEST && RANDOM.nextBoolean()) {
					return SVONode.LAST_DIRECTION_WEST;
				}
				emptyPositions.add(SVONode.LAST_DIRECTION_WEST);
			}
		}
		return emptyPositions.isEmpty() ? SVONode.LAST_DIRECTION_NONE : emptyPositions.get(RANDOM.nextInt(emptyPositions.size()));
	}

	private static boolean simulateNode(VerticalSubvoxelChunk[] verticalChunks, int verticalChunkIndex, BlockPos nodePos, SVONode node, LevelChunk chunk, int depth) {
		if (node == null || !node.isActive()) {
			return false;
		}
		boolean changed = false;
		if (depth == 0) {
			if (node.getFirstChildIndex() == 0) {
				return false;
			}
			VerticalSubvoxelChunk verticalChunk = verticalChunks[verticalChunkIndex];
			if (nodePos.getY() != 0 || verticalChunkIndex > 0) {
				BlockPos belowPos = nodePos.below();
				SVONode belowNode = getNode(belowPos, verticalChunks, verticalChunkIndex, chunk);
				BlockPos newPos;
				byte newSide = SVONode.LAST_DIRECTION_NONE;
				if ((belowNode == null || belowNode.isLeafNode() && belowNode.getFirstChildIndex() != 1) && isEmpty(belowPos, verticalChunkIndex, chunk)) {
					newPos = belowPos;
				}
				else {
					newSide = getRandomSide(belowPos, verticalChunks, verticalChunkIndex, chunk, node.getLastDirection());
					newPos = switch (newSide) {
						case SVONode.LAST_DIRECTION_NORTH -> belowPos.north();
						case SVONode.LAST_DIRECTION_SOUTH -> belowPos.south();
						case SVONode.LAST_DIRECTION_EAST -> belowPos.east();
						case SVONode.LAST_DIRECTION_WEST -> belowPos.west();
						default -> null;
					};
					if (newPos != null && !isEmpty(newPos.above(), verticalChunkIndex, chunk)) {
						newPos = null;
						newSide = SVONode.LAST_DIRECTION_NONE;
					}
				}
				if (newPos == null) {
					newSide = getRandomSide(nodePos, verticalChunks, verticalChunkIndex, chunk, node.getLastDirection());
					newPos = switch (newSide) {
						case SVONode.LAST_DIRECTION_NORTH -> nodePos.north();
						case SVONode.LAST_DIRECTION_SOUTH -> nodePos.south();
						case SVONode.LAST_DIRECTION_EAST -> nodePos.east();
						case SVONode.LAST_DIRECTION_WEST -> nodePos.west();
						default -> null;
					};
				}
				if (newPos != null) {
					node.setLastDirection(newSide);
					setNode(newPos, node, verticalChunks, verticalChunkIndex, chunk);
					SVONode newNode = new SVONode();
					newNode.setLeafNode(true);
					newNode.setFirstChildIndex(0);
					verticalChunk.setNode(nodePos, newNode);
					SUBVOXEL_CHANGES.add(SubvoxelChange.move(chunk.getPos(), verticalChunkIndex, nodePos, newPos));
					changed = true;
				}
			}
			else {
				SVONode newNode = new SVONode();
				newNode.setLeafNode(true);
				newNode.setFirstChildIndex(0);
				verticalChunk.setNode(nodePos, newNode);
				changed = true;
				SUBVOXEL_CHANGES.add(SubvoxelChange.delete(chunk.getPos(), verticalChunkIndex, nodePos));
			}
			if (!changed) {
				node.setActive(false);
				verticalChunk.setNode(nodePos, node);
			}
			else {
				for (int x = -1; x <= 1; x++) {
					for (int y = -1; y <= 1; y++) {
						for (int z = -1; z <= 1; z++) {
							if (x == 0 && y == 0 && z == 0) {
								continue;
							}
							BlockPos adjacentPos = nodePos.offset(x, y, z);
							SVONode adjacentNode = getNode(adjacentPos, verticalChunks, verticalChunkIndex, chunk);
							if (adjacentNode != null && adjacentNode.getFirstChildIndex() == 1) {
								adjacentNode.setActive(true);
								setNode(adjacentPos, adjacentNode, verticalChunks, verticalChunkIndex, chunk);
							}
						}
					}
				}
			}
		}
		else {
			depth--;
			for (int y = 0; y < 2; y++) {
				int[] indices = INDEX_CHOICES[RANDOM.nextInt(INDEX_CHOICES.length)];
				for (int index : indices) {
					if (y == 1) {
						index |= 2;
					}
					SVONode childNode = verticalChunks[verticalChunkIndex].getChildNode(node, index);
					if (childNode.isLeafNode() && childNode.getFirstChildIndex() != 1) {
						continue;
					}
					int xOffset = (index & 1) == 1 ? 1 << depth : 0;
					int yOffset = y << depth;
					int zOffset = (index & 4) == 4 ? 1 << depth : 0;
					changed |= simulateNode(verticalChunks, verticalChunkIndex, nodePos.offset(xOffset, yOffset, zOffset), childNode, chunk, depth);
				}
			}
		}
		return changed;
	}

	@SubscribeEvent
	public static void onLevelTick(LevelTickEvent.Post event) {
		if (!(event.getLevel() instanceof ServerLevel level) || !level.tickRateManager().runsNormally()) {
			return;
		}
		ArrayList<ChunkPos> loadedChunks = LOADED_CHUNKS.get(level.dimension());
		if (loadedChunks == null) {
			return;
		}
		for (ChunkPos chunkPos : loadedChunks) {
			LevelChunk chunk = level.getChunkSource().getChunkNow(chunkPos.x, chunkPos.z);
			if (chunk == null || !chunk.hasData(LiquefiedAttachmentTypes.SUBVOXEL_CHUNK_ATTACHMENT_TYPE)) {
				continue;
			}
			SubvoxelChunk subvoxelChunk = chunk.getData(LiquefiedAttachmentTypes.SUBVOXEL_CHUNK_ATTACHMENT_TYPE);
			VerticalSubvoxelChunk[] verticalChunks = subvoxelChunk.getVerticalChunks();
			int depth = VerticalSubvoxelChunk.MAX_DEPTH;
			boolean changed = false;
			for (int i = 0; i < verticalChunks.length; i++) {
				boolean chunkChanged = simulateNode(verticalChunks, i, new BlockPos(0, 0, 0), verticalChunks[i].getRootNode(), chunk, depth);
				verticalChunks[i].compact();
				if (chunkChanged) {
					changed = true;
					verticalChunks[i].setDirty(true);
				}
			}
			if (level.isRaining() && level.getGameTime() % 20 == 0 && RANDOM.nextInt(20) == 0) {
				boolean rainChunk = false;
				for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
					if (chunkPos.getChessboardDistance(player.chunkPosition()) <= RAIN_SPAWN_DISTANCE) {
						rainChunk = true;
						break;
					}
				}
				if (rainChunk) {
					SVONode rainNode = new SVONode();
					rainNode.setLeafNode(true);
					rainNode.setFirstChildIndex(1);
					rainNode.setActive(true);
					int verticalChunkIndex = verticalChunks.length - 1;
					VerticalSubvoxelChunk verticalChunk = verticalChunks[verticalChunkIndex];
					BlockPos nodePos = new BlockPos(RANDOM.nextInt(VerticalSubvoxelChunk.SUBVOXELS_PER_CHUNK), VerticalSubvoxelChunk.SUBVOXELS_PER_CHUNK - 1, RANDOM.nextInt(VerticalSubvoxelChunk.SUBVOXELS_PER_CHUNK));
					verticalChunk.setNode(nodePos, rainNode);
					changed = true;
					verticalChunk.setDirty(true);
					SUBVOXEL_CHANGES.add(SubvoxelChange.create(chunk.getPos(), verticalChunkIndex, nodePos, rainNode));
				}
			}
			if (changed) {
				DIRTY_CHUNKS.add(chunkPos);
			}
		}
		for (ChunkPos chunkPos : DIRTY_CHUNKS) {
			LevelChunk chunk = level.getChunkSource().getChunkNow(chunkPos.x, chunkPos.z);
			if (chunk == null || !chunk.hasData(LiquefiedAttachmentTypes.SUBVOXEL_CHUNK_ATTACHMENT_TYPE)) {
				continue;
			}
			SubvoxelChunk subvoxelChunk = chunk.getData(LiquefiedAttachmentTypes.SUBVOXEL_CHUNK_ATTACHMENT_TYPE);
			chunk.setData(LiquefiedAttachmentTypes.SUBVOXEL_CHUNK_ATTACHMENT_TYPE, subvoxelChunk);
			chunk.setUnsaved(true);
		}
		if (!SUBVOXEL_CHANGES.isEmpty()) {
			SubvoxelChangePayload subvoxelChangePayload = new SubvoxelChangePayload(new ArrayList<>(SUBVOXEL_CHANGES));
			PacketDistributor.sendToAllPlayers(subvoxelChangePayload);
			SUBVOXEL_CHANGES.clear();
		}
		DIRTY_CHUNKS.clear();
	}

	private static void setActive(VerticalSubvoxelChunk verticalChunk, SVONode node) {
		if (node == null) {
			return;
		}
		node.setActive(true);
		verticalChunk.updateNode(node);
		if (!node.isLeafNode() && node.getFirstChildIndex() != -1) {
			for (int i = 0; i < 8; i++) {
				SVONode childNode = verticalChunk.getChildNode(node, i);
				setActive(verticalChunk, childNode);
			}
		}
	}

	private static void setBlockActive(BlockPos blockPos, ServerLevel level) {
		LevelChunk chunk = level.getChunkAt(blockPos);
		if (chunk.hasData(LiquefiedAttachmentTypes.SUBVOXEL_CHUNK_ATTACHMENT_TYPE)) {
			SubvoxelChunk subvoxelChunk = chunk.getData(LiquefiedAttachmentTypes.SUBVOXEL_CHUNK_ATTACHMENT_TYPE);
			VerticalSubvoxelChunk verticalSubvoxelChunk = subvoxelChunk.getVerticalChunks()[(blockPos.getY() - chunk.getMinBuildHeight()) / 16];
			BlockPos nodePos = new BlockPos((blockPos.getX() & 15) * VerticalSubvoxelChunk.SUBVOXELS_PER_VOXEL, (blockPos.getY() & 15) * VerticalSubvoxelChunk.SUBVOXELS_PER_VOXEL, (blockPos.getZ() & 15) * VerticalSubvoxelChunk.SUBVOXELS_PER_VOXEL);
			SVONode node = verticalSubvoxelChunk.getNode(nodePos, 4);
			setActive(verticalSubvoxelChunk, node);
			subvoxelChunk.updateAttachment(level, chunk);
		}
	}

	private static void onBlockEvent(BlockEvent event) {
		if (!(event.getLevel() instanceof ServerLevel level)) {
			return;
		}
		BlockPos updatePos = event.getPos();
		setBlockActive(updatePos, level);
		for (Direction direction : Direction.values()) {
			setBlockActive(updatePos.relative(direction), level);
		}
	}

	@SubscribeEvent
	public static void onEntityPlaceBlock(BlockEvent.EntityPlaceEvent event) {
		onBlockEvent(event);
	}

	@SubscribeEvent
	public static void onBreakBlock(BlockEvent.BreakEvent event) {
		onBlockEvent(event);
	}

	@SubscribeEvent
	public static void onNeighbourNotify(BlockEvent.NeighborNotifyEvent event) {
		onBlockEvent(event);
	}

	private static int getIntersectingLeafCount(Level level, AABB aabb) {
		double aabbMinY = aabb.minY - level.getMinBuildHeight();
		double aabbMaxY = aabb.maxY - level.getMinBuildHeight();
		int minChunkX = (int) (aabb.minX / 16.0);
		int minChunkY = (int) (aabbMinY / 16.0);
		int minChunkZ = (int) (aabb.minZ / 16.0);
		int maxChunkX = (int) (aabb.maxX / 16.0);
		int maxChunkY = (int) (aabbMaxY / 16.0);
		int maxChunkZ = (int) (aabb.maxZ / 16.0);
		int leafCount = 0;
		for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
			for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
				LevelChunk chunk = level.getChunkSource().getChunkNow(chunkX, chunkZ);
				if (chunk == null || !chunk.hasData(LiquefiedAttachmentTypes.SUBVOXEL_CHUNK_ATTACHMENT_TYPE)) {
					continue;
				}
				SubvoxelChunk subvoxelChunk = chunk.getData(LiquefiedAttachmentTypes.SUBVOXEL_CHUNK_ATTACHMENT_TYPE);
				VerticalSubvoxelChunk[] verticalChunks = subvoxelChunk.getVerticalChunks();
				int minX = chunkX != minChunkX ? 0 : Math.floorMod((int) aabb.minX, 16) * VerticalSubvoxelChunk.SUBVOXELS_PER_VOXEL;
				int minZ = chunkZ != minChunkZ ? 0 : Math.floorMod((int) aabb.minZ, 16) * VerticalSubvoxelChunk.SUBVOXELS_PER_VOXEL;
				int maxX = chunkX != maxChunkX ? 16 : Math.floorMod((int) aabb.maxX, 16) * VerticalSubvoxelChunk.SUBVOXELS_PER_VOXEL;
				int maxZ = chunkZ != maxChunkZ ? 16 : Math.floorMod((int) aabb.maxZ, 16) * VerticalSubvoxelChunk.SUBVOXELS_PER_VOXEL;
				for (int chunkY = minChunkY; chunkY <= maxChunkY; chunkY++) {
					if (chunkY >= verticalChunks.length) {
						break;
					}
					int minY = chunkY != minChunkY ? 0 : Math.floorMod((int) aabbMinY, 16) * VerticalSubvoxelChunk.SUBVOXELS_PER_VOXEL;
					int maxY = chunkY != maxChunkY ? 16 : Math.floorMod((int) aabbMaxY, 16) * VerticalSubvoxelChunk.SUBVOXELS_PER_VOXEL;
					VerticalSubvoxelChunk verticalChunk = verticalChunks[chunkY];
					for (int x = minX; x <= maxX; x++) {
						for (int y = minY; y <= maxY; y++) {
							for (int z = minZ; z <= maxZ; z++) {
								SVONode node = verticalChunk.getNode(x, y, z);
								if (node != null && node.isLeafNode() && node.getFirstChildIndex() == 1) {
									leafCount++;
								}
							}
						}
					}
				}
			}
		}
		return leafCount;
	}


	@SubscribeEvent
	public static void onPostPlayerTick(PlayerTickEvent.Post event) {
		Player player = event.getEntity();
		Level level = player.level();
		AABB hitbox = player.getHitbox();
		int intersectingCount = getIntersectingLeafCount(level, hitbox);
		double hitboxVolume = hitbox.getXsize() * hitbox.getYsize() * hitbox.getZsize();
		int maxIntersectingCount = (int) Math.ceil(hitboxVolume * VerticalSubvoxelChunk.SUBVOXELS_PER_VOXEL_CUBE);
		float dragMultiplier = Math.max(0.5f, 1.0f - 0.5f * intersectingCount / maxIntersectingCount);
		Vec3 deltaMovement = player.getDeltaMovement();
		deltaMovement = deltaMovement.multiply(dragMultiplier, dragMultiplier, dragMultiplier);
		player.setDeltaMovement(deltaMovement);
	}
}
