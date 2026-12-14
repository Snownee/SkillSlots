package snownee.skillslots.testmod.skill;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import snownee.skillslots.SkillSlotsHandler;
import snownee.skillslots.skill.Skill;

/**
 * Passive test skill: the player toggles it and it keeps a speed effect while enabled.
 */
public final class ToggleTestSkill extends Skill {

	public ToggleTestSkill(ItemStack item) {
		super(item);
	}

	@Override
	public boolean canBeToggled() {
		return true;
	}

	@Override
	public void onToggled(Player player, SkillSlotsHandler handler, int slot) {
		if (player.level().isClientSide()) {
			return;
		}
		boolean active = handler.toggles.get(slot);
		if (active) {
			player.addEffect(new MobEffectInstance(MobEffects.SPEED, -1, 2, false, false, false));
		} else {
			player.removeEffect(MobEffects.SPEED);
		}
		((ServerPlayer) player).sendSystemMessage(
				Component.translatable(active ? "msg.skillslots_test.toggle_on" : "msg.skillslots_test.toggle_off"),
				true);
	}
}
