package snownee.skillslots.compat;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import snownee.skillslots.SkillSlots;
import snownee.skillslots.SkillSlotsModule;
import snownee.skillslots.util.StackData;

@JeiPlugin
public class JEIPlugin implements IModPlugin {

	public static final Identifier UID = Identifier.fromNamespaceAndPath(SkillSlots.ID, "main");

	@Override
	public Identifier getPluginUid() {
		return UID;
	}

	/**
	 * The unlock slot items differ only in their custom data, which JEI has to know to show them apart.
	 */
	@Override
	public void registerItemSubtypes(ISubtypeRegistration registration) {
		registration.registerSubtypeInterpreter(SkillSlotsModule.UNLOCK_SLOT.get(), new ISubtypeInterpreter<ItemStack>() {
			@Override
			public Object getSubtypeData(ItemStack stack, UidContext context) {
				return StackData.rootTag(stack).toString();
			}
		});
	}
}
