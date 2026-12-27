package uk.blazestone.chemistrymod.subvoxel;

public class SVONode {
	public static final byte LAST_DIRECTION_NONE = 0;
	public static final byte LAST_DIRECTION_NORTH = 1;
	public static final byte LAST_DIRECTION_SOUTH = 2;
	public static final byte LAST_DIRECTION_EAST = 3;
	public static final byte LAST_DIRECTION_WEST = 4;

	private boolean mActive;
	private boolean mLeafNode;
	private int mFirstChildIndex;
	private SVONode mParentNode;
	private int mIndex;
	private byte mLastDirection;

	public void unpack(long packed) {
		mActive = (packed & 1) == 1;
		mLeafNode = (packed & 2) == 2;
		mFirstChildIndex = (int) (packed >> 2);
		mLastDirection = (byte) (packed >> 34 & 7);
		if (mFirstChildIndex == -1) {
			mLeafNode = true;
			mFirstChildIndex = 0;
		}
	}

	public void setActive(boolean active) {
		mActive = active;
	}

	public boolean isActive() {
		return mActive;
	}

	public void setLeafNode(boolean leafNode) {
		mLeafNode = leafNode;
	}

	public boolean isLeafNode() {
		return mLeafNode;
	}

	public void setFirstChildIndex(int firstChildIndex) {
		mFirstChildIndex = firstChildIndex;
	}

	public int getFirstChildIndex() {
		return mFirstChildIndex;
	}

	public void setParentNode(SVONode parentNode) {
		mParentNode = parentNode;
	}

	public SVONode getParentNode() {
		return mParentNode;
	}

	public void setIndex(int index) {
		mIndex = index;
	}

	public int getIndex() {
		return mIndex;
	}

	public int getChildIndex(int x, int y, int z) {
		return mFirstChildIndex + (x | y << 1 | z << 2);
	}

	public void setLastDirection(byte lastDirection) {
		mLastDirection = lastDirection;
	}

	public byte getLastDirection() {
		return mLastDirection;
	}

	public long pack() {
		long packed = 0;
		packed |= mActive ? 1 : 0;
		packed |= mLeafNode ? 2 : 0;
		packed |= (long) mFirstChildIndex << 2L;
		packed |= (long) mLastDirection << 34L;
		return packed;
	}

	public boolean contentsEqual(SVONode node) {
		if (mLeafNode != node.mLeafNode) {
			return false;
		}
		return mFirstChildIndex == node.mFirstChildIndex;
	}
}
