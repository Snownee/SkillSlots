package snownee.skillslots.testmod.skill;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import snownee.skillslots.skill.Skill;

/**
 * Active test skill: charges up naturally, uses for a moment, then applies an effect and a cooldown.
 */
public final class TestSkill extends Skill {
	public static final int CHARGE_DURATION = 200;
	public static final int USE_DURATION = 20;
	public static final int COOLDOWN = 100;

	public TestSkill(ItemStack item) {
		super(item);
	}

	@Override
	public int getChargeDuration(Player player) {
		return CHARGE_DURATION;
	}

	@Override
	public int getUseDuration() {
		return USE_DURATION;
	}

	@Override
	public boolean canUse(Player player) {
		return !player.getCooldowns().isOnCooldown(item.getItem()) && super.canUse(player);
	}

	@Override
	public void finishUsing(Player player, int slot) {
		// Both sides apply the cooldown locally, which keeps canUse consistent without any sync packet.
		player.getCooldowns().addCooldown(item.getItem(), COOLDOWN);
		if (player.level().isClientSide) {
			return;
		}
		player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100, 1));
		player.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1, 1);
		player.displayClientMessage(Component.translatable("msg.skillslots_test.used"), true);
	}

	@Override
	public @Nullable Holder<SoundEvent> getChargeCompleteSound() {
		return BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.AMETHYST_BLOCK_CHIME);
	}
}
