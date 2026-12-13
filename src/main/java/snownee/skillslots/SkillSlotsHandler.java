package snownee.skillslots;

import java.util.BitSet;
import java.util.Objects;
import java.util.function.Predicate;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import snownee.kiwi.util.NotNullByDefault;
import snownee.skillslots.client.SkillSlotsClient;
import snownee.skillslots.duck.SkillSlotsPlayer;
import snownee.skillslots.network.CStartUsingPacket;
import snownee.skillslots.skill.SimpleSkill;
import snownee.skillslots.skill.Skill;

@NotNullByDefault
public class SkillSlotsHandler extends SimpleContainer {

	public static final int MAX_SLOTS = 4;
	public final NonNullList<Skill> skills = NonNullList.withSize(MAX_SLOTS, Skill.EMPTY);
	public BitSet toggles = new BitSet(MAX_SLOTS);
	public int chargeIndex = -1;
	public int useIndex = -1;
	public int useTick;
	public float acceleration;
	public boolean dirty;
	@Nullable
	private Player owner;
	private int slots;

	public SkillSlotsHandler() {
		super(MAX_SLOTS);
	}

	public SkillSlotsHandler(@Nullable Player owner) {
		this();
		this.owner = owner;
	}

	@Nullable
	public static SkillSlotsHandler of(@Nullable LivingEntity player) {
		if (player instanceof SkillSlotsPlayer epp) {
			return epp.skillslots$getHandler();
		}
		return null;
	}

	public static SkillSlotsHandler of(Player player) {
		return ((SkillSlotsPlayer) player).skillslots$getHandler();
	}

	@Override
	public int getContainerSize() {
		return slots;
	}

	public void setSlots(int slots) {
		this.slots = slots = Mth.clamp(slots, 0, SkillSlotsCommonConfig.maxSlots);
		if (useIndex >= slots) {
			useIndex = -1;
		}
		toggles.clear(slots, MAX_SLOTS);
		updateCharge();
		dirty = true;
	}

	/**
	 * The owner is cleared when the player entity is removed, so any use of the skills must happen while it is bound.
	 */
	private Player requireOwner() {
		return Objects.requireNonNull(owner);
	}

	@Override
	public void setChanged() {
		super.setChanged();
		for (int i = 0; i < MAX_SLOTS; i++) {
			ItemStack stack = getItem(i);
			if (ItemStack.matches(stack, skills.get(i).item)) {
				continue;
			}
			Skill skill = SkillSlots.createSkill(stack);
			skills.set(i, skill);
			toggles.clear(i);
			updateColor(i);
			if (i == chargeIndex) {
				updateCharge();
			}
			dirty = true;
		}
		if (chargeIndex == -1) {
			updateCharge();
			if (chargeIndex != -1) {
				dirty = true;
			}
		}
	}

	public void updateColor(int slot) {
		Skill skill = skills.get(slot);
		if (owner != null && owner.level().isClientSide && !skill.isEmpty()) {
			SkillSlotsClient.getClientHandler(skill).pickColor(
					skill, color -> normalizeBrightness(color, 0.9F));
		}
	}

	public void updateColors() {
		for (int i = 0; i < MAX_SLOTS; i++) {
			updateColor(i);
		}
	}

	/**
	 * Scales the RGB color so that its HSV value becomes the given one. Equivalent to converting to HSV,
	 * replacing the value and converting back, which Kiwi does not provide anymore.
	 */
	private static int normalizeBrightness(int color, float value) {
		float r = (color >> 16 & 255) / 255F;
		float g = (color >> 8 & 255) / 255F;
		float b = (color & 255) / 255F;
		float max = Math.max(r, Math.max(g, b));
		if (max <= 0) {
			return 0xCCCCCC;
		}
		float scale = value / max;
		int nr = Math.round(Math.min(1, r * scale) * 255);
		int ng = Math.round(Math.min(1, g * scale) * 255);
		int nb = Math.round(Math.min(1, b * scale) * 255);
		return nr << 16 | ng << 8 | nb;
	}

	public void updateCharge() {
		for (int i = 0; i < slots; i++) {
			Skill skill = skills.get(i);
			int chargeDuration = skill.getChargeDuration(requireOwner());
			if (chargeDuration == 0) {
				continue;
			}
			if (skill.progress < chargeDuration) {
				chargeIndex = i;
				dirty = true;
				return;
			}
		}
		if (chargeIndex != -1) {
			chargeIndex = -1;
			dirty = true;
		}
	}

