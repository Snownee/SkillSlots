package snownee.skillslots.client.gui;

import java.util.Objects;

import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import snownee.skillslots.SkillSlots;
import snownee.skillslots.SkillSlotsCommonConfig;
import snownee.skillslots.SkillSlotsHandler;
import snownee.skillslots.menu.PlaceLayout;
import snownee.skillslots.menu.PlaceMenu;
import snownee.skillslots.skill.Skill;

public class PlaceScreen extends AbstractContainerScreen<PlaceMenu> {
	private static final ResourceLocation BACKGROUND = SkillSlots.id("textures/gui/place_inventory.png");
	private static final ResourceLocation SLOT = SkillSlots.id("textures/gui/place_slot.png");
	/**
	 * Brightness of a diamond border while its slot is not hovered.
	 */
	private static final float IDLE_BORDER_BRIGHTNESS = .35F;

	private final SkillDial dial = new SkillDial();
	private SkillSlotsHandler handler;

	public PlaceScreen(PlaceMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title);
		this.imageWidth = PlaceLayout.IMAGE_WIDTH;
		this.imageHeight = PlaceLayout.IMAGE_HEIGHT;
	}

	@Override
	protected void init() {
		super.init();
		Objects.requireNonNull(minecraft);
		Objects.requireNonNull(minecraft.player);
		handler = SkillSlotsHandler.of(minecraft.player);
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float pTicks) {
		super.render(graphics, mouseX, mouseY, pTicks);
		renderTooltip(graphics, mouseX, mouseY);
	}

	/**
	 * Draws the background layer of this container (behind the items).
	 */
	@Override
	protected void renderBg(GuiGraphics graphics, float pTicks, int mouseX, int mouseY) {
		int left = (width - imageWidth) / 2;
		int top = (height - imageHeight) / 2;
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
		RenderSystem.disableBlend();
	}

	/**
	 * The textures are not 256x256 atlases, so their size has to be passed explicitly.
	 */
	private static void blit(GuiGraphics graphics, ResourceLocation texture, int x, int y, int width, int height) {
		graphics.blit(texture, x, y, width, height, 0, 0, width, height, width, height);
	}

	/**
	 * The dial replaces the title and the inventory label, so this screen draws no text of its own.
	 */
	@Override
	protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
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
