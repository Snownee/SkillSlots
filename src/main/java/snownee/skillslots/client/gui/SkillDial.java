package snownee.skillslots.client.gui;

import org.joml.Matrix4f;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import snownee.skillslots.SkillSlotsHandler;
import snownee.skillslots.menu.DialLayout;

/**
 * Diamond layout, hover detection and rendering of the skill dial, shared by the use screen and the place screen.
 */
public final class SkillDial {
	private static final float HALF_SIZE = 40F;
	private static final float HOVER_HALF_SIZE = 5F;
	private static final float HOVER_RANGE = 10F;
	private static final float BORDER = 3F;
	/**
	 * Fraction of the border brightness lost from the top vertex of a diamond to its bottom one.
	 */
	private static final float BORDER_DARKNESS = .6F;
	private static final float SHADOW = 5F;
	private static final float SHADOW_HOVER = 6F;

	private final float[] scales = new float[SkillSlotsHandler.MAX_SLOTS];

	public float getScale(int index) {
		return scales[index];
	}

	public void setScale(int index, float value) {
		scales[index] = value;
	}

	public void tick(float pTicks, int hovered) {
		for (int i = 0; i < scales.length; i++) {
			scales[i] = Mth.clamp(scales[i] + (i == hovered ? pTicks : -pTicks) * .5F, 0, 1);
		}
	}

	public static float radius(float openTick, float scale) {
		return (35F + openTick * 25F) * scale;
	}

	public static float centerX(int index, int count, float centerX, float radius) {
		return centerX + DialLayout.directionX(index, count) * radius;
	}

	public static float centerY(int index, int count, float centerY, float radius) {
		return centerY + DialLayout.directionY(index, count) * radius;
	}

	/**
	 * @return the index of the hovered diamond within the first {@code limit} ones, or -1
	 */
	public static int hoverIndex(double mouseX, double mouseY, float centerX, float centerY, float radius, float scale, int count, int limit) {
		int hovered = -1;
		for (int i = 0; i < Math.min(count, limit); i++) {
			if (isHovered(i, mouseX, mouseY, centerX, centerY, radius, scale, count)) {
				hovered = i;
			}
		}
		return hovered;
	}

	public static boolean isHovered(int index, double mouseX, double mouseY, float centerX, float centerY, float radius, float scale, int count) {
		float x = centerX(index, count, centerX, radius);
		float y = centerY(index, count, centerY, radius);
		return Math.abs(mouseX - x) + Math.abs(mouseY - y) < (HALF_SIZE + HOVER_RANGE) * scale;
	}

	/**
	 * Draws the body and the border of a diamond.
	 *
	 * @param borderBrightness brightness of the border when the diamond is neither hovered nor emphasized
	 * @return the half size of the drawn diamond
	 */
	public float renderBody(GuiGraphics graphics, int index, float centerX, float centerY, float scale, float openTick, boolean hover, boolean emphasize, float borderBrightness, int color) {
		float amount = scales[index];
		float halfSize = (HALF_SIZE + amount * HOVER_HALF_SIZE) * scale;
		float r, g, b;
		if (hover) {
			float brightness = amount * .2F;
			r = Math.max(.1F, (color >> 16 & 255) / 255.0F * brightness);
			g = Math.max(.1F, (color >> 8 & 255) / 255.0F * brightness);
			b = Math.max(.1F, (color & 255) / 255.0F * brightness);
		} else {
			r = .1F;
			g = .1F;
			b = .1F;
		}

		Matrix4f matrix = graphics.pose().last().pose();
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.setShader(GameRenderer::getPositionColorShader);
		BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
		float a = .5F * openTick;
		buffer.addVertex(matrix, centerX - halfSize, centerY, 0.0F).setColor(r, g, b, a);
		buffer.addVertex(matrix, centerX, centerY + halfSize, 0.0F).setColor(r, g, b, a);
		buffer.addVertex(matrix, centerX + halfSize, centerY, 0.0F).setColor(r, g, b, a);
		buffer.addVertex(matrix, centerX, centerY - halfSize, 0.0F).setColor(r, g, b, a);

		a = .75F * openTick;
		if (hover || emphasize) {
			float brightness = hover ? amount : Math.max(amount, .75F);
			r = Math.max(.1F, (color >> 16 & 255) / 255.0F * brightness);
			g = Math.max(.1F, (color >> 8 & 255) / 255.0F * brightness);
			b = Math.max(.1F, (color & 255) / 255.0F * brightness);
		} else {
			r = g = b = borderBrightness;
		}

		float border = halfSize + BORDER * scale;
		float topY = centerY - halfSize;
		float span = halfSize * 2F;
		addBorderVertex(buffer, matrix, centerX, centerY - halfSize, topY, span, r, g, b, a);
		addBorderVertex(buffer, matrix, centerX + halfSize, centerY, topY, span, r, g, b, a);
		addBorderVertex(buffer, matrix, centerX + border, centerY, topY, span, r, g, b, a);
		addBorderVertex(buffer, matrix, centerX, centerY - border, topY, span, r, g, b, a);

		addBorderVertex(buffer, matrix, centerX, centerY + border, topY, span, r, g, b, a);
		addBorderVertex(buffer, matrix, centerX + border, centerY, topY, span, r, g, b, a);
		addBorderVertex(buffer, matrix, centerX + halfSize, centerY, topY, span, r, g, b, a);
		addBorderVertex(buffer, matrix, centerX, centerY + halfSize, topY, span, r, g, b, a);

		addBorderVertex(buffer, matrix, centerX, centerY + halfSize, topY, span, r, g, b, a);
		addBorderVertex(buffer, matrix, centerX - halfSize, centerY, topY, span, r, g, b, a);
		addBorderVertex(buffer, matrix, centerX - border, centerY, topY, span, r, g, b, a);
		addBorderVertex(buffer, matrix, centerX, centerY + border, topY, span, r, g, b, a);

		addBorderVertex(buffer, matrix, centerX, centerY - border, topY, span, r, g, b, a);
		addBorderVertex(buffer, matrix, centerX - border, centerY, topY, span, r, g, b, a);
		addBorderVertex(buffer, matrix, centerX - halfSize, centerY, topY, span, r, g, b, a);
		addBorderVertex(buffer, matrix, centerX, centerY - halfSize, topY, span, r, g, b, a);
		BufferUploader.drawWithShader(buffer.buildOrThrow());
		return halfSize;
	}

