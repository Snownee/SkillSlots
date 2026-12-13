package snownee.skillslots.datagen;

import java.util.concurrent.CompletableFuture;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import snownee.skillslots.SkillSlots;

/**
 * NeoForge data generator. It runs with {@code gradlew runData} and writes into {@code src/main/generated}.
 */
public final class SkillSlotsDataGen {

	private SkillSlotsDataGen() {
	}

	public static void registerProviders(GatherDataEvent event) {
		DataGenerator generator = event.getGenerator();
		PackOutput packOutput = generator.getPackOutput();
		CompletableFuture<HolderLookup.Provider> registries = event.getLookupProvider();
		DataProvider.Factory<SkillSlotsLanguageProvider> language = output -> new SkillSlotsLanguageProvider(output);
		DataProvider.Factory<SkillSlotsRecipeProvider> recipes = output -> new SkillSlotsRecipeProvider(output, registries);
		generator.addProvider(event.includeClient(), language);
		generator.addProvider(event.includeServer(), recipes);
	}
}
