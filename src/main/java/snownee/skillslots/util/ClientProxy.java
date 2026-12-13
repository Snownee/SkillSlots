package snownee.skillslots.util;

import org.jetbrains.annotations.Nullable;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.item.ItemColors;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;
import snownee.kiwi.loader.Platform;
import snownee.skillslots.SkillSlotsModule;
import snownee.skillslots.client.SimpleSkillClientHandler;
import snownee.skillslots.client.SkillSlotsClient;
import snownee.skillslots.client.gui.PlaceScreen;
import snownee.skillslots.client.gui.UseScreen;
import snownee.skillslots.compat.JEIPlugin;
import snownee.skillslots.skill.SimpleSkill;

public class ClientProxy {
	private static final boolean hasJEI = Platform.isModLoaded("jei");

	public static void init(IEventBus modEventBus) {
		modEventBus.addListener(ClientProxy::registerKeyMappings);
		modEventBus.addListener(ClientProxy::registerItemColors);
		modEventBus.addListener(ClientProxy::registerScreens);
		NeoForge.EVENT_BUS.addListener(ClientProxy::onClientTick);
		NeoForge.EVENT_BUS.addListener(ClientProxy::hideCrosshair);
		SkillSlotsClient.registerClientHandler(SimpleSkill.class, new SimpleSkillClientHandler());
	}

	public static int pickItemColor(ItemStack stack, int fallback) {
		ItemColors itemColors = Minecraft.getInstance().getItemColors();
		int color = itemColors.getColor(stack, 0);
		if (color != -1) {
			return color;
		}
		if (hasJEI) {
			return JEIPlugin.pickItemColor(stack, fallback);
		}
		return fallback;
	}

	private static void onClientTick(ClientTickEvent.Post event) {
		SkillSlotsClient.onKeyInput();
	}

	/**
	 * The use screen is an overlay on top of the world and draws its own cursor, so the crosshair is
	 * hidden while it is open.
	 */
	private static void hideCrosshair(RenderGuiLayerEvent.Pre event) {
		if (!VanillaGuiLayers.CROSSHAIR.equals(event.getName())) {
			return;
		}
		Minecraft mc = Minecraft.getInstance();
		if (mc.screen != null && mc.screen.getClass() == UseScreen.class) {
			event.setCanceled(true);
		}
	}

	private static void registerKeyMappings(RegisterKeyMappingsEvent event) {
		event.register(SkillSlotsClient.kbOpen);
		for (KeyMapping kbUse : SkillSlotsClient.kbUses) {
			event.register(kbUse);
		}
	}

	private static void registerItemColors(RegisterColorHandlersEvent.Item event) {
		SkillSlotsClient.registerItemColors(event::register);
	}

	private static void registerScreens(RegisterMenuScreensEvent event) {
		event.register(SkillSlotsModule.PLACE.get(), PlaceScreen::new);
	}

	public static InputConstants.Key getBoundKeyOf(KeyMapping keyMapping) {
		return keyMapping.getKey();
	}

	@Nullable
	public static Player getPlayer() {
		return Minecraft.getInstance().player;
	}
}
