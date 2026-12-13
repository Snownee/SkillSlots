package snownee.skillslots.menu;

/**
 * Direction of every diamond of the skill dial, shared by the use screen and the place screen.
 * <p>
 * The index order matches the drawing order of the use screen: 0 is left, 1 is top, 2 is right and 3 is bottom.
 */
public final class DialLayout {
	/**
	 * Distance between the dial center and the center of a diamond, at full size.
	 */
	public static final float RADIUS = 60F;

	private DialLayout() {
	}

	public static int directionX(int index, int count) {
		return switch (count) {
			case 1 -> 0;
			case 2 -> index == 0 ? -1 : 1;
			default -> switch (index) {
				case 0 -> -1;
				case 2 -> 1;
				default -> 0;
			};
		};
	}

	public static int directionY(int index, int count) {
		if (count < 3) {
			return 0;
		}
		return switch (index) {
			case 1 -> -1;
			case 3 -> 1;
			default -> 0;
		};
	}
}
