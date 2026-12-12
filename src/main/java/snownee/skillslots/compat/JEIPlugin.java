package snownee.skillslots.compat;

import java.util.List;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.helpers.IColorHelper;
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.registration.ISubtypeRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import snownee.skillslots.SkillSlots;
import snownee.skillslots.SkillSlotsHandler;
import snownee.skillslots.SkillSlotsModule;
import snownee.skillslots.util.StackData;

@JeiPlugin
public class JEIPlugin implements IModPlugin {

	public static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(SkillSlots.ID, "main");
	private static IColorHelper colorHelper;

	public static int pickItemColor(ItemStack stack, int fallback) {
		if (colorHelper == null) {
			return fallback;
		}
		List<Integer> colors = colorHelper.getColors(stack, 1);
		return colors.isEmpty() ? fallback : colors.get(colors.size() - 1);
	}

	@Override
	public @NotNull ResourceLocation getPluginUid() {
		return UID;
	}

	@Override
	public void registerItemSubtypes(ISubtypeRegistration registration) {
		registration.registerSubtypeInterpreter(SkillSlotsModule.UNLOCK_SLOT.get(), new ISubtypeInterpreter<ItemStack>() {
			@Override
			public @Nullable Object getSubtypeData(ItemStack stack, UidContext context) {
				return StackData.rootTag(stack).toString();
			}

			@Override
			public String getLegacyStringSubtypeInfo(ItemStack stack, UidContext context) {
				return StackData.rootTag(stack).toString();
			}
		});
	}

	@Override
	public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
		colorHelper = jeiRuntime.getJeiHelpers().getColorHelper();
		Player player = Minecraft.getInstance().player;
		if (player != null) {
			SkillSlotsHandler.of(player).updateColors();
		}
	}

	@Override
	public void onRuntimeUnavailable() {
		colorHelper = null;
	}
}