	@Override
	public ListTag createTag(HolderLookup.Provider registries) {
		ListTag listTag = new ListTag();
		for (int i = 0; i < MAX_SLOTS; i++) {
			ItemStack stack = getItem(i);
			if (!stack.isEmpty()) {
				CompoundTag tag = (CompoundTag) stack.save(registries);
				tag.putByte("Slot", (byte) i);
				listTag.add(tag);
			}
		}
		return listTag;
	}

	@Override
	public void fromTag(ListTag listTag, HolderLookup.Provider registries) {
		for (int i = 0; i < MAX_SLOTS; i++) {
			removeItemNoUpdate(i);
		}
		for (int i = 0; i < listTag.size(); i++) {
			CompoundTag tag = listTag.getCompound(i);
			int j = tag.getByte("Slot") & 255;
			if (j < MAX_SLOTS) {
				setItem(j, ItemStack.parseOptional(registries, tag));
			}
		}
	}

	public CompoundTag serializeNBT(HolderLookup.Provider registries) {
		CompoundTag tag = new CompoundTag();
		tag.put("Items", createTag(registries));
		tag.putInt("UnlockedSlots", slots - SkillSlotsCommonConfig.beginnerSlots);
		for (int i = 0; i < MAX_SLOTS; i++) {
			Skill skill = skills.get(i);
			if (skill.getChargeDuration(requireOwner()) > 0) {
				tag.putFloat("Progress" + i, skill.progress);
			}
		}
		byte[] bytes = toggles.toByteArray();
		if (bytes.length > 0) {
			tag.putByteArray("Toggles", bytes);
		}
		tag.putFloat("Acceleration", acceleration);
		return tag;
	}

	public void deserializeNBT(CompoundTag data, HolderLookup.Provider registries) {
		if (data.contains("Items", Tag.TAG_LIST)) {
			fromTag(data.getList("Items", Tag.TAG_COMPOUND), registries);
		}
		if (data.contains("UnlockedSlots", Tag.TAG_INT)) {
			slots = Mth.clamp(SkillSlotsCommonConfig.beginnerSlots + data.getInt("UnlockedSlots"), 0, SkillSlotsCommonConfig.maxSlots);
		} else {
			slots = Math.max(SkillSlotsCommonConfig.beginnerSlots, data.getInt("Slots"));
		}
		setChanged();
		for (int i = 0; i < MAX_SLOTS; i++) {
			Skill skill = skills.get(i);
			if (skill.getChargeDuration(requireOwner()) > 0) {
				skill.progress = data.getFloat("Progress" + i);
			}
		}
		if (data.contains("Toggles", Tag.TAG_BYTE_ARRAY)) {
			toggles = BitSet.valueOf(data.getByteArray("Toggles"));
		}
		acceleration = data.getFloat("Acceleration");
	}

	@Override
	public boolean canPlaceItem(int slot, ItemStack stack) {
		if (stack.isEmpty()) {
			return true;
		}
		if (!stack.is(SkillSlotsModule.SKILL)) {
			return false;
		}
		Skill skill = SkillSlots.createSkill(stack);
		if (skill.isEmpty()) {
			return false;
		}
		for (int i = 0; i < MAX_SLOTS; i++) {
			if (i == slot) {
				continue;
			}
			Skill skillIn = skills.get(i);
			if (!skill.isEmpty() && skillIn.isConflicting(skill)) {
				return false;
			}
		}
		return true;
	}

	public void copyFrom(SkillSlotsHandler that) {
		slots = that.slots;
		for (int i = 0; i < MAX_SLOTS; i++) {
			setItem(i, that.getItem(i).copy());
			Skill skill = skills.get(i);
			if (!skill.isEmpty()) {
				skill.progress = that.skills.get(i).progress;
			}
		}
		this.chargeIndex = that.chargeIndex;
		this.toggles = (BitSet) that.toggles.clone();
		this.acceleration = that.acceleration;
		setChanged();
	}

