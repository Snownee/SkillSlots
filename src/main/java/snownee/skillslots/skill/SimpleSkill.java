package snownee.skillslots.skill;

import java.util.OptionalInt;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.InstrumentItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ThrowablePotionItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import snownee.skillslots.SkillSlotsHandler;
import snownee.skillslots.util.CommonProxy;

public class SimpleSkill extends Skill {

	public boolean wasOnCooldown;

	public SimpleSkill(ItemStack item) {
		super(item);
	}

	@Override
	public void finishUsing(Player player, int slot) {
		Level level = player.level();
		ServerPlayer serverPlayer = level.isClientSide() ? null : (ServerPlayer) player;
		ItemStack prev = player.getMainHandItem();
		ItemStack copy = this.item.copy();
		SkillUsage.setUsing(copy, true);
		Inventory inventory = player.getInventory();
		inventory.setSelectedItem(copy); // avoid emit game event
		player.setItemInHand(InteractionHand.MAIN_HAND, copy);

		Vec3 start = player.getEyePosition(1);
		Vec3 end = start.add(player.getLookAngle().scale(CommonProxy.getReachDistance(player)));
		BlockHitResult blockHit = level.clip(new ClipContext(start, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
		if (blockHit.getType() != HitResult.Type.MISS) {
			end = blockHit.getLocation();
		}
		EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(level, player, start, end, player.getBoundingBox().expandTowards(end).inflate(1), entity -> entity != player, 0F);

		InteractionResult result = InteractionResult.PASS;
		if (entityHit != null) {
			if (!level.isClientSide()) {
				// Vanilla sends the hit position relative to the entity's position
				Vec3 relativeHit = entityHit.getLocation().subtract(
						entityHit.getEntity().getX(),
						entityHit.getEntity().getY(),
						entityHit.getEntity().getZ());
				result = player.interactOn(entityHit.getEntity(), InteractionHand.MAIN_HAND, relativeHit);
			}
		} else if (blockHit.getType() == HitResult.Type.BLOCK) {
			if (level.isClientSide()) {
				UseOnContext ctx = new UseOnContext(player, InteractionHand.MAIN_HAND, blockHit);
				result = copy.useOn(ctx);
			} else {
				result = serverPlayer.gameMode.useItemOn(serverPlayer, level, copy, InteractionHand.MAIN_HAND, blockHit);
			}
		}

		if (result == InteractionResult.PASS && !copy.isEmpty()) {
			if (level.isClientSide()) {
				copy.use(level, player, InteractionHand.MAIN_HAND);
			} else {
				serverPlayer.gameMode.useItem(serverPlayer, level, copy, InteractionHand.MAIN_HAND);
				if (getUseDuration() > 0) {
					copy.finishUsingItem(level, player);
				}
			}
		}

		ItemStack now = player.getMainHandItem();
		SkillUsage.setUsing(now, false);
		if (!ItemStack.matches(item, now)) {
			SkillSlotsHandler handler = SkillSlotsHandler.of(player);
			if (handler.canPlaceItem(slot, now)) {
				handler.setItem(slot, now);
			} else {
				handler.setItem(slot, ItemStack.EMPTY);
				player.addItem(now);
			}
		}
		inventory.setSelectedItem(prev);
		if (!level.isClientSide()) {
			wasOnCooldown = player.getCooldowns().isOnCooldown(item);
		}
	}

	@Override
	public int getUseDuration() {
		OptionalInt duration = SkillData.of(item).useDuration();
		if (duration.isPresent()) {
			return duration.getAsInt();
		}
		if (item.getItem() instanceof InstrumentItem || item.getItem() instanceof ThrowablePotionItem) {
			return 0;
		}
		return super.getUseDuration();
	}

	@Override
	public boolean canBeToggled() {
		return SkillData.of(item).canBeToggled();
	}


	@Override
	public boolean canUse(Player player) {
		return !player.getCooldowns().isOnCooldown(item);
	}

	@Override
	public @Nullable Holder<SoundEvent> getChargeCompleteSound() {
		return SkillData.of(item).chargeCompleteSoundHolder().orElse(null);
	}
}
