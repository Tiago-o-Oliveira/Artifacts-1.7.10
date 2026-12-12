# Artifacts for Minecraft 1.7.10 (GTNH environment)

Unofficial backport of [Artifacts](https://github.com/ochotonida/artifacts) by ochotonida (MIT), based on the 1.16 branch.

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
