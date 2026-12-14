package snownee.skillslots.datagen;

import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.core.HolderLookup;
import snownee.kiwi.datagen.KiwiLanguageProvider;
import snownee.skillslots.SkillSlots;

public class SkillSlotsLanguageProvider extends KiwiLanguageProvider {

	// Kiwi only generates empty placeholders for config descriptions, so the real texts live here
	private static final Map<String, String> CONFIG_DESCRIPTIONS = Map.of(
			"naturallyCharging", "Skill charges refill over time. Disable to only refill them by damaging mobs",
			"damageAcceleration", "Damaging mobs can speed up refilling",
			"interruptedOnHurt", "Cancel an in-progress skill use when the player takes damage",
			"interruptedOnInput", "Cancel an in-progress skill use when the player moves or clicks",
			"playChargeCompleteSound", "Play a sound when a skill finishes charging",
			"playerCustomizable", "Allow players to change their skill slots on their own",
			"slots.maxSlots", "Maximum number of skill slots a player can unlock",
			"slots.beginnerSlots", "Number of skill slots a new player starts with",
			"modules.slot_unlock_recipe", "Whether the stonecutting recipe turning an echo shard into a slot unlock is loaded");

	public SkillSlotsLanguageProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
		super(output, registriesFuture);
	}

	@Override
	protected void postGenerate(HolderLookup.Provider lookup, TreeMap<String, String> map) {
		CONFIG_DESCRIPTIONS.forEach((path, description) -> map.put(SkillSlots.ID + ".config." + path + ".desc", description));
	}
}
