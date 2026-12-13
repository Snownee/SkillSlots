package snownee.skillslots.testmod.client;

import net.fabricmc.api.ClientModInitializer;
import snownee.skillslots.client.SkillSlotsClient;
import snownee.skillslots.testmod.skill.TestSkill;
import snownee.skillslots.testmod.skill.ToggleTestSkill;

public final class SkillSlotsTestModClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		// Client handlers are looked up by the exact skill class, so both test skills need one.
		SkillSlotsClient.registerClientHandler(TestSkill.class, new TestSkillClientHandler<>());
		SkillSlotsClient.registerClientHandler(ToggleTestSkill.class, new TestSkillClientHandler<>());
	}
}
