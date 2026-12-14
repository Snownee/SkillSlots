package snownee.skillslots.mixin.fabric;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import snownee.skillslots.client.gui.UseScreen;

@Mixin(Gui.class)
public class GuiMixin {
	@Inject(method = "extractCrosshair", at = @At("HEAD"), cancellable = true)
	private void skillslots$extractCrosshair(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.screen != null && mc.screen.getClass() == UseScreen.class) {
			ci.cancel();
		}
	}
}
