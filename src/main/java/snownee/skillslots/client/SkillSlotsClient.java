package snownee.skillslots.client;

import java.util.Map;
import java.util.function.BiConsumer;

import org.lwjgl.glfw.GLFW;

import com.google.common.base.Preconditions;
import com.google.common.collect.Maps;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.FastColor.ARGB32;
import net.minecraft.world.level.ItemLike;
import snownee.skillslots.SkillSlotsCommonConfig;
import snownee.skillslots.SkillSlotsHandler;
import snownee.skillslots.SkillSlotsModule;
import snownee.skillslots.client.gui.UseScreen;
import snownee.skillslots.item.UnlockSlotItem;
import snownee.skillslots.network.COpenContainerPacket;
import snownee.skillslots.skill.Skill;

public final class SkillSlotsClient {

	public static final KeyMapping kbOpen = new KeyMapping("keybind.skillslots.open", GLFW.GLFW_KEY_R, "gui.skillslots.keygroup");
	// TODO key bind hint in the UI
	public static final KeyMapping[] kbUses = new KeyMapping[SkillSlotsHandler.MAX_SLOTS];
	private static final Map<Class<? extends Skill>, SkillClientHandler<?>> CLIENT_HANDLERS = Maps.newIdentityHashMap();

	static {
		for (int i = 0; i < kbUses.length; i++) {
			kbUses[i] = new KeyMapping("keybind.skillslots.use." + (i + 1), GLFW.GLFW_KEY_UNKNOWN, "gui.skillslots.keygroup");
		}
	}

	public static void registerItemColors(BiConsumer<ItemColor, ItemLike> consumer) {
		consumer.accept((stack, i) -> {
			if (i == 1) {
				int tier = UnlockSlotItem.getTier(stack);
				// 1.21.1 renders item tint colors with their alpha channel, so these must stay opaque
				return switch (tier) {
					default -> ARGB32.opaque(0xFF5555);
					case 1 -> ARGB32.opaque(0xFFFFFF);
					case 2 -> ARGB32.opaque(0xFFFF55);
					case 3 -> ARGB32.opaque(0x55FFFF);
					case 4 -> ARGB32.opaque(0xFF55FF);
				};
			}
			return -1;
		}, SkillSlotsModule.UNLOCK_SLOT.get());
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
	}

	public static void playSound(SoundEvent soundEvent) {
		playSound(soundEvent, 1);
	}

	public static void playSound(SoundEvent soundEvent, float vol) {
		Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(soundEvent, vol));
	}

	public static <T extends Skill> SkillClientHandler<T> getClientHandler(T skill) {
		Preconditions.checkArgument(!skill.isEmpty(), "Skill is empty");
		return (SkillClientHandler<T>) CLIENT_HANDLERS.get(skill.getClass());
	}

	public static <T extends Skill> void registerClientHandler(Class<T> skill, SkillClientHandler<T> handler) {
		CLIENT_HANDLERS.put(skill, handler);
	}

}
