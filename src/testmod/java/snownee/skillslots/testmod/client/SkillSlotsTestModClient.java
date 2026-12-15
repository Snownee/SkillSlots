package snownee.skillslots.testmod.client;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import snownee.skillslots.client.SkillSlotsClient;
import snownee.skillslots.testmod.skill.TestSkill;
import snownee.skillslots.testmod.skill.ToggleTestSkill;

public final class SkillSlotsTestModClient {

	private SkillSlotsTestModClient() {
	}

	public static void init(IEventBus modEventBus) {
		modEventBus.addListener(SkillSlotsTestModClient::registerClientHandlers);
	}

	// Client handlers are looked up by the exact skill class, so both test skills need one.
	private static void registerClientHandlers(FMLClientSetupEvent event) {
		SkillSlotsClient.registerClientHandler(TestSkill.class, new TestSkillClientHandler<>());
		SkillSlotsClient.registerClientHandler(ToggleTestSkill.class, new TestSkillClientHandler<>());
	}
}
