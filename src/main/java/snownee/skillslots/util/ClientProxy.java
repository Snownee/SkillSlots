package snownee.skillslots.util;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.NativeImage;

import java.util.HashMap;
import java.util.Map;

import it.unimi.dsi.fastutil.ints.IntList;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;
import snownee.skillslots.SkillSlotsModule;
import snownee.skillslots.client.SimpleSkillClientHandler;
import snownee.skillslots.client.SkillSlotsClient;
import snownee.skillslots.client.gui.PlaceScreen;
import snownee.skillslots.client.gui.UseScreen;
import snownee.skillslots.mixin.SpriteContentsAccess;
import snownee.skillslots.mixin.ItemStackRenderStateAccess;
import snownee.skillslots.skill.SimpleSkill;

public class ClientProxy {

	public static void init(IEventBus modEventBus) {
		modEventBus.addListener(ClientProxy::registerKeyMappings);
		modEventBus.addListener(ClientProxy::registerScreens);
		NeoForge.EVENT_BUS.addListener(ClientProxy::onClientTick);
		NeoForge.EVENT_BUS.addListener(ClientProxy::hideCrosshair);
		SkillSlotsClient.registerClientHandler(SimpleSkill.class, new SimpleSkillClientHandler());
	}

	private static void registerKeyMappings(RegisterKeyMappingsEvent event) {
		event.registerCategory(SkillSlotsClient.KEY_CATEGORY);
		event.register(SkillSlotsClient.kbOpen);
		for (KeyMapping kbUse : SkillSlotsClient.kbUses) {
			event.register(kbUse);
		}
	}

	private static void registerScreens(RegisterMenuScreensEvent event) {
		event.register(SkillSlotsModule.PLACE.get(), PlaceScreen::new);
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

	public static int pickItemColor(ItemStack stack, int fallback) {
		int tint = pickTintColor(stack);
		if (tint != -1) {
			return tint;
		}
		int textureColor = pickTextureColor(stack);
		return textureColor == -1 ? fallback : textureColor;
	}

	/**
	 * The color that the item model tints the item with, which is what item color providers used to provide.
	 * Items whose model does not tint anything resolve to -1.
	 */
	private static int pickTintColor(ItemStack stack) {
		ItemStackRenderState renderState = resolveRenderState(stack);
		ItemStackRenderStateAccess access = (ItemStackRenderStateAccess) (Object) renderState;
		ItemStackRenderState.LayerRenderState[] layers = access.skillslots$getLayers();
		for (int i = 0; i < access.skillslots$getActiveLayerCount(); i++) {
			IntList tints = layers[i].tintLayers();
			for (int j = 0; j < tints.size(); j++) {
				int tint = tints.getInt(j);
				if (tint != -1) {
					return tint;
				}
			}
		}
		return -1;
	}

	/**
	 * The most common color of the item texture, which is what JEI used to provide but no longer does for
	 * items. Returns -1 when the texture cannot be read, so that the caller can use its own fallback.
	 */
	private static int pickTextureColor(ItemStack stack) {
		Minecraft minecraft = Minecraft.getInstance();
		ItemStackRenderState renderState = resolveRenderState(stack);
		Material.Baked material = renderState.pickParticleMaterial(minecraft.level == null ? RandomSource.create() : minecraft.level.getRandom());
		if (material == null) {
			return -1;
		}
		NativeImage image = ((SpriteContentsAccess) material.sprite().contents()).skillslots$getOriginalImage();
		Map<Integer, int[]> counts = new HashMap<>();
		for (int y = 0; y < image.getHeight(); y++) {
			for (int x = 0; x < image.getWidth(); x++) {
				int pixel = image.getPixel(x, y);
				int alpha = pixel >>> 24;
				if (alpha < 32) {
					continue;
				}
				// Quantize to a coarse bucket so that a single color dominates instead of averaging to grey
				int key = (pixel >>> 20 & 0xF) << 8 | (pixel >>> 12 & 0xF) << 4 | (pixel >>> 4 & 0xF);
				int[] sum = counts.computeIfAbsent(key, $ -> new int[5]);
				sum[0] += pixel >> 16 & 255;
				sum[1] += pixel >> 8 & 255;
				sum[2] += pixel & 255;
				sum[3] += alpha;
				sum[4]++;
			}
		}
		int[] best = null;
		for (int[] sum : counts.values()) {
			if (best == null || sum[4] > best[4] || sum[4] == best[4] && sum[3] > best[3]) {
				best = sum;
			}
		}
		if (best == null) {
			return -1;
		}
		return (best[0] / best[4]) << 16 | (best[1] / best[4]) << 8 | best[2] / best[4];
	}

	private static ItemStackRenderState resolveRenderState(ItemStack stack) {
		Minecraft minecraft = Minecraft.getInstance();
		ItemStackRenderState renderState = new ItemStackRenderState();
		minecraft.getItemModelResolver().updateForLiving(renderState, stack, ItemDisplayContext.GUI, minecraft.player);
		return renderState;
	}

	public static InputConstants.Key getBoundKeyOf(KeyMapping keyMapping) {
		return keyMapping.getKey();
	}

	public static void sendOverlayMessage(Component message) {
		Minecraft.getInstance().gui.setOverlayMessage(message, false);
	}

	@Nullable
	public static Player getPlayer() {
		return Minecraft.getInstance().player;
	}
}
