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
	/**
	 * The shadow is made of a short contact layer and a wide, faint ambient layer, so that it reads as a soft
	 * drop shadow instead of a thick outline.
	 */
	private static final float SHADOW_CONTACT = 2.5F;
	private static final float SHADOW_CONTACT_HOVER = 3F;
	private static final float SHADOW_AMBIENT = 9F;
	private static final float SHADOW_AMBIENT_HOVER = 10F;
	private static final int SHADOW_CORNER_SEGMENTS = 6;
	private static final float INV_SQRT_2 = 1F / Mth.sqrt(2F);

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
	 * Draws the shadow of a diamond as a contact layer and a wider ambient layer. The outer edges of both layers
	 * are rounded off at the four corners, so the shadow fades out smoothly there. Must be called after everything
	 * that could overlap the shadow of this diamond.
	 */
	public void renderShadow(GuiGraphicsExtractor graphics, float centerX, float centerY, float halfSize, float scale, float openTick, boolean hover) {
		float border = halfSize + BORDER * scale;
		QuadBatch quads = new QuadBatch(graphics);
		addShadowLayer(quads, centerX, centerY, border, (hover ? SHADOW_CONTACT_HOVER : SHADOW_CONTACT) * scale, (hover ? .13F : .11F) * openTick);
		addShadowLayer(quads, centerX, centerY, border, (hover ? SHADOW_AMBIENT_HOVER : SHADOW_AMBIENT) * scale, (hover ? .11F : .09F) * openTick);
		quads.submit(graphics);
	}

	/**
	 * Draws one layer of the shadow, fading from the border of the diamond to the outside of the layer.
	 */
	private static void addShadowLayer(QuadBatch quads, float centerX, float centerY, float border, float spread, float alpha) {
		float c = .1F;
		int inner = QuadBatch.color(c, c, c, alpha);
		int outer = QuadBatch.color(c, c, c, 0);
		float d = INV_SQRT_2;
		addShadowSide(quads, centerX, centerY - border, centerX + border, centerY, d, -d, spread, inner, outer);
		addShadowSide(quads, centerX + border, centerY, centerX, centerY + border, d, d, spread, inner, outer);
		addShadowSide(quads, centerX, centerY + border, centerX - border, centerY, -d, d, spread, inner, outer);
		addShadowSide(quads, centerX - border, centerY, centerX, centerY - border, -d, -d, spread, inner, outer);

		addShadowCorner(quads, centerX, centerY - border, -d, -d, d, -d, spread, inner, outer);
		addShadowCorner(quads, centerX + border, centerY, d, -d, d, d, spread, inner, outer);
		addShadowCorner(quads, centerX, centerY + border, d, d, -d, d, spread, inner, outer);
		addShadowCorner(quads, centerX - border, centerY, -d, d, -d, -d, spread, inner, outer);
	}

	/**
	 * Draws the part of the shadow next to one side of the diamond, fading from the inner edge to the outer one.
	 */
	private static void addShadowSide(QuadBatch quads, float x0, float y0, float x1, float y1, float normalX, float normalY, float spread, int inner, int outer) {
		quads.vertex(x0, y0, inner);
		quads.vertex(x1, y1, inner);
		quads.vertex(x1 + normalX * spread, y1 + normalY * spread, outer);
		quads.vertex(x0 + normalX * spread, y0 + normalY * spread, outer);
	}

	/**
	 * Draws the part of the shadow around one vertex of the diamond as a fan, so the outer edge forms a quarter
	 * circle instead of a sharp point.
	 */
	private static void addShadowCorner(QuadBatch quads, float centerX, float centerY, float normalX, float normalY, float nextNormalX, float nextNormalY, float spread, int inner, int outer) {
		float x0 = centerX + normalX * spread;
		float y0 = centerY + normalY * spread;
		for (int i = 1; i <= SHADOW_CORNER_SEGMENTS; i++) {
			float angle = Mth.HALF_PI * i / SHADOW_CORNER_SEGMENTS;
			float cos = Mth.cos(angle);
			float sin = Mth.sin(angle);
			float x1 = centerX + (normalX * cos + nextNormalX * sin) * spread;
			float y1 = centerY + (normalY * cos + nextNormalY * sin) * spread;
			// The winding has to match the side quads, or back-face culling drops the whole fan.
			quads.vertex(centerX, centerY, inner);
			quads.vertex(x1, y1, outer);
			quads.vertex(x0, y0, outer);
			quads.vertex(x0, y0, outer);
			x0 = x1;
			y0 = y1;
		}
	}
}
