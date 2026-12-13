package snownee.skillslots.menu;

/**
 * Pixel layout of the place screen. All coordinates are relative to the top left corner of the screen image.
 */
public final class PlaceLayout {
	public static final int IMAGE_WIDTH = 176;
	public static final int IMAGE_HEIGHT = 224;
	public static final int INVENTORY_HEIGHT = 91;
	public static final int DIAL_AREA_HEIGHT = IMAGE_HEIGHT - INVENTORY_HEIGHT;
	public static final int DIAL_CENTER_X = IMAGE_WIDTH / 2;
	public static final int DIAL_CENTER_Y = DIAL_AREA_HEIGHT / 2;
	public static final float DIAL_SCALE = .6F;
	public static final float DIAL_RADIUS = DialLayout.RADIUS * DIAL_SCALE;

	public static final int SLOT_SIZE = 18;
	public static final int SLOT_INSET = 8;
	public static final int INVENTORY_X = 8;
	public static final int INVENTORY_Y = 142;
	public static final int INVENTORY_ROW_HEIGHT = 18;
	public static final int INVENTORY_HOTBAR_Y = INVENTORY_Y + 3 * INVENTORY_ROW_HEIGHT + 4;

	private PlaceLayout() {
	}

	/**
	 * The dial is not vertically symmetric: when it has a diamond above the center but none below it, the
	 * whole dial is pushed down by half a radius, so that its bounding box stays centered in the dial area.
	 */
	public static int dialOffsetY(int count) {
		boolean up = false;
		boolean down = false;
		for (int i = 0; i < count; i++) {
			int direction = DialLayout.directionY(i, count);
			up |= direction < 0;
			down |= direction > 0;
		}
		return up && !down ? Math.round(DIAL_RADIUS * .5F) : 0;
	}

	public static int dialCenterY(int count) {
		return DIAL_CENTER_Y + dialOffsetY(count);
	}

	public static int dialX(int index, int count) {
		return DIAL_CENTER_X + Math.round(DialLayout.directionX(index, count) * DIAL_RADIUS) - SLOT_INSET;
	}

	public static int dialY(int index, int count) {
		return dialCenterY(count) + Math.round(DialLayout.directionY(index, count) * DIAL_RADIUS) - SLOT_INSET;
	}

	public static int inventoryX(int column) {
		return INVENTORY_X + column * INVENTORY_ROW_HEIGHT;
	}

	public static int inventoryY(int row) {
		return INVENTORY_Y + row * INVENTORY_ROW_HEIGHT;
	}
}
