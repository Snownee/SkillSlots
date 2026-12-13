package snownee.skillslots.datagen;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;
import snownee.kiwi.config.ConfigHandler;
import snownee.kiwi.config.ConfigUI;
import snownee.kiwi.config.KiwiConfigManager;
import snownee.kiwi.util.KUtil;
import snownee.skillslots.SkillSlots;

public class SkillSlotsLanguageProvider extends LanguageProvider {

	/**
	 * The hand-written translations that are merged into the generated file. They are the source of the
	 * texts that cannot be derived from the code.
	 */
	private static final String EXISTING_TRANSLATIONS = "/assets/%s/lang/en_us.existing.json".formatted(SkillSlots.ID);
	// Kiwi only generates empty placeholders for config descriptions, so the real texts live here
	private static final Map<String, String> CONFIG_DESCRIPTIONS = Map.of(
			"naturallyCharging", "Skill charges refill over time. Disable to only refill them by damaging mobs",
			"damageAcceleration", "Damaging mobs can speed up refilling",
			"interruptedOnHurt", "Cancel an in-progress skill use when the player takes damage",
			"interruptedOnInput", "Cancel an in-progress skill use when the player walks, jumps or clicks",
			"playChargeCompleteSound", "Play a sound when a skill finishes charging",
			"playerCustomizable", "Allow players to change their skill slots on their own",
			"slots.maxSlots", "Maximum number of skill slots a player can unlock",
			"slots.beginnerSlots", "Number of skill slots a new player starts with",
			"modules.slot_unlock_recipe", "Whether the stonecutting recipe turning an echo shard into a slot unlock is loaded");

	public SkillSlotsLanguageProvider(PackOutput output) {
		super(output, SkillSlots.ID, "en_us");
	}

	@Override
	protected void addTranslations() {
		putExistingTranslations();
		generateConfigEntries();
		CONFIG_DESCRIPTIONS.forEach((path, description) -> add(SkillSlots.ID + ".config." + path + ".desc", description));
	}

	private void putExistingTranslations() {
		try (InputStream is = Objects.requireNonNull(getClass().getResourceAsStream(EXISTING_TRANSLATIONS))) {
			JsonObject json = JsonParser.parseReader(new InputStreamReader(is)).getAsJsonObject();
			for (Entry<String, JsonElement> entry : json.entrySet()) {
				add(entry.getKey(), entry.getValue().getAsString());
			}
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	/**
	 * Generates the translation keys of the config screen the same way Kiwi does: the title of an option
	 * is the friendly name of its path, and every path prefix becomes a subcategory title.
	 */
	private void generateConfigEntries() {
		Set<String> categories = Sets.newHashSet();
		for (ConfigHandler handler : KiwiConfigManager.allConfigs) {
			if (!Objects.equals(handler.getModId(), SkillSlots.ID)) {
				continue;
			}
			for (ConfigHandler.Value<?> value : handler.getValueMap().values()) {
				if (value.getAnnotation(ConfigUI.Hide.class) != null) {
					continue;
				}
				List<String> path = Lists.newArrayList(value.path.split("\\."));
				String title = KUtil.friendlyText(path.removeLast());
				if (!path.isEmpty() && categories.add(String.join(".", path))) {
					add(SkillSlots.ID + ".config." + String.join(".", path), KUtil.friendlyText(path.getLast()));
				}
				add(value.translation, title);
			}
		}
	}
}
