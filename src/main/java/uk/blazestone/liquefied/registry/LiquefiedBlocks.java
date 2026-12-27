package uk.blazestone.liquefied.registry;

import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import uk.blazestone.liquefied.Liquefied;
import uk.blazestone.liquefied.block.BeakerBlock;

@SuppressWarnings("unused")
public class LiquefiedBlocks {
	public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Liquefied.MODID);

	public static final DeferredBlock<Block> BEAKER_BLOCK = BLOCKS.registerBlock("beaker", BeakerBlock::new, Block.Properties.of().noOcclusion());
}
