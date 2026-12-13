package snownee.skillslots.util;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/**
 * Access to the raw custom data of the unlock slot item, which stores its options there instead of in a data
 * component.
 */
public final class StackData {

	private StackData() {
	}

	public static CompoundTag rootTag(ItemStack stack) {
		return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
	}
}
