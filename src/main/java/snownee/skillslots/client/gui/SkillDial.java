package snownee.skillslots.client.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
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
	public float renderBody(GuiGraphicsExtractor graphics, int index, float centerX, float centerY, float scale, float openTick, boolean hover, boolean emphasize, float borderBrightness, int color) {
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

		QuadBatch quads = new QuadBatch(graphics);
		float a = .5F * openTick;
		int bodyColor = QuadBatch.color(r, g, b, a);
		quads.vertex(centerX - halfSize, centerY, bodyColor);
		quads.vertex(centerX, centerY + halfSize, bodyColor);
		quads.vertex(centerX + halfSize, centerY, bodyColor);
		quads.vertex(centerX, centerY - halfSize, bodyColor);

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
		addBorder(quads, centerX, centerY - halfSize, centerX + halfSize, centerY, centerX + border, centerY, centerX, centerY - border, topY, span, r, g, b, a);
		addBorder(quads, centerX, centerY + border, centerX + border, centerY, centerX + halfSize, centerY, centerX, centerY + halfSize, topY, span, r, g, b, a);
		addBorder(quads, centerX, centerY + halfSize, centerX - halfSize, centerY, centerX - border, centerY, centerX, centerY + border, topY, span, r, g, b, a);
		addBorder(quads, centerX, centerY - border, centerX - border, centerY, centerX - halfSize, centerY, centerX, centerY - halfSize, topY, span, r, g, b, a);
		quads.submit(graphics);
		return halfSize;
	}

	/**
	 * Draws one quad of the border, darkening every vertex by its vertical position so the border fades from the
	 * top of the diamond to its bottom.
	 */
	private static void addBorder(QuadBatch quads, float x0, float y0, float x1, float y1, float x2, float y2, float x3, float y3, float topY, float span, float r, float g, float b, float a) {
		addBorderVertex(quads, x0, y0, topY, span, r, g, b, a);
		addBorderVertex(quads, x1, y1, topY, span, r, g, b, a);
		addBorderVertex(quads, x2, y2, topY, span, r, g, b, a);
		addBorderVertex(quads, x3, y3, topY, span, r, g, b, a);
	}

	private static void addBorderVertex(QuadBatch quads, float x, float y, float topY, float span, float r, float g, float b, float a) {
		float factor = 1F - BORDER_DARKNESS * Mth.clamp((y - topY) / span, 0F, 1F);
		quads.vertex(x, y, QuadBatch.color(r * factor, g * factor, b * factor, a));
	}

	/**
	 * Draws the shadow of a diamond. Must be called after everything that could overlap the shadow of this diamond.
	 */
	public void renderShadow(GuiGraphicsExtractor graphics, float centerX, float centerY, float halfSize, float scale, float openTick, boolean hover) {
		float border = halfSize + BORDER * scale;
		float shadow = border + (hover ? SHADOW_HOVER : SHADOW) * scale;
		float a = (hover ? .3F : .2F) * openTick;
		float c = .1F;
		int inner = QuadBatch.color(c, c, c, a);
		int outer = QuadBatch.color(c, c, c, 0);

		QuadBatch quads = new QuadBatch(graphics);
		quads.vertex(centerX, centerY - border, inner);
		quads.vertex(centerX + border, centerY, inner);
		quads.vertex(centerX + shadow, centerY, outer);
		quads.vertex(centerX, centerY - shadow, outer);

		quads.vertex(centerX, centerY + shadow, outer);
		quads.vertex(centerX + shadow, centerY, outer);
		quads.vertex(centerX + border, centerY, inner);
		quads.vertex(centerX, centerY + border, inner);

		quads.vertex(centerX, centerY + border, inner);
		quads.vertex(centerX - border, centerY, inner);
		quads.vertex(centerX - shadow, centerY, outer);
		quads.vertex(centerX, centerY + shadow, outer);

		quads.vertex(centerX, centerY - shadow, outer);
		quads.vertex(centerX - shadow, centerY, outer);
		quads.vertex(centerX - border, centerY, inner);
		quads.vertex(centerX, centerY - border, inner);
		quads.submit(graphics);
	}
}
