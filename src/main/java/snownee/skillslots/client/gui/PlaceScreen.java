package snownee.skillslots.client.gui;

import java.util.Objects;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import snownee.skillslots.SkillSlots;
import snownee.skillslots.SkillSlotsCommonConfig;
import snownee.skillslots.SkillSlotsHandler;
import snownee.skillslots.menu.PlaceLayout;
import snownee.skillslots.menu.PlaceMenu;
import snownee.skillslots.skill.Skill;

public class PlaceScreen extends AbstractContainerScreen<PlaceMenu> {
	private static final Identifier BACKGROUND = SkillSlots.id("textures/gui/place_inventory.png");
	private static final Identifier SLOT = SkillSlots.id("textures/gui/place_slot.png");
	/**
	 * Brightness of a diamond border while its slot is not hovered.
	 */
	private static final float IDLE_BORDER_BRIGHTNESS = .35F;

	private final SkillDial dial = new SkillDial();
	private SkillSlotsHandler handler;

	public PlaceScreen(PlaceMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, PlaceLayout.IMAGE_WIDTH, PlaceLayout.IMAGE_HEIGHT);
	}

	@Override
	protected void init() {
		super.init();
		Objects.requireNonNull(minecraft);
		Objects.requireNonNull(minecraft.player);
		handler = SkillSlotsHandler.of(minecraft.player);
	}

	/**
	 * Draws the background layer of this container (behind the items).
	 */
	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float pTicks) {
		super.extractBackground(graphics, mouseX, mouseY, pTicks);

		int left = leftPos;
		int top = topPos;
		blit(graphics, BACKGROUND, left, top + PlaceLayout.DIAL_AREA_HEIGHT, PlaceLayout.IMAGE_WIDTH, PlaceLayout.INVENTORY_HEIGHT);

		int hovered = hoveredSlotIndex(mouseX, mouseY);
		if (hovered != -1 && handler.skills.get(hovered).isEmpty()) {
			hovered = -1;
		}
		dial.tick(pTicks, hovered);

		int count = SkillSlotsCommonConfig.maxSlots;
		int slots = menu.getSlots();
		float centerX = left + PlaceLayout.DIAL_CENTER_X;
		float centerY = top + PlaceLayout.dialCenterY(count);
		float radius = PlaceLayout.DIAL_RADIUS;
		float scale = PlaceLayout.DIAL_SCALE;
		for (int i = 0; i < count; i++) {
			Skill skill = handler.skills.get(i);
			boolean hover = hovered == i;
			float x = SkillDial.centerX(i, count, centerX, radius);
			float y = SkillDial.centerY(i, count, centerY, radius);
			float halfSize = dial.renderBody(graphics, i, x, y, scale, 1F, hover, false, IDLE_BORDER_BRIGHTNESS, skill.color);
			if (i < slots) {
				Slot slot = menu.slots.get(i);
				blit(graphics, SLOT, left + slot.x - 1, top + slot.y - 1, PlaceLayout.SLOT_SIZE, PlaceLayout.SLOT_SIZE);
			}
			dial.renderShadow(graphics, x, y, halfSize, scale, 1F, hover);
		}
	}

	/**
	 * The textures are not 256x256 atlases, so their size has to be passed explicitly.
	 */
	private static void blit(GuiGraphicsExtractor graphics, Identifier texture, int x, int y, int width, int height) {
		graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0.0F, 0.0F, width, height, width, height);
	}

	/**
	 * The dial replaces the title and the inventory label, so this screen draws no text of its own.
	 */
	@Override
	protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
	}

	private int hoveredSlotIndex(int mouseX, int mouseY) {
		int count = menu.getSlots();
		for (int i = 0; i < count; i++) {
			Slot slot = menu.slots.get(i);
			if (isHovering(slot.x, slot.y, 16, 16, mouseX, mouseY)) {
				return i;
			}
		}
		return -1;
	}
}
