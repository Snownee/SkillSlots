package snownee.skillslots.datagen;

import java.util.concurrent.CompletableFuture;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.SingleItemRecipeBuilder;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import snownee.kiwi.recipe.ModuleLoadedCondition;
import snownee.skillslots.SkillSlots;
import snownee.skillslots.SkillSlotsModule;

public class SkillSlotsRecipeProvider extends RecipeProvider {

	public SkillSlotsRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
		super(output, registriesFuture);
	}

	@Override
	public void buildRecipes(RecipeOutput output) {
		// The recipe belongs to an optional module, so it is only loaded when that module is enabled
		RecipeOutput conditionalOutput = output.withConditions(new ModuleLoadedCondition(SkillSlots.id("slot_unlock_recipe")));
		SingleItemRecipeBuilder.stonecutting(Ingredient.of(Items.ECHO_SHARD), RecipeCategory.MISC, SkillSlotsModule.UNLOCK_SLOT.get())
				.unlockedBy(getHasName(Items.ECHO_SHARD), has(Items.ECHO_SHARD))
				.save(conditionalOutput, SkillSlots.id("slot_unlock"));
	}
}
