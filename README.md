# Xcrate 0.2.1 — Paper 1.21.11

Target server: **Paper 1.21.11**  
Required Java: **21**  
Build tool: **Gradle 8.10.2**

## Build

Run this from the folder containing `build.gradle.kts`:

```bash
gradle --no-daemon clean build
```

The output JAR is `build/libs/Xcrate-0.2.1.jar`. The Paper API is a `compileOnly` dependency because the server provides it at runtime.

The build verifies that the main and test sources are present before compilation. `verifyOdds` runs only after `testClasses` and checks that `RewardOddsSelfTest.class` was actually produced, so a missing source file cannot silently result in an empty plugin JAR or a later `ClassNotFoundException`.

## Admin commands

- `/ccr` — Open the administration menu.
- `/ccr create <id>` — Create a crate.
- `/ccr setname <id> <name...>` — Set the crate's display name. `&` color codes are supported.
- `/ccr addreward <id> <chance>` — Add the item in your main hand with the given percent chance.
- `/ccr setchance <id> <index> <chance>` — Change a reward chance (indexes start at 1).
- `/ccr delreward <id> <index>` — Remove a reward.
- `/ccr key <id>` — Give yourself a key for that crate.
- `/ccr delete <id>` — Delete a crate and its configuration.

The reward menu also allows adding the held item at 1%, changing a selected reward's chance, and deleting it. Click the crate block after binding it in the manager menu.

## Implemented features

- Multi-crate administration GUI; crate list is paginated.
- Create, rename, configure, and delete multiple crates.
- Reward list and per-reward chance editor, plus a GUI layout editor for placing/removing decorative glass panes and choosing their color.
- Add rewards from the administrator's held item. Items are cloned and saved through Bukkit's `ItemStack`/configuration serialization so standard metadata such as display name, lore, enchantments, and CustomModelData is retained.
- Configurable rarity thresholds in `config.yml` (`rarity-thresholds`). Invalid threshold ordering falls back to the built-in defaults.
- Strict decimal chance-total validation: the total of configured rewards cannot exceed 100%. Unused percentage is an explicit no-reward outcome.
- Crate-specific keys marked with PersistentDataContainer; a key opens only its matching crate and one key is consumed per valid opening.
- Opening animation, reward preview, sound, and selectable particle effects.
- Block binding with duplicate-location detection and support for the previous comma-separated location format.
- Managed GUI click/drag protection, configuration persistence, and reward `ItemStack` cloning.

## ItemsAdder compatibility

`ItemsAdder` is declared as a soft dependency so Xcrate can load without it. ItemsAdder items held by an administrator are saved through Bukkit's `ItemStack` serialization; custom item metadata that is represented by Bukkit metadata/PersistentDataContainer should be retained. This is best-effort compatibility, not a dedicated ItemsAdder API adapter. ItemsAdder furniture/custom-block recognition is not implemented, so bind its placed block only if Paper exposes it as a normal clicked block.

## Current limits

- Each crate supports up to 21 rewards in this version because the reward GUI has 21 reward slots.
- Rarity is derived from the chance of each individual reward; the thresholds are configurable, but rarity labels do not alter the random probability.
- The project has not been started inside a live Paper server in this environment. Build success does not replace testing GUI flows, key use, ItemsAdder items, and storage on the target server.

## Local odds smoke test

This check does not require Paper or Gradle:

```bash
./scripts/test-odds.sh
```

It compiles the pure percentage-selection helper and its self-test with the installed JDK, then checks boundary cases and a seeded 200,000-roll distribution.

## GitHub Actions build

The workflow uses Temurin Java 21 and Gradle 8.10.2. It checks the checked-out source layout, runs `gradle --no-daemon clean build`, inspects the generated JAR for the plugin entry point and resources, and uploads `Xcrate-0.2.1.jar` as the `Xcrate-Paper-1.21.11` artifact.
