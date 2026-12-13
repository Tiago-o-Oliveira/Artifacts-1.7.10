# Artifacts for Minecraft 1.7.10 (GTNH environment)

Unofficial backport of [Artifacts](https://github.com/ochotonida/artifacts) by ochotonida (MIT), based on the 1.16 branch. Backported to 1.7.10 by Claude (Anthropic) for Tiago Oliveira's modpack.

* Requires **Baubles Expanded (GTNH build)**. Artifacts are worn in Baubles Expanded slots:
  head -> `head`, necklaces -> `amulet`, belts -> `belt`, gloves -> `gauntlet` (2 slots), shoes -> new `feet` type,
  whoopee cushion -> `charm`. Types and minimum slot counts are configurable (`config/artifacts.cfg`, `slots`).
* Optional: **Et Futurum Requiem** (lanterns, barrels, smokers, blast furnaces... in campsites; iron nuggets,
  netherite and gilded blackstone in campsite loot).
* Uses mixins (UniMixins / GTNHMixins).

## Content
All 40 items of Artifacts 1.16: 34 wearable artifacts, the umbrella, everlasting beef / eternal steak and the mimic
spawn egg. Mimics, underground campsites, artifact loot in chests (configurable per ChestGenHooks category,
including the YUNG backports' categories), everlasting beef from cows, worn models on players, first person gloves.

## 1.7.10 differences
* Feral Claws: 1.7.10 has no attack speed, so they shorten the target's invulnerability after your melee hits.
* Flippers / Helium Flamingo / Charm of Sinking / Aqua-Dashers are emulated (no swim state in 1.7.10).
* Villager Hat halves emerald prices (configurable) instead of raising reputation.
* Campsite "campfires" are torches; there is no slow falling effect, the umbrella reduces gravity directly.
* No cooldown overlay: everlasting food shows its cooldown as a durability bar.

## Twilight Forest boss artifacts (0.2.0)

When Twilight Forest is installed, each boss drops an artifact of its own on a player kill. These are original designs for this port, inspired by Reliquified Twilight Forest; none of that mod's code or art is used. Without Twilight Forest the items don't exist.

| Boss | Artifact | Slot | Effect |
|---|---|---|---|
| Naga | Naga Scale Girdle | belt | While sprinting: no knockback, and running into mobs damages them and throws them aside |
| Lich | Lich Phylactery | necklace | Out of combat (5 s), grows one shield heart every 30 s, up to 4 |
| Minoshroom | Minoshroom Horn | charm | Sprinting melee hits deal ×1.5 damage and toss the target |
| Hydra | Hydra Heart | charm | Regeneration II below 30% health; fire damage halved |
| Knight Phantoms (the last one) | Phantom Gauntlet | hands | +1 melee damage per hostile mob within 6 blocks, up to +4 |
| Ur-Ghast | Ur-Ghast Tear | charm | Immune to fireballs and ghast explosions; attackers catch fire |
| Alpha Yeti | Yeti Fur Boots | feet | Immune to Slowness, 30% faster on snow and ice, attackers get Slowness II |
| Snow Queen | Aurora Diadem | head | Night vision; a frost shell blocks one hit from a mob or projectile, then re-forms after 20 s |

All numbers, the drop chance and whether machine (fake-player) kills count are set in the `twilight` section of the config. Only the real Lich drops its phylactery (not its shadow clones), and only the last Knight Phantom drops the gauntlet.

## Thaumcraft and Witchery boss artifacts

The same idea for the bosses of Thaumcraft and Witchery. Each set only exists when its mod is installed, and each can be turned off in the `bosses` section of the config, together with the drop chance, fake-player kills and all the numbers below.

| Boss | Artifact | Slot | Effect |
|---|---|---|---|
| Eldritch Warden (Thaumcraft) | Eye of the Warden | necklace | Immune to Wither and Blindness; monsters that hit you get Weakness II for 4 s |
| Eldritch Golem (Thaumcraft) | Eldritch Golem Core | belt | 15% less damage taken, +50% knockback resistance |
| Crimson Praetor (Thaumcraft) | Crimson Praetor's Crest | head | Each kill grants Strength I and Regeneration I for 5 s |
| Taint Tendril giant (Thaumcraft) | Taint Tendril | hands | Melee hits poison the target (Poison II, 3 s); immune to poison |
| Lilith (Witchery) | Lilith's Pact | charm | Cheats death once every 10 min: back to 4 hearts with fire resistance |
| Death (Witchery) | Reaper's Cowl | head | Undead ignore you until you hit them; +30% damage to undead |
| Horned Huntsman (Witchery) | Huntsman's Horn | charm | +40% projectile damage; Speed I while holding a bow |
| Baba Yaga (Witchery) | Baba Yaga's Knot | belt | When a hit takes you below 25% health, teleports you up to 16 blocks away (60 s cooldown) |

## Thaumcraft aspects

With Thaumcraft installed, every artifact (including the boss sets) has its own aspects, so it can be scanned and broken down in the Alchemical Furnace. Turn this off with `thaumcraft.aspects` in the config.

## Building

Uses the GTNH RetroFuturaGradle template: run `./gradlew build`. GitHub Actions builds every push and pull request (the jar is attached to the run), and a version tag publishes a GitHub release.

## License

MIT, the same as the original Artifacts (see `LICENSE`). The textures of the Twilight Forest artifacts are new; four of them are recoloured from Artifacts' own sprites.

## Campsites and Lootr

Campsite chests are filled through their own loot category, `artifacts:campsite`. With the Lootr port installed, they become per-player Lootr chests, and every player gets an independent campsite roll. With Lootr installed, campsites use only chests (no barrels), because Lootr converts chests only. Option: `campsite.lootrChests`.

Campsite options in the `campsite` section of the config: `enabled`, `rarity` (one attempt per N chunks), `mimicChance` (chance a container is a mimic, default 0.3), `minY`/`maxY`, `oreChance`, `dimensions` and `biomeBlacklist`.
