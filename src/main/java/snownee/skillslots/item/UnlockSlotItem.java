package snownee.skillslots.item;

import java.util.function.Consumer;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import snownee.kiwi.item.ItemCategoryFiller;
import snownee.kiwi.item.ModItem;
import snownee.skillslots.SkillSlotsCommonConfig;
import snownee.skillslots.SkillSlotsHandler;
import snownee.skillslots.SkillSlotsModule;
import snownee.skillslots.client.SkillSlotsClient;
import snownee.skillslots.util.ClientProxy;
import snownee.skillslots.util.StackData;

public class UnlockSlotItem extends ModItem implements ItemCategoryFiller {

	public UnlockSlotItem(Properties properties) {
		super(properties);
	}

	private static void sendMsg(Player player, String translationKey, Object... objects) {
		if (player.level().isClientSide()) {
			ClientProxy.sendOverlayMessage(Component.translatable("msg.skillslots." + translationKey, objects));
		}
	}

	public static int getTier(ItemStack stack) {
		return Mth.clamp(StackData.rootTag(stack).getInt("Tier").orElse(0), 0, 4);
	}

	public static boolean isForced(ItemStack stack) {
		return StackData.rootTag(stack).getBoolean("Force").orElse(false);
	}

	/**
	 * Color of the overlay texture of the item. The item model tints its second layer with the dyed color of the
	 * stack, which is how the tier is shown since item color providers no longer exist.
	 */
	public static int getOverlayColor(int tier) {
		return switch (tier) {
			default -> 0xFF5555;
			case 1 -> 0xFFFFFF;
			case 2 -> 0xFFFF55;
			case 3 -> 0x55FFFF;
			case 4 -> 0xFF55FF;
		};
	}

	public static ItemStack createStack(int tier, boolean force) {
		ItemStack stack = new ItemStack(SkillSlotsModule.UNLOCK_SLOT.get());
		CompoundTag tag = new CompoundTag();
		if (tier > 0) {
			tag.putInt("Tier", tier);
		}
		if (force) {
			tag.putBoolean("Force", true);
		}
		if (!tag.isEmpty()) {
			stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
		}
		stack.set(DataComponents.DYED_COLOR, new DyedItemColor(getOverlayColor(tier)));
		Rarity rarity = switch (tier) {
			case 2 -> Rarity.UNCOMMON;
			case 3 -> Rarity.RARE;
			case 4 -> Rarity.EPIC;
			default -> Rarity.COMMON;
		};
		if (rarity != Rarity.COMMON) {
			stack.set(DataComponents.RARITY, rarity);
		}
		return stack;
	}

	@Override
	public InteractionResult use(Level worldIn, Player playerIn, InteractionHand handIn) {
		ItemStack stack = playerIn.getItemInHand(handIn);
		SkillSlotsHandler handler = SkillSlotsHandler.of(playerIn);
		boolean force = isForced(stack);
		int tier = getTier(stack);
		if (!force) {
			if (handler.getContainerSize() >= SkillSlotsCommonConfig.maxSlots) {
				sendMsg(playerIn, "maxLevel");
				if (!worldIn.isClientSide()) {
					handler.dirty = true;
				}
				return InteractionResult.FAIL;
			}
			if (tier > 0) {
				if (handler.getContainerSize() + 1 < tier) {
					sendMsg(playerIn, "tooHigh");
					return InteractionResult.FAIL;
				}
				if (handler.getContainerSize() + 1 > tier) {
					sendMsg(playerIn, "tooLow");
					return InteractionResult.FAIL;
				}
			} else {
				tier = handler.getContainerSize() + 1;
			}
		}
		// TODO more fancy effects!
		worldIn.playSound(playerIn, playerIn.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1, 1);
		if (!worldIn.isClientSide()) {
			stack.shrink(1);
			handler.setSlots(tier);
		} else if (tier > handler.getContainerSize()) {
			sendMsg(playerIn, "newSlot", SkillSlotsClient.kbOpen.getTranslatedKeyMessage());
		}
		return worldIn.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.SUCCESS_SERVER;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn) {
		if (isForced(stack)) {
			tooltip.accept(Component.translatable("tip.skillslots.force").withStyle(ChatFormatting.RED));
		}
		super.appendHoverText(stack, context, display, tooltip, flagIn);
	}

	@Override
	public Component getName(ItemStack stack) {
		int tier = getTier(stack);
		if (tier > 0 && tier <= 4) {
			return Component.translatable(getDescriptionId() + "." + tier);
		}
		return super.getName(stack);
	}

	@Override
	public void fillItemCategory(CreativeModeTab group, FeatureFlagSet featureFlagSet, boolean hasPermissions, java.util.List<ItemStack> items) {
		for (int force = 0; force < 2; force++) {
			for (int tier = 0; tier <= 4; tier++) {
				items.add(createStack(tier, force == 1));
			}
		}
	}
}
