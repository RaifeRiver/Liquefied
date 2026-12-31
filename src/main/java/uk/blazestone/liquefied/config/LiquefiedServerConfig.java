package uk.blazestone.liquefied.config;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.commons.lang3.tuple.Pair;
import uk.blazestone.liquefied.Liquefied;
import uk.blazestone.liquefied.subvoxel.VerticalSubvoxelChunk;

@EventBusSubscriber(modid = Liquefied.MODID)
public class LiquefiedServerConfig {
	public static final LiquefiedServerConfig CONFIG;
	public static final ModConfigSpec CONFIG_SPEC;

	static {
		Pair<LiquefiedServerConfig, ModConfigSpec> pair = new ModConfigSpec.Builder().configure(LiquefiedServerConfig::new);
		CONFIG = pair.getLeft();
		CONFIG_SPEC = pair.getRight();
	}

	public final ModConfigSpec.EnumValue<SubvoxelsPerVoxel> subvoxelsPerVoxel;

	private LiquefiedServerConfig(ModConfigSpec.Builder builder) {
		builder.comment("Subvoxel config").push("subvoxel");
		subvoxelsPerVoxel = builder.comment("The number of subvoxels per block length, higher numbers increase performance cost but result in more detailed simulation. NOTE: Changing this after world creation will break subvoxel data.").translation(Liquefied.MODID + ".configuration.subvoxel.subvoxels_per_block").worldRestart().defineEnum("subvoxels_per_block", SubvoxelsPerVoxel.SUBVOXELS_4);
		builder.pop();
	}

	private static void onConfigEvent(ModConfigEvent event) {
		if (event.getConfig().getSpec() != CONFIG_SPEC) {
			return;
		}
		VerticalSubvoxelChunk.updateFromConfig();
	}

	@SubscribeEvent
	public static void onConfigLoading(ModConfigEvent.Loading event) {
		onConfigEvent(event);
	}

	@SubscribeEvent
	public static void onConfigReloading(ModConfigEvent.Reloading event) {
		onConfigEvent(event);
	}
}
