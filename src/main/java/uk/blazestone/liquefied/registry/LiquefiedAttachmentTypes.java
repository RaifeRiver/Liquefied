package uk.blazestone.liquefied.registry;

import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import uk.blazestone.liquefied.Liquefied;
import uk.blazestone.liquefied.subvoxel.SubvoxelChunk;

import java.util.function.Supplier;

public class LiquefiedAttachmentTypes {
	public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, Liquefied.MODID);

	public static final Supplier<AttachmentType<SubvoxelChunk>> SUBVOXEL_CHUNK_ATTACHMENT_TYPE = ATTACHMENT_TYPES.register("subvoxel", () -> AttachmentType.builder((holder) -> (SubvoxelChunk) null).serialize(SubvoxelChunk.CODEC).build());
}
