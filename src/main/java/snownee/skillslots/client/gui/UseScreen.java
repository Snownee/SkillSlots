package snownee.skillslots.client.gui;

import java.util.Objects;

import org.apache.commons.lang3.mutable.MutableInt;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.util.Mth;
import snownee.skillslots.SkillSlotsCommonConfig;
import snownee.skillslots.SkillSlotsHandler;
import snownee.skillslots.SkillSlotsModule;
import snownee.skillslots.client.SkillClientHandler;
import snownee.skillslots.client.SkillSlotsClient;
import snownee.skillslots.network.COpenContainerPacket;
import snownee.skillslots.skill.Skill;
import snownee.skillslots.util.ClientProxy;

public class UseScreen extends Screen {

	private static final Component TITLE = Component.translatable("gui.skillslots.use.title");
	private static final Component LOCK_ICON = Component.literal("🔒").withStyle(ChatFormatting.GRAY);
	/**
	 * The lock is drawn larger than the text, so its line is taller than the one of the name.
	 */
	private static final float LOCK_SCALE = 1.25F;

	private final SkillDial dial = new SkillDial();
	private final Component[] names = new Component[4];
	private SkillSlotsHandler handler;
	private boolean closing;
	private float openTick;
	private int clickIndex = -1;
	/**
	 * Whether this screen started the use that is being followed, so it closes again once the use ends.
	 */
	private boolean followUse;

	public UseScreen() {
		super(TITLE);
	}

	@Override
	protected void init() {
		Objects.requireNonNull(minecraft);
		Objects.requireNonNull(minecraft.player);
		handler = SkillSlotsHandler.of(minecraft.player);
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float pTicks) {
		if (handler == null) {
			return;
		}

		openTick += closing ? -pTicks * .4f : pTicks * .2f;
		if (closing && openTick <= 0) {
			Minecraft.getInstance().setScreen(null);
			return;
		}
		openTick = Mth.clamp(openTick, 0, 1);

		float xCenter = width / 2f;
		float yCenter = height / 2f;
		if (SkillSlotsCommonConfig.maxSlots == 3) {
			yCenter += 20;
		}

		if (!closing && followUse && handler.useIndex == -1) {
			onClose();
		}

		int oClickIndex = clickIndex;
		int count = SkillSlotsCommonConfig.maxSlots;
		float offset = SkillDial.radius(openTick, 1F);
		int hovered = -1;
		if (!closing && openTick == 1) {
			int usingIndex = handler.useIndex;
			if (usingIndex == -1) {
				hovered = SkillDial.hoverIndex(mouseX, mouseY, xCenter, yCenter, offset, 1F, count, handler.getContainerSize());
			} else if (usingIndex < handler.getContainerSize() && SkillDial.isHovered(usingIndex, mouseX, mouseY, xCenter, yCenter, offset, 1F, count)) {
				hovered = usingIndex;
			}
		}
		clickIndex = hovered;
		if (hovered != -1 && handler.skills.get(hovered).isEmpty()) {
			hovered = -1;
		}
		dial.tick(pTicks, hovered);
		for (int i = 0; i < count; i++) {
			drawButton(graphics, xCenter, yCenter, offset, count, i, hovered == i);
		}
		if (clickIndex < 0) {
			int range = count == 1 ? 60 : 120;
			boolean out = Math.abs(mouseX - xCenter) + Math.abs(mouseY - yCenter) > range;
			clickIndex = out ? -2 : -1;
		} else {
			Skill skill = handler.skills.get(clickIndex);
			if (skill.isEmpty() && clickIndex < handler.getContainerSize() && SkillSlotsCommonConfig.playerCustomizable) {
				Component tooltip = Component.translatable("tip.skillslots.emptySlot", SkillSlotsClient.kbOpen.getTranslatedKeyMessage());
				graphics.renderTooltip(font, tooltip, mouseX, mouseY);
			}
			if (!skill.isEmpty() && oClickIndex != clickIndex) {
				SkillSlotsClient.playSound(SkillSlotsModule.HOVER_SOUND.get());
			}
		}

		RenderSystem.disableBlend();

		super.render(graphics, mouseX, mouseY, pTicks);
	}

