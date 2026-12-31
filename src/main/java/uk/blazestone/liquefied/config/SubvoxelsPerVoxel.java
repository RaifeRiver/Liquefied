package uk.blazestone.liquefied.config;

import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.TranslatableEnum;
import org.jetbrains.annotations.NotNull;

@SuppressWarnings("unused")
public enum SubvoxelsPerVoxel implements TranslatableEnum {
	SUBVOXELS_1(1),
	SUBVOXELS_2(2),
	SUBVOXELS_4(4),
	SUBVOXELS_8(8),
	SUBVOXELS_16(16);

	private final int mSubvoxelsPerVoxel;

	SubvoxelsPerVoxel(int subvoxelsPerVoxel) {
		mSubvoxelsPerVoxel = subvoxelsPerVoxel;
	}

	public int getSubvoxelsPerVoxel() {
		return mSubvoxelsPerVoxel;
	}

	@Override
	public @NotNull Component getTranslatedName() {
		return Component.literal(String.valueOf(mSubvoxelsPerVoxel));
	}
}
