package snownee.skillslots.client.gui;

import org.joml.Matrix3x2f;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.util.Mth;

/**
 * Colored quads in screen space, which is what the diamonds of the skill dial are made of. The vanilla
 * {@code GuiGraphicsExtractor} only offers axis aligned rectangles, so this submits the vertices directly.
 */
public record ColoredQuadRenderState(
		RenderPipeline pipeline,
		TextureSetup textureSetup,
		Matrix3x2f pose,
		float[] xs,
		float[] ys,
		int[] colors,
		@Nullable ScreenRectangle scissorArea,
		ScreenRectangle bounds) implements GuiElementRenderState {

	public static ColoredQuadRenderState of(Matrix3x2f pose, float[] xs, float[] ys, int[] colors) {
		ScreenRectangle bounds = bounds(xs, ys, pose);
		return new ColoredQuadRenderState(
				RenderPipelines.GUI,
				TextureSetup.noTexture(),
				pose,
				xs,
				ys,
				colors,
				null,
				bounds);
	}

	@Override
	public void buildVertices(VertexConsumer vertexConsumer) {
		for (int i = 0; i < xs.length; i++) {
			vertexConsumer.addVertexWith2DPose(pose, xs[i], ys[i]).setColor(colors[i]);
		}
	}

	private static ScreenRectangle bounds(float[] xs, float[] ys, Matrix3x2f pose) {
		float minX = Float.MAX_VALUE;
		float minY = Float.MAX_VALUE;
		float maxX = -Float.MAX_VALUE;
		float maxY = -Float.MAX_VALUE;
		for (int i = 0; i < xs.length; i++) {
			minX = Math.min(minX, xs[i]);
			minY = Math.min(minY, ys[i]);
			maxX = Math.max(maxX, xs[i]);
			maxY = Math.max(maxY, ys[i]);
		}
		return new ScreenRectangle(Mth.floor(minX), Mth.floor(minY), Mth.ceil(maxX) - Mth.floor(minX), Mth.ceil(maxY) - Mth.floor(minY))
				.transformMaxBounds(pose);
	}
}
