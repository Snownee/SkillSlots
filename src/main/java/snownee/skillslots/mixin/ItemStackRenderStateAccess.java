package snownee.skillslots.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.client.renderer.item.ItemStackRenderState;

/**
 * The tint colors of an item are resolved into its render state and are not readable from the public API. The
 * dial colors its diamonds with the tint of the skill item, which used to come from item color providers.
 */
@Mixin(ItemStackRenderState.class)
public interface ItemStackRenderStateAccess {
	@Accessor("layers")
	ItemStackRenderState.LayerRenderState[] skillslots$getLayers();

	@Accessor("activeLayerCount")
	int skillslots$getActiveLayerCount();
}
