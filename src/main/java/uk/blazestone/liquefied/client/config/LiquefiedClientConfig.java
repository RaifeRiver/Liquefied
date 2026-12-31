package uk.blazestone.liquefied.client.config;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.commons.lang3.tuple.Pair;
import uk.blazestone.liquefied.Liquefied;
import uk.blazestone.liquefied.client.render.SubvoxelRenderer;

@EventBusSubscriber(modid = Liquefied.MODID)
public class LiquefiedClientConfig {
	public static final LiquefiedClientConfig CONFIG;
	public static final ModConfigSpec CONFIG_SPEC;

	static {
		Pair<LiquefiedClientConfig, ModConfigSpec> pair = new ModConfigSpec.Builder().configure(LiquefiedClientConfig::new);
		CONFIG = pair.getLeft();
		CONFIG_SPEC = pair.getRight();
	}

	public final ModConfigSpec.IntValue minRenderDepth;

	private LiquefiedClientConfig(ModConfigSpec.Builder builder) {
		builder.comment("Subvoxel render config").push("subvoxel_rendering");
		minRenderDepth = builder.comment("The minimum depth to render subvoxels at, lower values render fine details and have a better depth effect but have a higher performance cost. NOTE: this only affects voxels that have been merged in the SVO, voxels that are not merged sufficiently will be rendered in full quality.").translation(Liquefied.MODID + ".configuration.subvoxel_rendering.min_depth").defineInRange("min_depth", 1, 0, Integer.numberOfTrailingZeros(16 * 64));
		builder.pop();
	}

	private static void onConfigEvent(ModConfigEvent event) {
		if (event.getConfig().getSpec() != CONFIG_SPEC) {
			return;
		}
		SubvoxelRenderer.updateFromConfig();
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
