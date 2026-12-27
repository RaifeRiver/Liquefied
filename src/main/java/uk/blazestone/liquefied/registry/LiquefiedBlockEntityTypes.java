package uk.blazestone.liquefied.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredRegister;
import uk.blazestone.liquefied.Liquefied;
import uk.blazestone.liquefied.blockentity.BeakerBlockEntity;

import java.util.function.Supplier;

@SuppressWarnings("DataFlowIssue")
public class LiquefiedBlockEntityTypes {
	public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Liquefied.MODID);

	public static final Supplier<BlockEntityType<BeakerBlockEntity>> BEAKER_BLOCK_ENTITY_TYPE = BLOCK_ENTITY_TYPES.register("beaker", () -> BlockEntityType.Builder.of(BeakerBlockEntity::new, LiquefiedBlocks.BEAKER_BLOCK.get()).build(null));
}