	@SuppressWarnings("null")
	private void drawButton(GuiGraphics graphics, float dialX, float dialY, float offset, int count, int index, boolean hover) {
		Skill skill = handler.skills.get(index);
		float xCenter = SkillDial.centerX(index, count, dialX, offset);
		float yCenter = SkillDial.centerY(index, count, dialY, offset);
		boolean using = handler.useIndex == index;
		boolean emphasize = handler.toggles.get(index) || using;

		float hd = dial.renderBody(graphics, index, xCenter, yCenter, 1F, openTick, hover, emphasize, .1F, skill.color);

		if (using) {
			PoseStack matrix = graphics.pose();
			BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR);
			int duration = skill.getUseDuration();
			float progress = duration <= 0 ? 1 : Math.min(1, (handler.useTick + partialTick()) / duration);
			float h = hd * (2 * progress - 1);
			float ia = openTick * .2f;
			buffer.addVertex(matrix.last().pose(), xCenter - hd + Math.abs(h), yCenter - h, 0.0F).setColor(1, 1, 1, ia);
			if (h > 0) {
				buffer.addVertex(matrix.last().pose(), xCenter - hd, yCenter, 0.0F).setColor(1, 1, 1, ia);
			}
			buffer.addVertex(matrix.last().pose(), xCenter, yCenter + hd, 0.0F).setColor(1, 1, 1, ia);
			if (h > 0) {
				buffer.addVertex(matrix.last().pose(), xCenter + hd, yCenter, 0.0F).setColor(1, 1, 1, ia);
			}
			buffer.addVertex(matrix.last().pose(), xCenter + hd - Math.abs(h), yCenter - h, 0.0F).setColor(1, 1, 1, ia);
			RenderSystem.enableBlend();
			RenderSystem.defaultBlendFunc();
			RenderSystem.setShader(GameRenderer::getPositionColorShader);
			BufferUploader.drawWithShader(buffer.buildOrThrow());
		}

		dial.renderShadow(graphics, xCenter, yCenter, hd, 1F, openTick, hover);

		refreshName(index);
		PoseStack matrix = graphics.pose();
		matrix.pushPose();
		int textAlpha = (int) (openTick * 255);
		int textColor = textAlpha << 24 | 0xffffff;

		Component name;
		if (hover) {
			name = skill.getActionDescription();
		} else {
			name = names[index];
		}
		Objects.requireNonNull(minecraft);
		Player player = Objects.requireNonNull(minecraft.player);
		SkillClientHandler<Skill> clientHandler = null;
		if (!skill.isEmpty()) {
			clientHandler = SkillSlotsClient.getClientHandler(skill);
		}
		if (clientHandler != null) {
			float progress = clientHandler.getDisplayChargeProgress(skill, player, partialTick());
			if (progress != 1) {
				float percent = 100 * progress;
				name = Component.literal((int) percent + "%");
			}
		}

