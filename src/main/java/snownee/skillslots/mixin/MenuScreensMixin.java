package snownee.skillslots.mixin;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import snownee.skillslots.SkillSlotsModule;
import snownee.skillslots.client.gui.PlaceScreen;
import snownee.skillslots.menu.PlaceMenu;

/**
 * Menu screens can no longer be registered by mods: the vanilla screen map is private and so are its entries.
 * Fabric's menu API asks this very lookup for the screen of a menu opened through it, so answering it here is
 * the only way to provide one.
 */
@Mixin(MenuScreens.class)
public class MenuScreensMixin {
	private static final String SCREEN_CONSTRUCTOR = "net.minecraft.client.gui.screens.MenuScreens$ScreenConstructor";

	@Inject(method = "getConstructor", at = @At("RETURN"), cancellable = true)
	private static void skillslots$getConstructor(MenuType<?> type, CallbackInfoReturnable<Object> cir) {
		if (cir.getReturnValue() != null || type != SkillSlotsModule.PLACE.get()) {
			return;
		}
		cir.setReturnValue(skillslots$placeScreenConstructor());
	}

	/**
	 * The screen constructor of {@link MenuScreens} is package-private, so the screen has to be provided as a
	 * proxy of it. Only {@code create} is ever called on it.
	 */
	private static Object skillslots$placeScreenConstructor() {
		try {
			ClassLoader classLoader = MenuScreens.class.getClassLoader();
			Class<?> screenConstructor = Class.forName(SCREEN_CONSTRUCTOR, false, classLoader);
			return Proxy.newProxyInstance(classLoader, new Class<?>[]{screenConstructor}, MenuScreensMixin::skillslots$invoke);
		} catch (ClassNotFoundException e) {
			throw new IllegalStateException("Failed to find " + SCREEN_CONSTRUCTOR, e);
		}
	}

	private static Object skillslots$invoke(Object proxy, Method method, Object[] args) {
		return switch (method.getName()) {
			case "create" -> new PlaceScreen((PlaceMenu) args[0], (Inventory) args[1], (Component) args[2]);
			case "toString" -> "SkillSlotsPlaceScreenConstructor";
			case "hashCode" -> System.identityHashCode(proxy);
			case "equals" -> proxy == args[0];
			default -> null;
		};
	}
}
