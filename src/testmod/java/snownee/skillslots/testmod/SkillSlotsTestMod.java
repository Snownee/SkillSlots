package snownee.skillslots.testmod;

import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import snownee.skillslots.SkillSlots;
import snownee.skillslots.testmod.skill.TestSkill;
import snownee.skillslots.testmod.skill.ToggleTestSkill;

public final class SkillSlotsTestMod implements ModInitializer {
	public static final String ID = "skillslots_test";
	public static final Item TEST_SKILL = new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id("test_skill"))));
	public static final Item TEST_PASSIVE = new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id("test_passive"))));

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(ID, path);
	}

	@Override
	public void onInitialize() {
		Registry.register(BuiltInRegistries.ITEM, id("test_skill"), TEST_SKILL);
		Registry.register(BuiltInRegistries.ITEM, id("test_passive"), TEST_PASSIVE);
		// Inserted at the head of the factory list, so it wins over the SimpleSkill fallback.
		SkillSlots.registerSkillFactory(stack -> {
			if (stack.is(TEST_SKILL)) {
				return new TestSkill(stack);
			}
			if (stack.is(TEST_PASSIVE)) {
				return new ToggleTestSkill(stack);
			}
			return null;
		});
	}
}
