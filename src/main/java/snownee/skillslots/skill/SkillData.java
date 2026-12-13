package snownee.skillslots.skill;

import java.util.Optional;
import java.util.OptionalInt;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ItemStack;
import snownee.skillslots.SkillSlots;
import snownee.skillslots.SkillSlotsModule;

/**
 * Options of an item that is used as a skill. Every field is an override: a stack without the component behaves
 * exactly like the default item skill, and one with it keeps the default for each field it does not set.
 */
public record SkillData(
		OptionalInt useDuration,
		float iconScale,
		OptionalInt alternativeAmount,
		boolean canBeToggled,
		Optional<ResourceLocation> chargeCompleteSound) {

	/**
	 * The sound played when a skill finishes charging. Store an empty string in the component to mute it.
	 */
	public static final ResourceLocation DEFAULT_CHARGE_COMPLETE_SOUND =
			ResourceLocation.fromNamespaceAndPath(SkillSlots.ID, "potion_charge_complete");
	public static final SkillData DEFAULT = new SkillData(
			OptionalInt.empty(),
			1,
			OptionalInt.empty(),
			false,
			Optional.of(DEFAULT_CHARGE_COMPLETE_SOUND));
	private static final StreamCodec<ByteBuf, OptionalInt> OPTIONAL_INT_STREAM_CODEC =
			ByteBufCodecs.optional(ByteBufCodecs.VAR_INT).map(
					value -> value.map(OptionalInt::of).orElseGet(OptionalInt::empty),
					value -> value.isPresent() ? Optional.of(value.getAsInt()) : Optional.empty());
	private static final Codec<Optional<ResourceLocation>> CHARGE_COMPLETE_SOUND_CODEC = Codec.STRING.comapFlatMap(
			string -> string.isEmpty() ? DataResult.success(Optional.empty()) : ResourceLocation.read(string).map(Optional::of),
			sound -> sound.map(ResourceLocation::toString).orElse(""));
	public static final Codec<SkillData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			optionalInt("use_duration").forGetter(SkillData::useDuration),
			Codec.FLOAT.optionalFieldOf("icon_scale", 1F).forGetter(SkillData::iconScale),
			optionalInt("alternative_amount").forGetter(SkillData::alternativeAmount),
			Codec.BOOL.optionalFieldOf("can_be_toggled", false).forGetter(SkillData::canBeToggled),
			CHARGE_COMPLETE_SOUND_CODEC.optionalFieldOf("charge_complete_sound", Optional.of(DEFAULT_CHARGE_COMPLETE_SOUND))
					.forGetter(SkillData::chargeCompleteSound)
	).apply(instance, SkillData::new));
	public static final StreamCodec<RegistryFriendlyByteBuf, SkillData> STREAM_CODEC = StreamCodec.composite(
			OPTIONAL_INT_STREAM_CODEC, SkillData::useDuration,
			ByteBufCodecs.FLOAT, SkillData::iconScale,
			OPTIONAL_INT_STREAM_CODEC, SkillData::alternativeAmount,
			ByteBufCodecs.BOOL, SkillData::canBeToggled,
			ByteBufCodecs.optional(ResourceLocation.STREAM_CODEC), SkillData::chargeCompleteSound,
			SkillData::new);

	public static SkillData of(ItemStack stack) {
		return stack.getOrDefault(SkillSlotsModule.SKILL_DATA.get(), DEFAULT);
	}

	private static MapCodec<OptionalInt> optionalInt(String name) {
		return Codec.INT.optionalFieldOf(name).xmap(
				value -> value.map(OptionalInt::of).orElseGet(OptionalInt::empty),
				value -> value.isPresent() ? Optional.of(value.getAsInt()) : Optional.empty());
	}

	/**
	 * The charge complete sound of the skill, or {@link Optional#empty()} when the skill is muted.
	 */
	public Optional<Holder<SoundEvent>> chargeCompleteSoundHolder() {
		return chargeCompleteSound.map(id -> Holder.direct(SoundEvent.createVariableRangeEvent(id)));
	}
}