	/**
	 * Draws a border vertex, darkening it by its vertical position so the border fades from the top of the diamond
	 * to its bottom.
	 */
	private static void addBorderVertex(BufferBuilder buffer, Matrix4f matrix, float x, float y, float topY, float span, float r, float g, float b, float a) {
		float factor = 1F - BORDER_DARKNESS * Mth.clamp((y - topY) / span, 0F, 1F);
		buffer.addVertex(matrix, x, y, 0.0F).setColor(r * factor, g * factor, b * factor, a);
	}

	/**
	 * Draws the shadow of a diamond. Must be called after everything that could overlap the shadow of this diamond.
	 */
	public void renderShadow(GuiGraphics graphics, float centerX, float centerY, float halfSize, float scale, float openTick, boolean hover) {
		float border = halfSize + BORDER * scale;
		float shadow = border + (hover ? SHADOW_HOVER : SHADOW) * scale;
		float a = (hover ? .3F : .2F) * openTick;
		float c = .1F;

		Matrix4f matrix = graphics.pose().last().pose();
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.setShader(GameRenderer::getPositionColorShader);
		BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
		buffer.addVertex(matrix, centerX, centerY - border, 0.0F).setColor(c, c, c, a);
		buffer.addVertex(matrix, centerX + border, centerY, 0.0F).setColor(c, c, c, a);
		buffer.addVertex(matrix, centerX + shadow, centerY, 0.0F).setColor(c, c, c, 0);
		buffer.addVertex(matrix, centerX, centerY - shadow, 0.0F).setColor(c, c, c, 0);

		buffer.addVertex(matrix, centerX, centerY + shadow, 0.0F).setColor(c, c, c, 0);
		buffer.addVertex(matrix, centerX + shadow, centerY, 0.0F).setColor(c, c, c, 0);
		buffer.addVertex(matrix, centerX + border, centerY, 0.0F).setColor(c, c, c, a);
		buffer.addVertex(matrix, centerX, centerY + border, 0.0F).setColor(c, c, c, a);

		buffer.addVertex(matrix, centerX, centerY + border, 0.0F).setColor(c, c, c, a);
		buffer.addVertex(matrix, centerX - border, centerY, 0.0F).setColor(c, c, c, a);
		buffer.addVertex(matrix, centerX - shadow, centerY, 0.0F).setColor(c, c, c, 0);
		buffer.addVertex(matrix, centerX, centerY + shadow, 0.0F).setColor(c, c, c, 0);

		buffer.addVertex(matrix, centerX, centerY - shadow, 0.0F).setColor(c, c, c, 0);
		buffer.addVertex(matrix, centerX - shadow, centerY, 0.0F).setColor(c, c, c, 0);
		buffer.addVertex(matrix, centerX - border, centerY, 0.0F).setColor(c, c, c, a);
		buffer.addVertex(matrix, centerX, centerY - border, 0.0F).setColor(c, c, c, a);
		BufferUploader.drawWithShader(buffer.buildOrThrow());
	}
}
