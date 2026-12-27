package uk.blazestone.liquified.registry;

import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import uk.blazestone.liquified.Liquified;
import uk.blazestone.liquified.block.BeakerBlock;

@SuppressWarnings("unused")
public class LiquifiedBlocks {
	public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Liquified.MODID);

	public static final DeferredBlock<Block> BEAKER_BLOCK = BLOCKS.registerBlock("beaker", BeakerBlock::new, Block.Properties.of().noOcclusion());
}
