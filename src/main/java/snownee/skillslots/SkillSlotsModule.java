package snownee.skillslots;

import com.mojang.brigadier.CommandDispatcher;

import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Unit;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import snownee.kiwi.AbstractModule;
import snownee.kiwi.Categories;
import snownee.kiwi.KiwiGO;
import snownee.kiwi.KiwiModule;
import snownee.kiwi.loader.event.InitEvent;
import snownee.skillslots.item.UnlockSlotItem;
import snownee.skillslots.menu.PlaceMenu;
import snownee.skillslots.network.SAbortUsingPacket;
import snownee.skillslots.network.SSyncSlotsPacket;
import snownee.skillslots.skill.SimpleSkill;
import snownee.skillslots.skill.SkillData;
import snownee.skillslots.util.CommonProxy;

@KiwiModule(modId = SkillSlots.ID)
public class SkillSlotsModule extends AbstractModule {
	public static final TagKey<Item> SKILL = itemTag(SkillSlots.ID, "skill");
	@KiwiModule.Name("skill")
	public static final KiwiGO<DataComponentType<SkillData>> SKILL_DATA = go(
			() -> DataComponentType.<SkillData>builder()
					.persistent(SkillData.CODEC)
					.networkSynchronized(SkillData.STREAM_CODEC)
					.build(),
			Registries.DATA_COMPONENT_TYPE);

	/**
	 * A transient marker: it is synced to the client, but never saved to disk.
	 */
	@KiwiModule.Name("using")
	public static final KiwiGO<DataComponentType<Unit>> USING = go(
			() -> DataComponentType.<Unit>builder()
					.networkSynchronized(StreamCodec.unit(Unit.INSTANCE))
					.build(),
			Registries.DATA_COMPONENT_TYPE);
	@KiwiModule.Category(Categories.TOOLS_AND_UTILITIES)
	public static final KiwiGO<UnlockSlotItem> UNLOCK_SLOT = item(UnlockSlotItem::new);
	public static final KiwiGO<MenuType<PlaceMenu>> PLACE = go(
			() -> new ExtendedMenuType<PlaceMenu, Unit>((id, inventory, data) -> new PlaceMenu(id, inventory), StreamCodec.unit(Unit.INSTANCE)),
			Registries.MENU);
	public static final KiwiGO<SoundEvent> HOVER_SOUND = go(() -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(SkillSlots.ID, "hover")));
	public static final KiwiGO<SoundEvent> POTION_CHARGE_COMPLETE_SOUND = go(() -> SoundEvent.createVariableRangeEvent(SkillData.DEFAULT_CHARGE_COMPLETE_SOUND));
	public static final KiwiGO<SoundEvent> USE_SHORT_SOUND = go(() -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(SkillSlots.ID, "use_short")));
	public static final KiwiGO<SoundEvent> USE_LONG_SOUND = go(() -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(SkillSlots.ID, "use_long")));

	public static void sync(ServerPlayer player) {
		if (CommonProxy.isFakePlayer(player)) {
			return;
		}
		SSyncSlotsPacket.send(player);
	}

	public static void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(SkillSlotsCommand.init(dispatcher));
	}

	public static void causeDamage(DamageSource source, LivingEntity target, float amount) {
		if (target.level().isClientSide()) {
			return;
		}
		Entity entity = source.getEntity();
		if (entity == null) {
			return;
		}

		if (SkillSlotsCommonConfig.interruptedOnHurt && target instanceof ServerPlayer serverPlayer) {
			SkillSlotsHandler targetHandler = SkillSlotsHandler.of(serverPlayer);
			targetHandler.abortUsing();
			SAbortUsingPacket.send(serverPlayer);
		}

		if (SkillSlotsCommonConfig.damageAcceleration > 0 && entity instanceof ServerPlayer sourceEntity) {
			SkillSlotsHandler.of(sourceEntity).accelerate(.05f * amount * (float) SkillSlotsCommonConfig.damageAcceleration);
		}
	}

	public static void clonePlayer(Player original, Player clone) {
		SkillSlotsHandler newHandler = SkillSlotsHandler.of(clone);
		SkillSlotsHandler oldHandler = SkillSlotsHandler.of(original);
		newHandler.copyFrom(oldHandler);
	}

	@Override
	protected void init(InitEvent event) {
		event.enqueueWork(() -> SkillSlots.SKILL_FACTORIES.add(SimpleSkill::new));
	}

}