		if (skill.isEmpty()) {
			boolean locked = index >= handler.getContainerSize();
			float nameScale = 0.75F;
			float nameY = yCenter - 3;
			if (locked) {
				// Center the lock and the name together on the diamond, as one block
				float lockHeight = font.lineHeight * LOCK_SCALE;
				float nameHeight = font.lineHeight * nameScale;
				float gap = 1F;
				float top = yCenter - (lockHeight + gap + nameHeight) / 2F;
				matrix.pushPose();
				matrix.translate(xCenter, top, 0);
				matrix.scale(LOCK_SCALE, LOCK_SCALE, LOCK_SCALE);
				graphics.drawCenteredString(font, LOCK_ICON, 0, 0, textColor);
				matrix.popPose();
				nameY = top + lockHeight + gap;
			}
			matrix.translate(xCenter, nameY, 0);
			matrix.scale(nameScale, nameScale, nameScale);
			graphics.drawCenteredString(font, name, 0, 0, textColor);
		} else {
			MutableInt textYOffset = new MutableInt(0);
			clientHandler.renderGUI(skill, graphics, xCenter, yCenter, dial.getScale(index), openTick, textColor, textYOffset);
			if (textYOffset.getValue() != Integer.MIN_VALUE) {
				matrix.translate(xCenter, yCenter + 10 + textYOffset.getValue(), 300);
				matrix.scale(0.75f, 0.75f, 0.75f);
				graphics.drawCenteredString(font, name, 0, 0, textColor);
			}
		}
		matrix.popPose();
	}

	private void refreshName(int i) {
		if (names[i] != null) {
			return;
		}
		Skill skill = handler.skills.get(i);
		if (skill.isEmpty()) {
			if (i < handler.getContainerSize()) {
				names[i] = Component.empty();
			} else {
				names[i] = Component.translatable("msg.skillslots.locked").withStyle(ChatFormatting.GRAY);
			}
		} else {
			names[i] = skill.getDisplayName();
		}
	}

	/**
	 * Screens are rendered with the real time delta instead of the partial tick, which is needed to smooth
	 * out the values that only change once per tick.
	 */
	private static float partialTick() {
		return Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
	}

	@Override
	public boolean mouseClicked(double p_mouseClicked_1_, double p_mouseClicked_3_, int p_mouseClicked_5_) {
		if (SkillSlotsCommonConfig.interruptedOnInput && !closing && handler.useIndex != -1) {
			// Any click cancels the use, except on the skill being used so a double click does not cancel it
			if (clickIndex != handler.useIndex) {
				SkillSlotsClient.requestAbort();
			}
			return true;
		}
		if (clickIndex == -2) { // click outside of main area
			onClose();
			return true;
		}
		if (closing || clickIndex == -1) {
			return false;
		}
		Skill skill = handler.skills.get(clickIndex);
		if (skill.isEmpty()) {
			if (SkillSlotsCommonConfig.playerCustomizable) {
				COpenContainerPacket.send();
			}
			return true;
		}
		startUse(clickIndex);
		return true;
	}

	@Override
	public boolean keyPressed(int key, int scanCode, int modifiers) {
		if (closing) {
			return false;
		}
		InputConstants.Key pressedKey = InputConstants.getKey(key, scanCode);
		if (SkillSlotsCommonConfig.interruptedOnInput && handler.useIndex != -1 && isMovementKey(pressedKey)) {
			SkillSlotsClient.requestAbort();
			return true;
		}
		if (followUse) {
			return false;
		}
		for (int i = 0; i < handler.getContainerSize(); i++) {
			if (ClientProxy.getBoundKeyOf(SkillSlotsClient.kbUses[i]).equals(pressedKey)) {
				startUse(i);
				return true;
			}
		}
		if (ClientProxy.getBoundKeyOf(SkillSlotsClient.kbOpen).equals(pressedKey)) {
			onClose();
			return true;
		}
		return super.keyPressed(key, scanCode, modifiers);
	}

	private boolean isMovementKey(InputConstants.Key pressedKey) {
		Objects.requireNonNull(minecraft);
		return ClientProxy.getBoundKeyOf(minecraft.options.keyUp).equals(pressedKey)
				|| ClientProxy.getBoundKeyOf(minecraft.options.keyDown).equals(pressedKey)
				|| ClientProxy.getBoundKeyOf(minecraft.options.keyLeft).equals(pressedKey)
				|| ClientProxy.getBoundKeyOf(minecraft.options.keyRight).equals(pressedKey)
				|| ClientProxy.getBoundKeyOf(minecraft.options.keyJump).equals(pressedKey);
	}

	private void startUse(int i) {
		if (!handler.canUseSlot(i)) {
			return;
		}
		clickIndex = i;
		dial.setScale(i, 1);
		handler.startUsing(clickIndex);
		followUse = handler.useIndex != -1;
		// Without input interruption the dial would keep the player from moving for the whole use, so it
		// closes right away and the skill finishes in the world
		if (!followUse || !SkillSlotsCommonConfig.interruptedOnInput) {
			onClose();
		}
	}

	@Override
	public void onClose() {
		closing = true;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float pTicks) {
		// Since 1.20.5 Screen#render draws the background first, which blurs the whole frame
		// (GameRenderer#processBlurEffect) and darkens it. This screen is an overlay on top of the
		// world, so keep the world crisp and untouched, like it was in 1.20.1.
	}

}
