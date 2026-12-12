package snownee.skillslots.util;

import java.util.function.Consumer;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/**
 * Access to the "SkillSlots" compound of an item. It lives in the vanilla custom_data component so that
 * existing data packs, commands and worlds written for 1.20.1 keep working unchanged.
 */
public final class StackData {
	public static final String KEY = "SkillSlots";

	private StackData() {
	}

	@Nullable
	public static CompoundTag skillTag(ItemStack stack) {
		CompoundTag tag = rootTag(stack);
		return tag.contains(KEY, Tag.TAG_COMPOUND) ? tag.getCompound(KEY) : null;
	}

	public static CompoundTag rootTag(ItemStack stack) {
		return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
	}

	public static void updateSkillTag(ItemStack stack, Consumer<CompoundTag> action) {
		CompoundTag tag = rootTag(stack);
		CompoundTag sub = tag.getCompound(KEY);
		action.accept(sub);
		if (sub.isEmpty()) {
			tag.remove(KEY);
		} else {
			tag.put(KEY, sub);
		}
		if (tag.isEmpty()) {
			stack.remove(DataComponents.CUSTOM_DATA);
		} else {
			stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
		}
	}
}