	public void tick() {
		if (owner == null) {
			return;
		}
		acceleration = Math.max(0, acceleration - 0.005f);
		for (int i = 0; i < MAX_SLOTS; i++) {
			Skill skill = skills.get(i);
			if (skill instanceof SimpleSkill simpleSkill && simpleSkill.wasOnCooldown) {
				simpleSkill.wasOnCooldown = owner.getCooldowns().isOnCooldown(skill.item.getItem());
				if (!simpleSkill.wasOnCooldown) {
					playChargeCompleteSound(skill);
				}
			}
		}
		if (chargeIndex != -1) {
			Skill skill = skills.get(chargeIndex);
			int chargeDuration = skill.getChargeDuration(owner);
			if (chargeDuration == 0) {
				updateCharge();
				return;
			}
			float speed = skill.getChargeSpeed(owner);
			skill.progress = Mth.clamp(skill.progress + speed * acceleration, 0, chargeDuration);
			if (SkillSlotsCommonConfig.naturallyCharging) {
				skill.progress = Mth.clamp(skill.progress + speed, 0, chargeDuration);
			}
			if (skill.progress == chargeDuration) {
				updateCharge();
				playChargeCompleteSound(skill);
			}
		}
		if (useIndex != -1) {
			Skill skill = skills.get(useIndex);
			if (skill.canBeToggled()) {
				useTick = 0;
				return;
			}
			if (++useTick >= skill.getUseDuration()) {
				skill.progress = 0;
				skill.finishUsing(owner, useIndex);
				useTick = 0;
				useIndex = -1;
				if (chargeIndex == -1) {
					updateCharge();
				}
			}
		}
		if (dirty && owner instanceof ServerPlayer serverPlayer) {
			SkillSlotsModule.sync(serverPlayer);
		}
	}

	public void startUsing(int slot) {
		if (owner == null) {
			return;
		}
		Skill skill = skills.get(slot);
		if (skill.isEmpty()) {
			return;
		}
		if (skill.canBeToggled()) {
			toggles.flip(slot);
			skill.onToggled(owner, this, slot);
			if (owner.level().isClientSide) {
				CStartUsingPacket.send(slot);
			}
			return;
		}
		skill.startUsing(owner, slot);
		playUseSound(skill);
		if (skill.getUseDuration() == 0) {
			skill.finishUsing(owner, slot);
		} else {
			// TODO reduce player speed
			useIndex = slot;
		}
		if (owner.level().isClientSide) {
			CStartUsingPacket.send(slot);
		}
	}

	public void abortUsing() {
		if (useIndex == -1) {
			return;
		}
		Skill skill = skills.get(useIndex);
		skill.abortUsing(requireOwner(), useIndex);
		useIndex = -1;
		useTick = 0;
	}

	public void setOwner(@Nullable Player owner) {
		this.owner = owner;
	}

	public boolean canUseSlot(int slot) {
		if (slot < 0 || slot >= slots) {
			return false;
		}
		if (owner != null && useIndex == -1) {
			Skill skill = skills.get(slot);
			if (skill.canBeToggled()) {
				return true;
			}
			return skill.canUse(owner);
		}
		return false;
	}

	public void accelerate(float f) {
		acceleration = Math.min(acceleration + f, 2);
		dirty = true;
	}

	public void setAll(boolean fill) {
		for (Skill skill : skills) {
			int duration = skill.getChargeDuration(requireOwner());
			if (duration == 0) {
				continue;
			}
			if (fill && skill.progress < duration) {
				playChargeCompleteSound(skill);
			}
			skill.progress = fill ? duration : 0;
		}
		updateCharge();
	}

	private void playChargeCompleteSound(Skill skill) {
		if (owner == null || owner.level().isClientSide || !SkillSlotsCommonConfig.playChargeCompleteSound) {
			return;
		}
		@Nullable Holder<SoundEvent> sound = skill.getChargeCompleteSound();
		if (sound != null && sound.isBound()) {
			((ServerPlayer) owner).connection.send(new ClientboundSoundPacket(
					sound,
					SoundSource.PLAYERS,
					owner.position().x(),
					owner.position().y(),
					owner.position().z(),
					0.5F,
					1,
					owner.level().getRandom().nextLong()));
		}
	}

	/**
	 * The local player hears it from its own level, while other players hear it from the server, which
	 * excludes the owner from the broadcast.
	 */
	private void playUseSound(Skill skill) {
		@Nullable Holder<SoundEvent> sound = skill.getUseSound();
		if (sound == null) {
			return;
		}
		Player player = requireOwner();
		player.level().playSound(player, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 1, 1);
	}

	public int findActivatedPassiveSkill(Predicate<Skill> predicate) {
		for (int i = 0; i < MAX_SLOTS; i++) {
			if (!toggles.get(i)) {
				continue;
			}
			Skill skill = skills.get(i);
			if (predicate.test(skill)) {
				return i;
			}
		}
		return -1;
	}

}
