package snownee.skillslots.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.state.gui.GuiRenderState;

/**
 * The extractor only appends the vanilla shapes of the render state, so the mod needs the state itself to be
 * able to submit its own geometry (the diamonds of the skill dial).
 */
@Mixin(GuiGraphicsExtractor.class)
public interface GuiGraphicsExtractorAccess {
	@Accessor("guiRenderState")
	GuiRenderState skillslots$getGuiRenderState();
}
