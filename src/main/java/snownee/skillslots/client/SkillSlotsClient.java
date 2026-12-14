package snownee.skillslots.client;

import java.util.Map;
import java.util.Objects;

import org.lwjgl.glfw.GLFW;

import com.google.common.base.Preconditions;
import com.google.common.collect.Maps;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.player.Player;
import snownee.skillslots.SkillSlots;
import snownee.skillslots.SkillSlotsCommonConfig;
import snownee.skillslots.SkillSlotsHandler;
import snownee.skillslots.client.gui.UseScreen;
import snownee.skillslots.network.COpenContainerPacket;
import snownee.skillslots.network.CStartUsingPacket;
import snownee.skillslots.skill.Skill;

public final class SkillSlotsClient {

	public static final KeyMapping.Category KEY_CATEGORY = KeyMapping.Category.register(SkillSlots.id("main"));
	public static final KeyMapping kbOpen = new KeyMapping("keybind.skillslots.open", GLFW.GLFW_KEY_R, KEY_CATEGORY);
	// TODO key bind hint in the UI
	public static final KeyMapping[] kbUses = new KeyMapping[SkillSlotsHandler.MAX_SLOTS];
	private static final Map<Class<? extends Skill>, SkillClientHandler<?>> CLIENT_HANDLERS = Maps.newIdentityHashMap();
	/**
	 * Whether each interrupting input was held down on the previous client tick.
	 */
	private static final boolean[] lastInputs = new boolean[7];

	static {
		for (int i = 0; i < kbUses.length; i++) {
			kbUses[i] = new KeyMapping("keybind.skillslots.use." + (i + 1), GLFW.GLFW_KEY_UNKNOWN, KEY_CATEGORY);
		}
	}

	public static void onKeyInput() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.screen != null || mc.player.isSpectator()) {
			return;
		}
		SkillSlotsHandler handler = SkillSlotsHandler.of(mc.player);
		while (kbOpen.consumeClick()) {
			if (SkillSlotsCommonConfig.playerCustomizable && mc.player.isShiftKeyDown()) {
				COpenContainerPacket.send();
			} else {
				mc.setScreen(new UseScreen());
			}
		}
		for (int i = 0; i < handler.getContainerSize(); i++) {
			while (kbUses[i].consumeClick()) {
				if (handler.canUseSlot(i)) {
					handler.startUsing(i);
					break;
				}
			}
		}
		tickUsing(mc, handler);
	}

	/**
	 * Cancels a skill with a use duration as soon as the player gives another input, so skills cannot be
	 * used while walking, jumping or clicking. Only inputs pressed after the use started count, otherwise
	 * a skill triggered while already moving would be cancelled immediately. Does nothing unless
	 * {@link SkillSlotsCommonConfig#interruptedOnInput} is enabled.
	 */
	private static void tickUsing(Minecraft mc, SkillSlotsHandler handler) {
		Options options = mc.options;
		boolean[] inputs = {
				options.keyUp.isDown(),
				options.keyDown.isDown(),
				options.keyLeft.isDown(),
				options.keyRight.isDown(),
				options.keyJump.isDown(),
				options.keyAttack.isDown(),
				options.keyUse.isDown()};
		// The use starts on this event, so its own tick is skipped to not cancel it with an input that
		// happened before the player could even see it
		if (SkillSlotsCommonConfig.interruptedOnInput && handler.useIndex != -1 && handler.useTick > 0) {
			for (int i = 0; i < inputs.length; i++) {
				if (inputs[i] && !lastInputs[i]) {
					requestAbort();
					break;
				}
			}
		}
		System.arraycopy(inputs, 0, lastInputs, 0, inputs.length);
	}

	/**
	 * Asks the server to cancel the current use. It answers with an abort packet, which cancels the use
	 * locally too, so the client never changes the use state on its own and both sides always agree.
	 */
	public static void requestAbort() {
		Player player = Objects.requireNonNull(Minecraft.getInstance().player);
		SkillSlotsHandler handler = SkillSlotsHandler.of(player);
		CStartUsingPacket.sendAbort(handler.useIndex);
	}

	public static void playSound(SoundEvent soundEvent) {
		playSound(soundEvent, 1);
	}

	public static void playSound(SoundEvent soundEvent, float vol) {
		Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(soundEvent, vol));
	}

	public static <T extends Skill> SkillClientHandler<T> getClientHandler(T skill) {
		Preconditions.checkArgument(!skill.isEmpty(), "Skill is empty");
		SkillClientHandler<T> handler = (SkillClientHandler<T>) CLIENT_HANDLERS.get(skill.getClass());
		return Preconditions.checkNotNull(handler, "No client handler for %s", skill.getClass());
	}

	public static <T extends Skill> void registerClientHandler(Class<T> skill, SkillClientHandler<T> handler) {
		CLIENT_HANDLERS.put(skill, handler);
	}

	public static Identifier keyCategoryId() {
		return KEY_CATEGORY.id();
	}

}
