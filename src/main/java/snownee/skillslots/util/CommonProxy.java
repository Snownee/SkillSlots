package snownee.skillslots.util;

import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import snownee.kiwi.Kiwi;
import snownee.kiwi.loader.Platform;
import snownee.skillslots.SkillSlots;
import snownee.skillslots.SkillSlotsModule;
import snownee.skillslots.datagen.SkillSlotsDataGen;

@Mod(SkillSlots.ID)
public class CommonProxy {

	public CommonProxy(IEventBus modEventBus) {
		// The slot unlock recipe is gated with Kiwi's kiwi:is_loaded condition, which only exists when
		// Kiwi's data module is enabled
		Kiwi.enableDataModule();
		modEventBus.addListener(SkillSlotsDataGen::registerProviders);
		NeoForge.EVENT_BUS.addListener(this::registerCommands);
		NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, this::causeDamage);
		NeoForge.EVENT_BUS.addListener(this::clonePlayer);
		if (Platform.isPhysicalClient()) {
			ClientProxy.init(modEventBus);
		}
	}

	public static boolean isFakePlayer(Player player) {
		return Platform.isFakePlayer(player);
	}

	public static double getReachDistance(Player player) {
		return player.isCreative() ? 6 : 3;
	}

	private void registerCommands(RegisterCommandsEvent event) {
		SkillSlotsModule.registerCommands(event.getDispatcher());
	}

	private void causeDamage(LivingDamageEvent.Post event) {
		SkillSlotsModule.causeDamage(event.getSource(), event.getEntity(), event.getHealthDamage());
	}

	private void clonePlayer(PlayerEvent.Clone event) {
		SkillSlotsModule.clonePlayer(event.getOriginal(), event.getEntity());
	}
}
