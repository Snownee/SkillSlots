package snownee.skillslots.client.gui;

import java.util.Arrays;

import org.joml.Matrix3x2f;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;
import snownee.skillslots.mixin.GuiGraphicsExtractorAccess;

/**
 * Collects colored quads in screen space and submits them as a single render state element when done.
 */
final class QuadBatch {
	private final Matrix3x2f pose;
	private float[] xs = new float[32];
	private float[] ys = new float[32];
	private int[] colors = new int[32];
	private int size;

	QuadBatch(GuiGraphicsExtractor graphics) {
		pose = new Matrix3x2f(graphics.pose());
	}

	/**
	 * Packs a color the same way the vertex format expects it, without clamping: the dial relies on values
	 * above one being clamped by the vertex format itself.
	 */
	static int color(float r, float g, float b, float a) {
		return Mth.floor(a * 255) << 24 | Mth.floor(r * 255) << 16 | Mth.floor(g * 255) << 8 | Mth.floor(b * 255);
	}

	void vertex(float x, float y, int color) {
		if (size == xs.length) {
			xs = Arrays.copyOf(xs, size * 2);
			ys = Arrays.copyOf(ys, size * 2);
			colors = Arrays.copyOf(colors, size * 2);
		}
		xs[size] = x;
		ys[size] = y;
		colors[size] = color;
		size++;
	}

	/**
	 * Adds a triangle as a degenerate quad, because the GUI pipeline only draws quads.
	 */
	void triangle(float x0, float y0, float x1, float y1, float x2, float y2, int color) {
		vertex(x0, y0, color);
		vertex(x1, y1, color);
		vertex(x2, y2, color);
		vertex(x2, y2, color);
	}

	/**
	 * Triangulates a fan of points, given as a flat array of x and y coordinates whose first point is the center.
	 */
	void fan(float[] points, int color) {
		int count = points.length / 2;
		for (int i = 1; i + 1 < count; i++) {
			triangle(
					points[0],
					points[1],
					points[i * 2],
					points[i * 2 + 1],
					points[i * 2 + 2],
					points[i * 2 + 3],
					color);
		}
	}

	void submit(GuiGraphicsExtractor graphics) {
		if (size == 0) {
			return;
		}
		ColoredQuadRenderState state = ColoredQuadRenderState.of(
				pose,
				Arrays.copyOf(xs, size),
				Arrays.copyOf(ys, size),
				Arrays.copyOf(colors, size));
		((GuiGraphicsExtractorAccess) (Object) graphics).skillslots$getGuiRenderState().addGuiElement(state);
	}
}
