package snownee.skillslots.skill;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import snownee.skillslots.SkillSlotsHandler;
import snownee.skillslots.SkillSlotsModule;

public abstract class Skill {
	public static final Skill EMPTY = new Skill(ItemStack.EMPTY) {
	};
	/**
	 * Skills that take at most this many ticks to use play the short default use sound.
	 */
	private static final int SHORT_USE_DURATION = 20;
	public final ItemStack item;
	public float progress;
	public float speed = 1;
	public int color = 0xCCCCCC;

	public Skill(ItemStack item) {
		this.item = item.copy();
	}

	/**
	 * Only modify skill.item's data here. Or refresh skills in the handler yourself.
	 */
	public void finishUsing(Player player, int slot) {
	}

	public void startUsing(Player player, int slot) {
	}

	public void abortUsing(Player player, int slot) {
	}

	public final Component getDisplayName() {
		if (item.isEmpty()) {
			return Component.empty();
		}
		if (item.get(DataComponents.CUSTOM_NAME) != null) {
			return item.getHoverName();
		}
		return getDisplayNameInternal();
	}

	protected Component getDisplayNameInternal() {
		PotionContents contents = item.get(DataComponents.POTION_CONTENTS);
		if (contents != null) {
			List<MobEffectInstance> effects = new ArrayList<>();
			contents.getAllEffects().forEach(effects::add);
			if (effects.size() == 1) {
				return effects.get(0).getEffect().value().getDisplayName();
			}
		}
		return item.getHoverName();
	}

	public Component getActionDescription() {
		return getDisplayName();
	}

	public final boolean isEmpty() {
		return this == EMPTY;
	}

	public int getUseDuration() {
		return item.getUseDuration(null);
	}

	public boolean canBeToggled() {
		return false;
	}

	public void onToggled(Player player, SkillSlotsHandler handler, int slot) {
	}

	public int getChargeDuration(Player player) {
		return 0;
	}

	public boolean canUse(Player player) {
		return progress >= getChargeDuration(player);
	}

	public float getChargeSpeed(Player player) {
		return speed;
	}

	public boolean isConflicting(Skill that) {
		return false;
	}

	@Nullable
	public Holder<SoundEvent> getChargeCompleteSound() {
		return BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SkillSlotsModule.POTION_CHARGE_COMPLETE_SOUND.get());
	}

	/**
	 * Sound played when the skill starts being used. Skills without a use duration are silent, the others
	 * use the short sound up to {@link #SHORT_USE_DURATION} ticks and the long one above it. Return
	 * {@code null} to mute it.
	 */
	@Nullable
	public Holder<SoundEvent> getUseSound() {
		int duration = getUseDuration();
		if (duration == 0) {
			return null;
		}
		SoundEvent sound = duration > SHORT_USE_DURATION ? SkillSlotsModule.USE_LONG_SOUND.get() : SkillSlotsModule.USE_SHORT_SOUND.get();
		return BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound);
	}
}
