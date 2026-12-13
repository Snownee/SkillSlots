package snownee.skillslots.skill;

import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStack;
import snownee.skillslots.SkillSlotsModule;

/**
 * Transient marker component of a stack that is currently being used by a skill, so that other mods can tell a
 * skill use from a normal one. The component is synced to the client but is never written to disk.
 */
public final class SkillUsage {

	private SkillUsage() {
	}

	public static boolean isUsing(ItemStack stack) {
		return stack.has(SkillSlotsModule.USING.get());
	}

	public static void setUsing(ItemStack stack, boolean using) {
		if (using) {
			stack.set(SkillSlotsModule.USING.get(), Unit.INSTANCE);
		} else {
			stack.remove(SkillSlotsModule.USING.get());
		}
	}
}
