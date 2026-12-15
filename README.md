# Skill Slots

Skill Slots is a [NeoForge](https://neoforged.net/) mod for Minecraft **26.1** that adds player skill slots for
item-based skills. Any item with a right-click function can become a skill: put it in a slot, press the bound key and
use it without holding it in your hand. Mod authors can register their own skill implementations in Java.

## Requirements

| Requirement    | Version                   |
|----------------|---------------------------|
| Minecraft      | 26.1.2                    |
| NeoForge       | 26.1.2 or newer           |
| [Kiwi]         | 26.0 or newer, NeoForge   |
| Java           | 25                        |

[JEI] is optional and only adds recipe-viewer integration.

[Kiwi]: https://modrinth.com/mod/kiwi
[JEI]: https://modrinth.com/mod/jei

## Using skill slots

- **Skill Selection** is opened with `R` by default (rebindable under *Controls > Skill Slots*). It shows the skill
  dial: click a skill or press its *Use Skill N* key to activate it. The *Use Skill 1-4* keys are unbound by default.
- **Change skills** is opened with `Sneak + R` or by clicking an empty unlocked slot in the dial. This is disabled when
  `playerCustomizable` is set to `false` in the config.
- Only items in the `skillslots:skill` item tag can be placed into a skill slot. The default tag contains ender pearls,
  goat horns, potions, flint and steel, fire charges, wind charges, shears, snowballs, eggs, ender eyes and experience
  bottles.
- A player starts with `slots.beginnerSlots` slots (`0` by default) and can unlock up to `slots.maxSlots` (`3` by
  default, at most 4) with **Slot Unlock** items. By default one is obtained by stonecutting an echo shard; set
  `modules.slot_unlock_recipe` to `false` to remove that recipe. Tiered unlock items must be used in order, while
  *Force applying* variants (available in the creative inventory) ignore the order.
- Skills that can be toggled (passive skills) are switched on and off instead of being used.
- Custom skills that define a charge duration fill up over time, and faster when the player damages mobs. The dial shows
  the charge progress, or the item cooldown for the default item skill.
- Using a skill that has a use duration takes a moment. With `interruptedOnInput` enabled, starting to walk, jump or
  press the left/right mouse button during that moment interrupts the skill, and so do moving or clicking while the
  dial is open. While it is disabled, the dial closes as soon as such a skill is used.

## Commands

All commands require permission level 2.

| Command                                          | Description                                         |
|--------------------------------------------------|-----------------------------------------------------|
| `/skillslots fill [<targets>]`                   | Fill the charge progress of all skills.             |
| `/skillslots empty [<targets>]`                  | Reset the charge progress of all skills.            |
| `/skillslots level add <targets> <level>`        | Add unlocked slots, clamped to the configured range.|
| `/skillslots level set <targets> <level>`        | Set the number of unlocked slots.                   |

## Configuration

The config file is `config/skillslots-common.yaml`:

```yaml
modules:
  slot_unlock_recipe: true
naturallyCharging: true
damageAcceleration: 1.0
interruptedOnHurt: false
interruptedOnInput: false
playChargeCompleteSound: true
playerCustomizable: true
slots:
  maxSlots: 3
  beginnerSlots: 0
```

| Option | Description |
|--------|-------------|
| `modules.slot_unlock_recipe` | Whether the stonecutting recipe turning an echo shard into a slot unlock is loaded. |
| `naturallyCharging` | Skill charges refill over time. Disable to only refill them by damaging mobs. |
| `damageAcceleration` | How much damaging mobs speeds up refilling (`0`-`10`). |
| `interruptedOnHurt` | Cancel an in-progress skill use when the player takes damage. |
| `interruptedOnInput` | Cancel an in-progress skill use when the player walks, jumps or clicks. When disabled, the dial closes right after a skill with a use duration is used. |
| `playChargeCompleteSound` | Play a sound when a skill finishes charging. |
| `playerCustomizable` | Allow players to change their skill slots on their own. |
| `slots.maxSlots` | Maximum number of skill slots a player can unlock (`1`-`4`). Requires a level restart. |
| `slots.beginnerSlots` | Number of skill slots a new player starts with (`0`-`4`). Requires a level restart. |

## Adding items to the skill tag

Items become usable in skill slots by being added to the `skillslots:skill` item tag. A datapack adds entries with a
file at `data/skillslots/tags/item/skill.json`:

```json
{
  "replace": false,
  "values": [
    "minecraft:diamond",
    "mymod:my_skill"
  ]
}
```

Items using the default skill implementation inherit the item's own right-click behaviour, cooldown and use duration.

## Customizing the default item skill

The default skill reads its options from the `skillslots:skill` data component. Every option is an override: an item
without the component behaves exactly like the plain item, and an item with it keeps the default for every option it
does not set.

```mcfunction
/give @s minecraft:diamond[skillslots:skill={use_duration:20,icon_scale:1.5,can_be_toggled:true,charge_complete_sound:"minecraft:entity.player.levelup"}]
```

| Key | Type | Description |
|-----|------|-------------|
| `use_duration` | int | Ticks the skill takes to use once activated. Defaults to the item's own use duration (instruments and throwable potions default to `0`); `0` activates instantly. |
| `icon_scale` | float | Multiplier for the item icon scale in the dial. |
| `alternative_amount` | int | Number shown in the corner of the dial instead of the stack size. |
| `can_be_toggled` | boolean | Makes the skill a passive skill the player can toggle on and off. |
| `charge_complete_sound` | string | Sound event played when the skill finishes charging. Use an empty string to mute it. |

While a skill is being used, the item also carries the `skillslots:using` component, so other mods can tell a skill
use from a normal one (`SkillUsage.isUsing(stack)`). It is a transient marker: it is synced to the client but never
saved to disk.

## KubeJS

KubeJS scripts for the skill slots API. The example lives in `kubejs/server_scripts/`:

```js
// Make your item placeable in skill slots
ServerEvents.tags('item', event => {
    event.get('skillslots:skill').add('minecraft:diamond')
})

// If the item already has a right-click function, the skill works as-is
ItemEvents.rightClicked('minecraft:diamond', event => {
    event.player.tell('You right clicked a diamond!')
    // Cooldown, works
    event.player.addItemCooldown(event.item, 60)
})

// This event will also be called when using the skill
BlockEvents.rightClicked(event => {
    event.player.tell('You right clicked a block!')
})

// How to access a player's skill slots
ItemEvents.rightClicked('minecraft:emerald', event => {
    let handler = Java.loadClass('snownee.skillslots.SkillSlotsHandler').of(event.player)

    // Item data is stored in data components; this parses an item with the skillslots:skill component
    // add `can_be_toggled: true` to make your skill work as a passive skill
    let diamond = Item.of('minecraft:diamond[skillslots:skill={use_duration:20,icon_scale:1.5,charge_complete_sound:"minecraft:entity.player.levelup"}]')

    // In config, you can disable the player ability to change skills
    // Here is an example to change the skill through KubeJS
    handler.setItem(0, diamond)

    // Example of checking if the player has a skill that can be toggled and currently activated
    let index = handler.findActivatedPassiveSkill(skill => skill.item.id === 'minecraft:diamond')
    if (index !== -1) {
        let skill = handler.skills.get(index)
        event.player.tell(skill.item.id)
    }
})
```

## Writing a custom skill

Skills are registered with a factory that turns an `ItemStack` into a `Skill`. The factory list is checked in order and
a custom factory is inserted at the front, so it wins over the built-in `SimpleSkill` fallback. Register it from your mod
constructor, and register the item it belongs to in a `RegisterEvent`:

```java
@Mod("mymod")
public final class MyMod {
	public static final Identifier MY_SKILL_ID = Identifier.fromNamespaceAndPath("mymod", "my_skill");
	public static Item mySkill;

	public MyMod(IEventBus modEventBus) {
		modEventBus.addListener(MyMod::registerItems);
		// Return null for stacks this factory does not handle
		SkillSlots.registerSkillFactory(stack -> stack.is(mySkill) ? new MySkill(stack) : null);
	}

	private static void registerItems(RegisterEvent event) {
		event.register(Registries.ITEM, helper -> {
			mySkill = new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, MY_SKILL_ID)));
			helper.register(MY_SKILL_ID, mySkill);
		});
	}
}
```

A skill extends `Skill` (or `SimpleSkill` to reuse the right-click logic) and overrides the behaviour it needs:

```java
public final class MySkill extends Skill {
	public MySkill(ItemStack item) {
		super(item);
	}

	@Override
	public int getChargeDuration(Player player) {
		return 100; // ticks needed to charge the skill; 0 means no charging
	}

	@Override
	public int getUseDuration() {
		return 20; // ticks the skill takes to use once activated
	}

	@Override
	public boolean canUse(Player player) {
		return super.canUse(player) && !player.getCooldowns().isOnCooldown(item);
	}

	@Override
	public void finishUsing(Player player, int slot) {
		player.getCooldowns().addCooldown(item, 200);
		if (!player.level().isClientSide()) {
			player.addEffect(new MobEffectInstance(MobEffects.SPEED, 200, 1));
		}
	}
}
```

`SimpleSkill` reads the `skillslots:skill` component for the use duration, the toggle flag, the charge complete sound
and the dial rendering. Other skills can read the same component with `SkillData.of(item)`.

Other methods of interest:

| Method | Description |
|--------|-------------|
| `startUsing` / `abortUsing` | Called when the skill starts or is cancelled before it finishes. |
| `canBeToggled` / `onToggled` | Turn the skill into a passive skill and handle its on/off state. |
| `getChargeSpeed` | Multiplier applied to charge progress each tick. |
| `isConflicting` | Return `true` to prevent two skills from being placed in slots at the same time. |
| `getChargeCompleteSound` | Sound played when the charge completes; return `null` to mute it. |
| `getUseSound` | Sound played when the skill starts being used; defaults to `use_short` for skills with a use duration of at most 20 ticks and `use_long` above that, while skills without a use duration stay silent. Return `null` to mute it. |
| `getDisplayNameInternal` / `getActionDescription` | Name shown in the dial and its action tooltip. |

Every skill class also needs a client handler, looked up by the exact skill class. It draws the icon in the dial and
picks the dial color, and is registered on the client from a mod bus listener such as `FMLClientSetupEvent`:

```java
public final class MyModClient {
	public static void init(IEventBus modEventBus) {
		modEventBus.addListener(MyModClient::registerClientHandlers);
	}

	private static void registerClientHandlers(FMLClientSetupEvent event) {
		SkillSlotsClient.registerClientHandler(MySkill.class, new SkillClientHandler<MySkill>() {
			@Override
			public void renderGUI(MySkill skill, GuiGraphicsExtractor graphics, float xCenter, float yCenter, float scale,
					float alpha, int textColor, MutableInt textYOffset) {
				if (alpha <= 0.3F) {
					return;
				}
				graphics.pose().pushMatrix();
				graphics.pose().translate(xCenter, yCenter - 6 * (1 + 0.125f * scale));
				graphics.pose().scale(1.5F + scale * 0.25F, 1.5F + scale * 0.25F);
				graphics.pose().translate(-8, -8);
				graphics.item(Minecraft.getInstance().player, skill.item, 0, 0, 0);
				graphics.pose().popMatrix();
			}

			@Override
			public void pickColor(MySkill skill, IntUnaryOperator saturationModifier) {
				skill.color = saturationModifier.applyAsInt(ClientProxy.pickItemColor(skill.item, skill.color));
			}
		});
	}
}
```

This class must only be loaded on a physical client, so call `init` from a physical-client check in your mod
constructor, for example `FMLEnvironment.getDist() == Dist.CLIENT`.

The skill slots of a player are accessible through `SkillSlotsHandler.of(player)`: `skills` holds the registered skill
instances, `toggles` the activated passive skills, `getContainerSize()` the number of unlocked slots, and `getItem` /
`setItem` read and write the items in the slots. `findActivatedPassiveSkill(predicate)` returns the slot of the first
activated passive skill matching the predicate.

> Complete examples of the Java API are in the development-only test mod, see
> [`SkillSlotsTestMod`](src/testmod/java/snownee/skillslots/testmod/SkillSlotsTestMod.java): `TestSkill` is an active
> skill with charging and a cooldown, `ToggleTestSkill` is a passive skill.

## Building

The project uses Gradle with ModDevGradle and requires Java 25.

```bash
./gradlew build        # builds the mod jar into build/libs
./gradlew runClient    # runs a development client with the bundled test mod
./gradlew runData      # regenerates recipes and language files into src/main/generated
```

The test mod in [`src/testmod`](src/testmod/) is only put on the classpath of the development runs; it is not part of
the released jar.
