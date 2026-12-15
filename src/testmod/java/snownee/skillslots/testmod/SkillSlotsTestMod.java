package snownee.skillslots.testmod;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.RegisterEvent;
import snownee.kiwi.loader.Platform;
import snownee.skillslots.SkillSlots;
import snownee.skillslots.testmod.client.SkillSlotsTestModClient;
import snownee.skillslots.testmod.skill.TestSkill;
import snownee.skillslots.testmod.skill.ToggleTestSkill;

@Mod(SkillSlotsTestMod.ID)
public final class SkillSlotsTestMod {
	public static final String ID = "skillslots_test";
	// Items can only be created once the registries are unfrozen, so they are filled in by the register event
	public static Item testSkill;
	public static Item testPassive;

	public SkillSlotsTestMod(IEventBus modEventBus) {
		modEventBus.addListener(SkillSlotsTestMod::registerItems);
		if (Platform.isPhysicalClient()) {
			SkillSlotsTestModClient.init(modEventBus);
		}
		// Inserted at the head of the factory list, so it wins over the SimpleSkill fallback.
		SkillSlots.registerSkillFactory(stack -> {
			if (stack.is(testSkill)) {
				return new TestSkill(stack);
			}
			if (stack.is(testPassive)) {
				return new ToggleTestSkill(stack);
			}
			return null;
		});
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(ID, path);
	}

	private static void registerItems(RegisterEvent event) {
		event.register(Registries.ITEM, helper -> {
			testSkill = new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id("test_skill"))));
			testPassive = new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id("test_passive"))));
			helper.register(id("test_skill"), testSkill);
			helper.register(id("test_passive"), testPassive);
		});
	}
}
