package snownee.skillslots.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import com.mojang.blaze3d.platform.NativeImage;

import net.minecraft.client.renderer.texture.SpriteContents;

/**
 * The pixels of a sprite are not readable from the public API anymore. The dial colors its diamonds with the
 * average color of the skill item texture when the item model does not tint it.
 */
@Mixin(SpriteContents.class)
public interface SpriteContentsAccess {
	@Accessor("originalImage")
	NativeImage skillslots$getOriginalImage();
}
