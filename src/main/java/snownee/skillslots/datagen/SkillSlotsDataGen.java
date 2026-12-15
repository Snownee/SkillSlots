package snownee.skillslots.datagen;

import java.util.concurrent.CompletableFuture;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.data.event.GatherDataEvent;

/**
 * NeoForge data generator. It runs with {@code gradlew runData} and writes into {@code src/main/generated}.
 */
public final class SkillSlotsDataGen {

	private SkillSlotsDataGen() {
	}

	public static void registerProviders(GatherDataEvent.Client event) {
		DataGenerator generator = event.getGenerator();
		PackOutput packOutput = generator.getPackOutput();
		CompletableFuture<HolderLookup.Provider> registries = event.getLookupProvider();
		generator.addProvider(true, new SkillSlotsLanguageProvider(packOutput));
		generator.addProvider(true, new SkillSlotsRecipeProvider(packOutput, registries));
	}
}
