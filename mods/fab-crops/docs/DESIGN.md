# Fab Crops: design

Fab Crops is a crop breeding mod for NeoForge 1.21.1. It is inspired by [CropsNH](https://github.com/GTNewHorizons/CropsNH) but is not a copy of it: plants carry real genomes with dominant and recessive alleles.

Each section is marked **Built**, **Planned** (agreed, not built) or **Open** (not decided).

## Principles

- New seeds come only from breeding. There are no recipes and no loot for them. The starting crops are vanilla crops.
- All content and balancing must be configurable through JSON, so that the mod fits into a modpack. KubeJS must be able to add, change and remove it.
- Code, configuration and in-game text are in English.
- CropsNH is licensed under LGPL-3.0. Do not copy its code or textures.

## Genome

**Built:** the genes, their alleles, the expressed values, and the effects of Growth on speed, Yield on the amount (see [Growth and harvest](#growth-and-harvest)) and Fertility on breeding (see [Breeding](#breeding)), and the effects on water and nutrient demand (see [Soil values](#soil-values)). **Planned:** all other effects in the last column.

A plant has six genes. Each gene has two alleles, one from each parent.

| Gene | ID | Values | Dominant | Recessive | Effect |
|---|---|---|---|---|---|
| Growth | `growth` | 1–10 | 1–7 | 8–10 | Grows faster, raises nutrient demand |
| Yield | `yield` | 1–10 | 1–7 | 8–10 | More items per harvest, raises nutrient demand |
| Fertility | `fertility` | 1–10 | 1–7 | 8–10 | Higher chance of successful crossbreeding, with one parent or two |
| Resilience | `resilience` | 1–10 | 1–7 | 8–10 | Resists weeds, tolerates the wrong climate and little water |
| Climate | `climate` | `cold`, `temperate`, `hot` | `temperate` | `cold`, `hot` | Decides in which biomes the plant grows best |
| Trait | `trait` | see below | `none` | all others | A special property, gained only by mutation |

### Expressed value

The expressed value is the one that takes effect.

Number genes:

| Alleles | Example | Expressed | Rule |
|---|---|---|---|
| Dominant + dominant | `[4 \| 6]` | 6 | The higher one |
| Dominant + recessive | `[5 \| 9]` | 5 | The dominant one; the recessive one stays hidden |
| Recessive + recessive | `[8 \| 10]` | 9 | The average, rounded down |

A value above 7 therefore needs two recessive alleles.

- **Climate:** `cold` and `hot` show only when purebred. Every mixed pair expresses `temperate`.
- **Trait:** a trait shows only when purebred. Every mixed pair expresses `none`.

The two alleles are kept in ascending order, because it does not matter which parent gave which one. `[9, 5]` and `[5, 9]` are the same.

A plant is *purebred* for a gene when both alleles are equal, otherwise it is a *hybrid*.

### Traits

| Trait | ID | Effect (planned) |
|---|---|---|
| Nocturnal | `nocturnal` | Grows faster at night and slower by day |
| Luminous | `luminous` | The plant emits light |
| Double Harvest | `double_harvest` | Chance of a double harvest |
| Frugal | `frugal` | Lower nutrient demand (**built**) |

### Derived values

These are not genes and are not inherited.

- **Nutrient demand** (**built**): Growth + Yield, lowered by Frugal. It stops one perfect plant from being the best choice everywhere.
- **Dry** and **Underfed** (**built**): the plant lacks water or nutrients and grows slower. See [Soil values](#soil-values).
- **Infested** (**built**): weeds have attacked the plant. See [Weeds](#weeds).

## Crop sticks

**Built.**

- Placed crop sticks are four vertical sticks. Seeds are planted in these.
- Using a second crop sticks item on empty sticks adds the crossbars. These *crossed* sticks (block state `crossed=true`) are for crossbreeding and cannot be planted by hand. They drop two items. **Open:** that crossed sticks cannot be planted by hand is an assumption the user has not confirmed.
- Crop sticks stand on every block in the block tag `fabcrops:crop_sticks_placeable_on`. The default is farmland and everything in `#minecraft:dirt`, because later trees grow on grass and dirt.
- Breaking them takes 1 second with any axe, so that nobody breaks them by accident. By hand or with other items it takes 3 seconds (settings `axe_break_seconds` and `other_break_seconds`). The tier and enchantments of the axe make no difference, and they always drop.
- Each crop has its own list of soils. If the soil below a plant changes to one that the crop does not accept, the plant falls out and the sticks stay.
- A vanilla crop planted directly on farmland stays a vanilla plant without a genome.

### Spade

**Built.** The Spade takes a plant out without breaking the sticks, so that their soil values are kept.

- Used on a plant: gives its seed and, if it is ripe, a full harvest. The sticks stay.
- Used on empty crossed sticks: they become simple sticks and give back the second crop sticks item.
- It costs one iron ingot and two sticks and lasts as long as other iron tools (250 uses).
- Every item in the item tag `fabcrops:spades` works like it.

## Soil values

**Built.** Crop sticks, simple and crossed, store **Moisture** and **Nutrients** from 0 to 100. New sticks start at 0. The values stay when the plant is harvested or changed, and are lost only when the sticks are broken.

Plants never die from bad supply. They only grow slower. Only growing plants use up the values, ripe ones do not.

**Moisture**

- Fully wet farmland and rain fill it up at each growth tick.
- A growing plant uses 5 per minute.
- At 0 the plant is *Dry* and grows at half speed. Each point of expressed Resilience gives back 5 % of the normal speed, so Resilience 10 needs no water.

**Nutrients**

- The ground covers a nutrient demand of 6 for free. This is enough for all crops with their default genome, so beginners need no fertilizer. New crop files must keep to this: a game test checks it.
- Each point of demand above that uses 0.15 per minute. Growth 10 with Yield 10 needs about 5 per harvest of a crop with 480 seconds.
- At 0, a plant with a demand above 6 is *Underfed* and grows at half speed.
- More Nutrients do not make a plant grow faster than normal. Speed comes only from Growth and [growth accelerators](#growth-accelerators). The user considered a growth bonus for well-fed plants and decided against it, so that Growth stays worth breeding.
- Frugal lowers the demand by 4.

**Items.** Bone meal gives 25 Nutrients and does not make the plant grow at once. A water bucket gives 100 Moisture, a water bottle 35. Full sticks do not use up the item.

**Data maps**, which data packs can extend:

- `data/fabcrops/data_maps/item/soil_additives.json`: what items add, for example `"minecraft:bone_meal": { "nutrients": 25 }`. `moisture` is possible too. Of the potions, only water works.
- `data/fabcrops/data_maps/block/natural_nutrients.json`: the demand that a block covers for free, if it is not the default of 6. Rich Soil Farmland of Farmer's Delight has 10.

Jade shows both values, with a red "Dry" or "Underfed" if the plant grows slower. The ETA assumes that the supply stays as it is.

**Open:** filling the sticks with pipes, hoppers or dispensers, and showing wet sticks in the world.

## Subsoil and biome

**Planned.** Besides the soil, some crops can also require a **subsoil** and a **biome**. Both are optional; a crop without them grows everywhere as today.

- **Subsoil:** the block below the soil, that is two blocks below the plant. Example: a crop that needs farmland with a certain ore below it.
- **Biome:** the biome in which the crop can grow.

**Open:**

- The names and format in the crop file. Proposal: `subsoil` like `soil` (a block, a list of blocks, or a `#tag`) and `biome` as a biome, a list of biomes, or a biome `#tag`.
- What happens when a requirement is not met: the plant falls out like with a wrong soil, or it stays and does not grow.
- Whether the child of crossbreeding must meet them, as it must with the soil (see [Breeding](#breeding)).
- How the biome requirement relates to the Climate gene, which decides in which biomes a plant grows *best*.
- What Jade and the Crop Analyzer show about them.
- When they are built in the roadmap.

## Seeds

**Built.**

- A seed with the default genome of its crop is the normal item from the crop's `seed` field, for example a vanilla potato. Crop sticks return it even if the plant came from an `fabcrops:seed`. The user considered always giving `fabcrops:seed` and decided against it.
- Every other seed is the item `fabcrops:seed`. Crops without a `seed` field, which can only be bred, always use it.
- All crops share this one item, because data packs cannot add items. The component `fabcrops:crop` stores the crop and `fabcrops:genome` stores the genome. Without a genome, the seed has the default genome of its crop.
- Example for commands: `fabcrops:seed[fabcrops:crop="fabcrops:potato"]`.
- It can only be planted in crop sticks. It cannot be eaten or used like the vanilla item.
- The tooltip of every item that plants a crop shows its genome, with the expressed value and both alleles per gene. This includes the seeds of vanilla and other mods, which show the default genome.
- Seeds of the same crop with equal genomes stack.

**Look.** Every crop must look different:

1. The texture `assets/<namespace>/textures/item/seed/<name>.png` is used if a mod or resource pack has one. No model file is needed.
2. Otherwise the crop's icon is drawn on a seed bag. The icon is the `icon` item of the crop, or the `seed` item if there is no `icon`.

Planned: own textures for the crops of this mod.

**EMI and creative tab.** The creative tab "Fab Crops" lists one seed for each crop, and EMI takes its list from there. EMI treats all seeds of a crop as the same thing, whatever their genome is.

## Growth and harvest

**Built.**

- A plant needs the `growth_seconds` of its crop to ripen at Growth 1. Each further point of expressed Growth adds 25 % speed (Growth 10: 3.25 times as fast).
- Progress is added in growth ticks, every 40 game ticks (2 seconds, setting `tick_interval`), so nothing ripens faster than one growth tick. Plants grow only in loaded chunks. Nothing about growth is random, so the remaining time is exact.
- **Chances are per 5 seconds:** breeding, weed spawn and weed spread are set as chances per 5 seconds. Each growth tick rolls the share of that chance that fits its length (1 − (1 − chance)^(interval / 100)), so a different `tick_interval` does not make them more or less frequent. The user chose the shorter interval so that growth accelerators can make plants ripe in 2 seconds.
- Right-click harvests a ripe plant. The plant stays, keeps its genome and starts again at 0 %.
- The harvest gives the `harvest` items of the crop. Each point of expressed Yield above 1 adds 25 %. Fractions are the chance of one more item.
- A harvest never gives an extra seed. Plants are multiplied only with crossed crop sticks, see [Breeding](#breeding). For crops whose product is also their seed, such as the potato, the product still plants the crop with its default genome.
- Breaking the sticks, or losing the soil, always returns the seed of the plant. If the plant is ripe, it also gives a full harvest. A bred plant is therefore never lost.
- The `harvest` items never have a genome.
- Jade shows the plant instead of the crop sticks: the seed of the plant as icon and the crop name as title, for example "Potato Seeds". Empty sticks show as "Crop Sticks". The first line is `Progress: X% (ETA: Y sec.)`, or `Progress: 100% (Ripe)` with "Ripe" in green. The server sends these values, so Jade must also be installed on a dedicated server.

**Pace** (0.24.0): the user found the first values too tedious and chose faster ones: growth times at 40 % of before (vanilla crops 480 s instead of 1200 s), Growth and Yield 25 % per point instead of 15 %, breeding 3 % per Fertility point instead of 1 %, mutation chances doubled, fertilizer cost 15 instead of 25, half the weed spawn chance and mulch for 60 instead of 20 minutes. The growth times of the MA tiers below are part of this decision.

**Open:** whether plants need light.

### Growth accelerators

**Built** (0.29.0). Blocks below the soil make a plant grow faster. They are the endgame of growth speed: a tier 1 crop with Growth 10 over a full column of all six MA accelerators ripens in 2 seconds, a tier 5 crop in 4.

- **Which blocks:** the data map `data/fabcrops/data_maps/block/growth_accelerators.json` gives each block its `bonus` (0.5 is +50 % speed), its `range` in blocks and its `max_count` (default 9), so modpacks and KubeJS can add their own. Fab Crops fills it with the six Growth Accelerators of MA, each with the condition that MA is loaded. Fab Crops brings no accelerator of its own; without MA there are none unless a modpack adds some.
- **Which count:** every accelerator in the column below the soil counts if the soil is within its range above it (the block right below the soil is 1 away). Gaps in the column do not matter. Of each kind, only the `max_count` nearest to the soil count, so at most 9 of each tier.
- **Effect:** the bonuses of all counting accelerators are added up and multiply the speed from Growth: speed = Growth factor × (1 + sum of bonuses).
- **Every tier is worth the same step:** a full column up to a tier (9 of it and of every tier below) makes a plant about 2.05 times as fast as a full column up to the tier below. An additive bonus that is equal for all tiers was rejected, because the higher tiers then saved only a few seconds.

  | MA accelerator | Range | Bonus per block | Full column up to this tier |
  |---|---|---|---|
  | Inferium | 9 | +11.65 % | 2.05 × |
  | Prudentium | 18 | +23.86 % | 4.2 × |
  | Tertium | 27 | +48.87 % | 8.6 × |
  | Imperium | 36 | +100.09 % | 17.6 × |
  | Supremium | 45 | +205.01 % | 36 × |
  | Awakened Supremium | 54 | +419.93 % | 73.8 × |

  The ranges are those of MA, so a full column is 9 of each tier, the lower tiers nearest to the soil. The calculation is in the Claude Sheet "Fab Crops growth accelerators vs Mystical Agriculture".
- **Rounding:** progress from 0.9999 counts as ripe, so a target of exactly one growth tick does not need a second one through a rounding error.
- **Supply:** an accelerated plant uses Moisture and Nutrients faster by the same factor, so it needs as much water and fertilizer per harvest as without accelerators.
- **Jade** shows the bonus as a percentage, for example `Acceleration: +7285%`, if there is one.
- Mechanics of other mods that give extra random ticks (MA's accelerator itself, the Lilypad of Fertility of Reliquary) do nothing to crop sticks, which have no random tick. Only the data map counts.

**Open:** whether the Crop Analyzer shows the acceleration.

The numbers that apply to all crops are in `data/fabcrops/fabcrops/settings/default.json`:

```json
{
  "crop_sticks": { "axe_break_seconds": 1, "other_break_seconds": 3 },
  "growth": { "tick_interval": 40, "speed_per_point": 0.25 },
  "harvest": { "yield_per_point": 0.25 },
  "soil": {
    "moisture_use_per_minute": 5,
    "dry_growth_multiplier": 0.5,
    "dryness_resistance_per_resilience": 0.05,
    "natural_nutrients": 6,
    "nutrient_use_per_demand_per_minute": 0.15,
    "underfed_growth_multiplier": 0.5,
    "frugal_demand_reduction": 4
  },
  "breeding": {
    "chance_per_fertility": 0.03,
    "fertilizer_cost": 15,
    "fertilizer_mutation_multiplier": 2
  },
  "mutation": { "chance": 0.1, "trait_chance": 0.01, "increase_chance": 0.5 }
}
```

## Crop files

**Built.** One JSON file per crop in `data/<namespace>/fabcrops/crop/<name>.json` (a data pack registry that is synced to the client):

```json
{
  "seed": "minecraft:potato",
  "plant": "minecraft:potatoes",
  "soil": "#fabcrops:soil/farmland",
  "growth_seconds": 480,
  "harvest": [
    { "item": "minecraft:potato", "count": 2 },
    { "item": "minecraft:poisonous_potato", "count": 0.02 }
  ],
  "genome": {
    "growth": [2, 3],
    "yield": [3, 2],
    "fertility": [2, 2],
    "resilience": [4, 3],
    "climate": ["temperate", "temperate"],
    "trait": ["none", "none"]
  }
}
```

- `seed` (optional): the item from vanilla or another mod that plants the crop with its default genome. Leave it out for crops that can only be bred.
- `icon` (optional): the item that pictures the crop on its seed bag. The default is `seed`.
- `plant`: the block whose model the planted crop uses. If it has an `age` property, the plant changes its look while it grows.
- `soil`: a block, a list of blocks, or a `#tag`.
- **Planned:** an optional subsoil and biome requirement, see [Subsoil and biome](#subsoil-and-biome).
- `growth_seconds`: the time from planting to ripe at Growth 1.
- `harvest`: the items a ripe plant gives, without seeds. `count` is the average amount at Yield 1 and can be a fraction.
- `genome`: the genes of a seed that was not bred. `climate` and `trait` are optional.
- `tier` (optional, default 1): the step of the crop in its [families](#crop-families). It orders the EMI view of a family and, for the crops of Mystical Agriculture, names the farmland they grow on; it does not limit which crops a family gives.
- `requires` (optional, in the format of the [crossbreeding recipes](#new-crops-through-crossbreeding)): the genes both parents need for this crop to come from a family.

The starting crops are potato, carrot, wheat, beetroot and dandelion. They have low, dominant values. High values come from mutation.

The name of a crop is the translation of `crop.<namespace>.<name>` in a language file. Without one, it is made from the file name: `iron_wheat` becomes "Iron Wheat Seeds".

Crops, crossbreeding recipes and settings are read when a world is loaded. `/reload` does not change them.

### Crops of other mods

**Built.** A crop file for another mod is in that mod's namespace and starts with a condition, so that it is skipped when the mod is missing. Without the condition, the unknown items would stop the world from loading.

```json
"neoforge:conditions": [
  { "type": "neoforge:mod_loaded", "modid": "farmersdelight" }
]
```

Soils of other mods are in the soil tags with `"required": false`.

Farmer's Delight is the first supported mod, with cabbage, tomato, onion and rice in `data/farmersdelight/fabcrops/crop/`. They also grow on its Rich Soil Farmland.

Limits:

- Only the model of the named `plant` block is drawn. Rice is two blocks high in Farmer's Delight, so its upper part with the grains is missing here.
- Rules in the code of the other mod do not apply. Rice grows on farmland instead of in water, and tomatoes do not climb ropes.

### Mystical Agriculture

**Built** (0.22.0). Fab Crops takes over the crops of Mystical Agriculture (MA). This opens many more resources to breeding and makes MA harder (a nerf).

- **Breeding only:** the recipes that make MA seeds are removed: those of the Infusion Altar, the crafting recipes that MA's config can turn on, and the recipe for Inferium Seeds. MA crops come only from breeding in crop sticks, as all new seeds do (see [Principles](#principles)).
- **Farmland gate:** an MA crop grows only on the essence farmland of its MA tier or a higher one, for example an Iron crop of tier Tertium on Tertium, Imperium or Supremium Farmland. So the farmland of MA stays a step of the climb. Its `soil` is a tag per tier, for example `#fabcrops:soil/tertium_farmland`, which holds that farmland and the higher ones. The essence farmlands must also be in `#fabcrops:soil/farmland` or `crop_sticks_placeable_on`, so that crop sticks stand on them.
- **All crops, generated:** every MA crop comes in, also those for resources of other mods (MA has over 130). Their crop files are made by a generator, not written by hand. Each file has conditions, so that it is skipped when MA or the items it names are missing.
- **Tiers:** the MA tier is the `tier` of the crop: Inferium 1, Prudentium 2, Tertium 3, Imperium 4, Supremium 5. The vanilla crops stay at tier 1. The Elemental crops of MA (Air, Earth, Fire, Water) are tier 2 and grow on Prudentium Farmland.
- **Families:** each family has members on every step, so that it can be climbed farmland by farmland: the soil below the crossed sticks decides which members a child can become (see [Crop families](#crop-families)). A crop can be in several, which links them: Coal from *Stone* also leads on in *Metal*.

  | Family | Tier 1 | Tier 2 | Tier 3 | Tier 4 | Tier 5 |
  |---|---|---|---|---|---|
  | Farm (the way in) | Wheat, Carrot, Potato, Beetroot, Inferium | Chicken, Cow, Pig, Sheep, Honey, Air | | | |
  | Stone | Inferium, Stone, Deepslate, Dirt | Earth, Coal, Basalt, Limestone, Marble | Obsidian | | |
  | Metal | Stone, Deepslate | Coal, Aluminum | Iron, Copper, Tin, Lead, Silver, Zinc | Gold, Nickel, Osmium, Steel | Netherite, Platinum, Iridium |
  | Gem | Stone, Deepslate | Amethyst, Apatite | Redstone, Nether Quartz, Certus Quartz | Lapis Lazuli, Ruby, Sapphire, Peridot | Diamond, Emerald |
  | Nature | Wood, Dirt | Nature, Mystical Flower, Dye, Rubber | Ironwood, Steeleaf, Manasteel | Elementium | Terrasteel |
  | Water | Ice, Inferium | Water, Coral, Fish, Squid, Turtle | Prismarine | | |
  | Nether | Stone, Deepslate | Fire, Nether, Sulfur, Saltpeter | Glowstone, Nether Quartz | Blaze, Ghast | Netherite, Wither Skeleton |
  | Mob | | Chicken, Cow, Pig, Sheep, Slime, Armadillo | Zombie, Skeleton, Spider, Creeper, Rabbit, Phantom | Enderman, Blaze, Ghast, Breeze | Wither Skeleton |
  | End | | | Sculk | End, Enderman, Experience | |

  The vanilla crops give Inferium and the first animals in *Farm*; from there *Stone* and *Water* open. *Mob* has no tier 1: two animals of tier 2 from *Farm* give tier 3 there directly. *End* is reached through Enderman from *Mob*, or through Sculk from *Stone*.
- **Crops of other mods:** the 61 MA crops for resources of other mods go into the family of their theme. Some are in two, which gives the thin families more steps. The alloys have their own family *Alloy*, so that *Metal* does not get too large; it starts with Coal and Aluminum, which it shares with *Metal*.

  | Family | Tier 2 | Tier 3 | Tier 4 | Tier 5 |
  |---|---|---|---|---|
  | Stone | Grains of Infinity | Graphite, Sky Stone, Sculk | HOP Graphite | |
  | Metal | | Quartz Enriched Iron | Cobalt, Compressed Iron, Refined Obsidian, Uranium, Starmetal, Knightmetal | Yellorium, Cyanite, Uraninite |
  | Alloy | Coal, Aluminum | Bronze, Brass, Amethyst Bronze, Pig Iron, Slimesteel, Copper Alloy, Conductive Alloy, Redstone Alloy | Steel, Electrum, Invar, Constantan, Rose Gold, Dark Steel, Energetic Alloy, Pulsating Alloy, Signalum, Lumium, Energized Steel, Flux Infused Ingot | Manyullyn, Hepatizon, Queen's Slime, Vibrant Alloy, End Steel, Enderium |
  | Gem | Silicon | Aquamarine | Fluix, Fluorite | Rock Crystal, Niotic Crystal, Spirited Crystal, Flux Infused Gem |
  | Nature | Menril | | Knightmetal, Fiery Ingot | |
  | Water | | Aquamarine, Blizz | | |
  | Nether | | Basalz | Fiery Ingot, Refined Glowstone, Blazing Crystal | |
  | Mob | | Basalz, Blitz, Blizz | Soularium, Soulium | Queen's Slime |
  | End | | | | Draconium, End Steel, Enderium |

  Steel is in *Metal* and *Alloy*. Most of these crops are only enabled in MA when their mod is installed, so in a modpack the families are much smaller.
- **Generator table:** the table `src/generator/mystical_agriculture.json` names the tier and families of every MA crop, the values per tier, and the members of families that are not MA crops (the vanilla crops in *Farm*). The build task `generateMysticalAgriculture` (code in build-logic, `MysticalAgricultureGenerator`) makes a built-in data pack from it: a crop file per MA crop in `data/mysticalagriculture/fabcrops/crop/`, the family tags, and files with the condition `neoforge:false` that hide MA's seed recipes of the same name. The game test `everyCropOfMysticalAgricultureHasACropFile` compares the table with MA's crop registry, so a crop missing from it is noticed.
- **Built-in data pack:** the pack is in the jar at `data/fabcrops/datapacks/mystical_agriculture` and is added only when MA is installed, always on and above the data of the mods (`compat/mysticalagriculture/MysticalAgriculturePack`). Without MA there are no MA crops and no families. A modpack can bring a seed recipe back with its own data pack.
- **Conditions:** each crop file has the conditions of MA's own seed recipes: `mysticalagriculture:crop_enabled` and `mysticalagriculture:crop_has_material`. So crops for resources of mods that are not installed are left out, as in MA.
- **Soil tags:** `#fabcrops:soil/<tier>_farmland` for Inferium to Supremium, each with that farmland and the higher ones, and all five essence farmlands in `#fabcrops:soil/farmland`, all with `"required": false`.
- **Ferrowheat is removed.** The game tests that used it have a recipe made only for them.

**Assumptions** (built without a decision, **Open** until the user agrees):

- Values per tier, in the generator table:

  | Tier | Farmland | `growth_seconds` | Genome Resilience | `requires` Resilience |
  |---|---|---|---|---|
  | 1 | Inferium | 480 | 3 | none |
  | 2 | Prudentium | 600 | 4 | 4+ |
  | 3 | Tertium | 720 | 5 | 5+ |
  | 4 | Imperium | 840 | 6 | 6+ |
  | 5 | Supremium | 960 | 7 | 7+ |

  The rest of the genome is Growth 2, Yield 1 and Fertility 2 on every tier.
- A harvest gives 1 essence at Yield 1. MA's recipes from essence to resources (8 Iron Essence → 6 iron ingots) are unchanged.
- The crop files have no `seed`: the seed item shows the essence as its `icon`. MA's seed items are not used.
- Essence farmland has the nutrients of normal farmland (no entry in `natural_nutrients`).
- The guide book page has the icon of farmland, not an MA item, so that it does not show a missing item without MA.

**Open:**

- The assumptions above.
- Whether removing the MA seed recipes needs a switch in the settings, beyond a modpack's own data pack.
- What soil MA crops above Supremium need (Awakened Supremium), since MA has no farmland for them. MA 8.0.30 has no crop above Supremium; this matters only for addons.
- Whether a crossbred child that cannot grow on the farmland below the crossed sticks is lost as today (see [Breeding](#breeding)): the player must then put the crossed sticks on the farmland of the child's tier.
- Without MA, Fab Crops has no crop that can only be bred and no crossbreeding recipe. The Rubber Dandelion is the first, with Fab Core (see [Fab Core integration](#fab-core-integration)); whether it needs more.
- *Mob*, *Alloy* and *End* have no tier 1 member, so they are entered from another family. Whether that is wanted.

## Breeding

**Built.** Crossed crop sticks get a new plant from the ripe plants on their four sides. Plants at the corners do not count.

- **One parent:** the new plant is an exact copy of it, without mutation. This is the only way to multiply a bred plant.
- **Two or more parents:** two random ones are crossed. The child inherits from both, see [Inheritance](#inheritance).
- **Chance:** there is one attempt per growth tick. The chance of a child is 3 % per 5 seconds for each point of expressed Fertility; with two parents, their average counts. At Fertility 3 this takes just under a minute on average.
- **Crop of the child:** if a [crossbreeding recipe](#new-crops-through-crossbreeding) fits the parents, the child is the new crop with the chance of that recipe. Then, if both parents share a family, the rest is split evenly over all crops of that family that can grow on the soil, the parent crops included, see [Crop families](#crop-families). Otherwise it is one of the two parent crops, 50/50.
- The child must be able to grow on the soil below the sticks. If only one parent crop can, the child is that crop.
- The child starts at 0 % in simple sticks. The second crop sticks item is used up. The parents stay as they are.

## Inheritance

**Built.** With two parents, the child gets its alleles for each gene separately, also if the parents are different crops:

1. Parent A passes on one of its two alleles, 50/50.
2. Parent B passes on one of its two alleles, 50/50.
3. Each passed allele can mutate.
4. The expressed value follows from the two alleles.

Hidden alleles are passed on like visible ones. Dominance is not inherited: it follows from the value.

Example: two parents with growth `[5 | 9]` both express 5. Their child is `[9 | 9]` with a chance of 25 % and then expresses 9.

A bred new crop also inherits from its parents. The genome in its crop file is only for seeds that were not bred, for example from the creative tab.

## Mutation of alleles

**Built.** Mutation changes alleles. It does not create new crops.

- The base chance is 10 % per passed allele.
- Number genes change by 1, up or down with equal chance, and stay between 1 and 10. When a 7 becomes an 8, the allele changes from dominant to recessive.
- Climate moves one step: `cold` ↔ `temperate` ↔ `hot`.
- Trait has its own base chance of 1 %. `none` becomes a random trait. An existing trait does not mutate.

- **Fertilizer** makes only good mutations more likely. If both parents have at least 15 Nutrients, the chance that a number goes up doubles from 5 % to 10 %, and the chance of a new trait from 1 % to 2 %. The chance that a number goes down stays at 5 %, and Climate stays at 10 %, because no climate is better than another. When the child is there, each parent pays 15 (setting `fertilizer_cost`). A copy from one parent costs nothing. The setting `fertilizer_mutation_multiplier` is the factor.

- **Infested parents:** at least one infested parent doubles all chances, in both directions (setting `infested_mutation_multiplier`). So fertilizer costs nutrients but helps on purpose, and weeds are free but risky. Both stack: a number then goes up with 20 % and down with 10 %, Climate changes with 20 %, and a new trait has 4 %.

## New crops through crossbreeding

**Built.** A new crop needs the right parents, and the parents need suitable genes. One JSON file per recipe in `data/<namespace>/fabcrops/crossbreeding/<name>.json` (a data pack registry that is synced to the client):

```json
{
  "parents": ["fabcrops:wheat", "fabcrops:potato"],
  "result": "fabcrops:ferrowheat",
  "chance": 0.15,
  "requires": { "resilience": { "min": 6 } }
}
```

- `parents`: two crop files, in any order. They can be the same.
- `result`: the crop file of the new crop.
- `chance`: the chance that a child of these parents is the new crop. It is independent of the mutation chance. If several recipes fit, each one keeps its own chance, as long as the sum is at most 1.
- `requires` (optional): the expressed values that **both** parents need. Number genes take a number, or `min`, `max` or both. `climate` and `trait` take an ID.
- A recipe with a crop that does not exist is ignored, so recipes with crops of other mods need no condition.

Fab Crops has one recipe, the Rubber Dandelion, which needs Fab Core (see [Fab Core integration](#fab-core-integration)). The first one, Ferrowheat, was removed when the crops of [Mystical Agriculture](#mystical-agriculture) came, whose Iron crop replaces it. The game tests use a recipe made only for them.

**EMI.** **Built:** two views, designed on the canvas "EMI views" (https://claude.ai/artifact/XJDwYFx2i8yMFrEcJYwzp3, private). Both have the crop sticks as workstation.

- **Crossbreeding** is about the seed: the parents are on the left and right. In the middle is the child seed, with its soil below it and the subsoil below that. To the right of them are the chance, the genes both parents need and the biome, and below is the default genome of the new crop. The mockup had these texts below the slots; in the game they are beside them, so that the view fits on small screens. With LDLib2 installed, a 3D scene of the setup is on the right, as high as the view: each parent ripe on its soil, the crossed crop sticks on the soil of the child between them, and the camera turns slowly. The scene is not in the mockup; the user asked for it in the game.
- **Crop** is about what a crop produces: a column of seed, soil and subsoil, an arrow and the harvest items. The subsoil slot is always shown, also when it is empty. A count shows the average amount; a rare drop shows its chance in the slot, for example "2%". Below are the name, the biome, the nutrient demand, and the time to ripe at the default Growth, for example `Time to Ripe: 320s (at default Growth of 3)`.
- The Crop view is the recipe of the harvest items: it opens when the player looks up how a harvest item, such as a potato, is made.
- The biome is only text in both views.
- **Crossbreeding** opens from the seed item and from the normal seed of vanilla or another mod.
- Soil and subsoil are shown as written in the crop file. A tag or a list of blocks is one slot that cycles through its blocks. For a tag, the tooltip shows its name. Blocks without an item are left out.
- Until [subsoil and biome](#subsoil-and-biome) are built, the subsoil slot is always empty and the biome is always "any".

## Crop families

**Built.** Families are the counterpart of the mutation pools of CropsNH, with tiers so that a family is climbed step by step.

- **Families** are tags of the crop registry in `data/<namespace>/tags/fabcrops/crop/<family>.json`, so data packs and KubeJS can change them. A crop can be in several families.
- **Recipes stay.** The [crossbreeding recipes](#new-crops-through-crossbreeding) are for special crosses, also across families. They are checked first, each with its own chance.
- **Even chances** (0.25.0, like the mutation pools of CropsNH): if both parents are in the same family, every crop of that family that can grow on the soil below the sticks has the same chance, the parent crops included. With 5 crops of which 4 grow on the soil, each has 25 %. The chance of the recipes comes first; the family shares the rest. Before 0.25.0 there was a fixed `family_chance` (20 %) for another crop, split by `weight`, and 80 % for the parents; the user chose even chances instead, as in CropsNH.
- If the parents share no family, the child is one of the two parent crops, 50/50.
- **Same crop:** two parents of the same crop can also give another crop of their family.
- **Several shared families:** the crops of all families that both parents share are put together. Each crop counts once.
- **Tier:** each crop has a `tier` in its crop file (default 1). It orders the EMI view and the farmland of MA crops, but it no longer limits the child: since 0.25.0 only the soil counts. For the crops of Mystical Agriculture the farmland still makes the family a climb, because each tier needs its own farmland.
- **Genes:** an optional `requires` in the crop file, in the format of the recipes: the expressed values that both parents need, for every way to this crop. A crop whose `requires` the parents do not meet is left out. The parent crops are never left out for this: **Open** (an assumption, not decided by the user).
- **No weight:** the `weight` of the crop files was removed in 0.25.0; a file that still has it loads, the field is ignored.
- As with recipes, the child must be able to grow on the soil below the sticks. A crop that cannot is left out before the chances are split, so no attempt is lost to it.
- The Crop Analyzer shows the family crops with their exact chances, because breeding and the forecast use the same chances (class `Chances`).

**EMI:** a view **Crop Family** per family, with the crop sticks as workstation. Showing every pair of parents as its own Crossbreeding view would give too many entries (55 pairs for 10 crops). The user chose version A of the mockups ("tier rows") in [design/emi-views](design/emi-views/README.md).

- At the top the name of the family and its rule ("Two parents in it: any member, all equally likely" and "Only members that grow on the soil below"). Until 0.25.0 these lines showed the family chance and the tier rule.
- Below one row of seeds per tier, with "Tier 1", "Tier 2" ... in front, up to 9 seeds per row. The tooltip of each seed shows its tier and the genes both parents need.
- A family that needs more than 3 rows is split into pages of whole tiers, for example "Metal (1 of 2)", so that the view fits on small screens. This came up with the MA families and was built without a mockup.
- All members are inputs and outputs, so EMI shows a family under "Uses" and "Recipes" of each member seed.
- The Crop view also lists the families of the crop, for example "Families: Metal, Root". The line is beside the empty subsoil slot, so that the view is not higher on small screens; if it does not fit there, it is the last line.
- The name of a family is the translation of `family.<namespace>.<family>`. Without one, it is made from the name of the tag: `metal` becomes "Metal". This is an assumption, see below.
- The code is `crop/CropFamily` and `Breeding.cropsOfChild`; the view is `compat/emi/FamilyEmiRecipe`.

**Open:**

- Which families there are without Mystical Agriculture. The families come with the MA crops; Fab Crops alone has none, and all its crops have tier 1.
- Whether the translation key `family.<namespace>.<family>` is right for the name of a family: it was built so without a decision.
- Every tag of the crop registry counts as a family. If crop tags are needed for something else later, families may need their own folder.

## Weeds

**Built**, except for the button in the Crop Analyzer, which is **Planned**.

- **Spawn:** weeds grow in empty crop sticks, simple and crossed, with a chance of 0.5 % per 5 seconds (about every 17 minutes). Nutrients in the empty sticks raise it: the chance is multiplied by `1 + 2 × Nutrients / 100`, so full sticks have 3 times the chance (setting `nutrient_spawn_bonus`). If one of the plants on the four sides is Underfed, the chance is 3 times as high again. Both stack: full sticks next to an Underfed plant have 4.5 %. Weeds in crossed sticks block breeding there.
- **Growing:** weeds grow in 3 stages and are fully grown after about 2 minutes. Only fully grown weeds spread, so the player has time to react.
- **Spread:** a fully grown weed spreads with a chance of 5 % per 5 seconds to a random one of the four sides. Empty sticks there get a young weed, plants become *infested*. Only weeds spread; infested plants do not.
- **Resilience** resists: the chance to infest a plant is `spread_chance × (1 − resilience × 0.1)`, using the expressed value. Resilience 10 is immune.
- **Infested plants** grow at half speed and give 75 % of their yield, but are never lost. They stay infested until a hoe cleans them. An infested parent doubles all mutation chances, see [Mutation of alleles](#mutation-of-alleles), so players can allow weeds on purpose.
- **Soil values:** weeds take Nutrients out of the sticks they are in, 2 per minute in every stage (setting `nutrient_use_per_minute`). They take no Moisture. Sticks that had weeds therefore have fewer Nutrients for the next plant. The vines of an infested plant also take 2 per minute from its sticks, on top of what the plant uses. Such a plant becomes Underfed sooner, which also attracts more weeds next to it.
- **Hoe:** every item in `#minecraft:hoes` removes weeds and cleans infested plants, which stay. It loses 1 durability and gives 1–2 Plant Fiber.
- **Breaking** sticks with weeds drops the sticks as usual and Plant Fiber.
- The Plant Fiber that the hoe and breaking give comes from the loot table of the block `fabcrops:weeds` (`loot_table/blocks/weeds.json`), in the stage the weeds have; an infested plant counts as fully grown weeds. This block is never placed in the world: it only gives the weeds their model and their drops.
- **Plant Fiber** goes into the vanilla composter (data map `neoforge:compostables`, chance 30 %) and gives 5 Nutrients on crop sticks (data map `soil_additives`). There is no separate fertilizer item.
- **Mulch:** crafted from 4 Plant Fiber. A right-click on crop sticks, with or without a plant, protects them for 60 minutes from new weeds and infestation. It does not work on sticks that already have weeds. A brown layer at the bottom of the sticks shows it (block state `mulched=true`), and Jade shows the time left. Using mulch on sticks whose mulch is still fresh does not use up the item.
- **Look:** weeds do not look like a crop. They are vines with their own texture that climb up the four sticks: a third of the height, two thirds, and up to the top when fully grown (models `weeds_stage0` to `weeds_stage2`, texture `block/weeds`). An infested plant has the fully grown vines on its sticks around the crop, so that players see it without Jade. Plant Fiber and Mulch have their own textures too.
- **Jade:** shows "Weeds" as title with their growth, and a red "Infested" on plants.
- **Crop Analyzer:** **built:** if a selected plant is infested, the forecast uses the higher mutation chances (stored on the item as `infested`). **Planned:** a second button "Infested" next to "With Fertilizer", so that the player can switch it. It needs a mockup first.
- There is no separate sickness.

The section `weeds` of the settings file, with the defaults:

```json
"weeds": {
  "enabled": true,
  "spawn_chance": 0.005,
  "underfed_spawn_multiplier": 3.0,
  "growth_seconds": 120,
  "spread_chance": 0.05,
  "infested_growth_multiplier": 0.5,
  "infested_yield_multiplier": 0.75,
  "infested_mutation_multiplier": 2.0,
  "block_chance_per_resilience": 0.1,
  "mulch_seconds": 3600,
  "nutrient_spawn_bonus": 2.0,
  "nutrient_use_per_minute": 2.0
}
```


## Crop Analyzer

**Built.** An item that calculates the results of crossbreeding. The parents are plants in the world, seeds, or one of each.

- **Plants:** a right-click on a plant in crop sticks selects it as a parent, ripe or not, and never harvests it. A click on a selected plant deselects it, and a third plant starts a new selection. They do not have to be neighbours.
- **Crossed sticks** (0.27.0): the last of the selection is the crossed crop sticks where the child would grow. They can only be selected after both parents, and then the screen opens. They do not have to be in a line between the parents, or beside them at all. A click on them deselects them, and other crossed sticks replace them. Every change of the parents forgets them, so they always stay the last selection.
- **Highlight:** as long as the player holds the analyzer in one of their hands, the selected parents have a blue box in the world and the selected crossed sticks a green one.
- The selection is stored on the item (components `fabcrops:selected_plants` with crop and genome, and `fabcrops:breeding_sticks`), so it also works far away. A plant that is gone, or sticks that are no longer crossed, are removed from it.
- **Screen:** a right-click into the air opens it, also on blocks that do nothing with the click. Sneaking while doing so clears the selection instead.
- **Seeds:** two slots, each for one seed of a parent. The seeds are not used up and go back to the player when the screen closes. Selected plants fill the slots without a seed and look pale there.
- **With Fertilizer:** a button that switches to the chances for two parents with enough Nutrients. It only changes the forecast. If both parents are selected plants, it is set by their Nutrients (stored on the item as `fertilized`). The player can still switch it. A seed as a parent counts as not fertilized.
- **Tabs** (0.25.0): the screen has two tabs, **Genes** (the table below) and **Crops**. The user chose proposal A of [design/crop-analyzer](design/crop-analyzer/README.md#child-list-and-soil), because two parents can have many children (11 with the families of Mystical Agriculture), whose percentages ran into each other in one row of icons.
- **Soil** (0.25.0): the soil below the selected crossed sticks (until 0.26.0: below crossed sticks beside both parents). It is shown at the top, and only known if both parents are selected plants and the crossed sticks are selected; a seed has no place in the world. The code is `BreedingSticks.soil`.
- **Crops:** every crop that the child can be, as a list with seed, name, a bar and its chance, sorted by chance; green bars for crops that neither parent is. With known soil, the chances are exact, and crops that need another soil are listed below, grouped by the soil they need. With unknown soil, it expects that all of them grow, and a column "Needs" shows the soil of each crop (the name of the first block of its `soil`). More than 6 lines scroll with the mouse wheel.
- **Average time** until the child is there, from the Fertility of both parents.
- **Look:** like the item, a copper case with a dark green screen. It was designed together with the user on a design canvas (version D). All mockups with their colors are in [design/crop-analyzer](design/crop-analyzer/README.md).
- **Genes:** a table with one line per gene.
  - Both parents with their alleles. The allele that takes effect is bright. If two different alleles act together (`[8 | 10]` gives 9, cold and hot give temperate), both are bright. Climate and Trait are shortened to their first letter, and the tooltip shows them in full.
  - The child as a bar, where the width of each value is its chance. For numbers: green is better than both parents, orange is worse than both, gray is in between. For Climate and Trait: gray is the most likely value, yellow are the others. The tooltip shows the allele pairs.
  - Better: the chance that the expressed value is higher than in both parents. There is none for Climate and Trait, and none for a copy.
- With one parent it shows the exact copy that one parent gives.
- The chances are exact and not simulated. Breeding itself picks from the same chances (class `Chances`), so both always agree. They follow the settings and recipes of the modpack, which is why the settings are synced to the client.
- Recipe: 4 copper ingots, 1 glass pane, 1 redstone dust and 1 crop sticks.

**Open:** whether the Crop Analyzer also takes over the task of the [Seed Analyzer](#seed-analyzer), so that there is only one item; whether the recipe has the right price.

## Seed Analyzer

**Planned.** Without it, players see only expressed values. It reveals the hidden alleles. Jade and the seed tooltips show both alleles for now because that helps with testing; hide them when the analyzer exists.

## Seed Cabinet

**Built** (0.26.0). A multiblock that stores Fab Crops seeds. Code in `cabinet` (storage, block, block entity, menu, packets, hopper input) and `client/SeedCabinetScreen`; model and textures come from `src/generator/seed_cabinet.py`.

- **Decided:** 3 blocks wide, 2 high and 1 deep. The front looks like an old wooden seed cabinet with many drawers, each with a seed packet label and a handle (photo in [design/seed-cabinet](design/seed-cabinet/README.md)).
- **Decided:** it stores any number of seeds, without a limit.
- **Decided:** its screen lets players pick seeds by family and by crop, shows the genes of each stored genome and sorts by them.
- **Decided:** players can extract seeds from it. In the mockup they select a genome, choose the amount and press Extract; the seeds go into the player inventory.
- **Decided:** the screen is version A of the mockups ("families and table") in [design/seed-cabinet](design/seed-cabinet/README.md), in the theme of the Crop Analyzer.
- **Decided:** it is built in Fab Crops in Java, not with Fab Core's Multiblocked2: MBD2 can neither store any number of genomes nor show this screen. It is one item that is placed like a bed or a door and takes 3 × 2 block spaces; breaking one part breaks all of it.
- **Decided:** it takes only `fabcrops:seed`, not the vanilla and other-mod seeds of crops.
- **Decided:** a broken cabinet keeps its seeds in its item, like a shulker box.
- **Decided:** hoppers and pipes can put seeds in, but not take them out; only players take seeds out through the screen.

- **Decided, Built (0.27.0):** in creative mode the screen has a **Cheat** button next to the search field. With it, players pick any crop (also one that is not stored), set its genes as they like and get such seeds in their inventory (not into the cabinet). Each gene has two alleles with - and +; a switch "Both alleles", on by default, sets both at once. The layout is the board "Cheat" in [design/seed-cabinet](design/seed-cabinet/README.md). Only players in creative mode can use it; the server checks that (`SeedCabinetMenu.cheat`, at most 2,304 seeds at once). Climate and Trait step forward with a click and back with a right-click.
- **Built, not decided:** the stored item types are the item tag `fabcrops:seed_cabinet` (only `fabcrops:seed`), so a pack can change it.

**Open:**

- The crafting recipe. For now: planks in the corners, paper on the sides, a wooden chest in the middle (`data/fabcrops/recipe/seed_cabinet.json`).
- Whether the screen shows both alleles while the [Seed Analyzer](#seed-analyzer) does not exist, and hides them later. For now the row tooltip shows both.
- Which families a crop without a family shows under. For now "All seeds" lists every stored crop.

## Managed Greenhouse

**Built** (0.30.0; game tests `GreenhouseGameTests`; **not yet formed in game**). A multiblock that supplies the crop sticks inside it automatically: it keeps their Moisture and Nutrients up and removes weeds, from water, fertilizer and energy that pipes bring in. Code in `greenhouse`: `ManagedGreenhouse` (MBD2 glue: tick, crop sticks on the floor, the hatches as supply through MBD2's recipe handlers, status, custom data `fabcrops.greenhouse`), `GreenhouseService` (the supply logic, without MBD2), `GreenhouseScreen` (the middle part of Fab Core's machine screen). The definition is in `src/main/mbd2/managed_greenhouse/`, imported from the playground instance with `:fab-crops:importMultiblocks`.

- **Decided (user, 2026-12-20):** it is an MBD2 multiblock with the ID `fabcrops:managed_greenhouse`: it belongs to Fab Crops, not to Fab Core. It uses Fab Core's blocks and machine screen (see [Multiblocks](../../fab-core/docs/DESIGN.md#multiblocks) there). The work on the crop sticks needs code that knows Fab Crops.
- **Decided (user, 2026-12-20):** for it, MBD2 (with LDLib2) and Fab Core become **required** dependencies of Fab Crops. Fab Crops then no longer runs without Fab Core. **Built (0.30.0):** `implementation` in the build and `required` in `neoforge.mods.toml` (Fab Core 0.19 or later, MBD2, LDLib2). GuideME stays in the development runs also with `-Pwithout_optional_mods`, because AE2, which Fab Core requires, needs it. The `mod_loaded fabcore` conditions of the Rubber Dandelion stay; they are always true now. `compat/ldlib2` keeps its name.
- **Decided (user):** it serves every crop sticks on its planted floor, simple and crossed. **Decided (user, 2026-12-20):** any block may stand there besides crop sticks (water, lamps, paths); the greenhouse forms anyway and serves only the crop sticks.
- **Decided (user, 2026-12-20):** it is no closed room: a base frame, four corner posts and a glass roof; the sides between the posts stay open.
- **Decided (user, 2026-12-20):** size: the planted floor is 7 crop sticks wide (9 blocks wide outside with the frame). Its length is a repeated aisle of the MBD2 pattern, repeated 3 to 10 times (changed by the user from 1 to 10), so 7 × 3 to 7 × 10 crop sticks. The room is 3 blocks high inside, from the layer of the crop sticks up to the roof.
- **Decided (user, 2026-12-20):** the soil under the crop sticks is not part of the pattern; any block may be there, and the crop sticks themselves decide whether they stand on it. The frame around it is.
- **Decided (user, 2026-12-20):** the pattern, as the user drew it in the editor of the playground instance (`ldlib2/assets/mbd2/multiblock/managed_greenhouse.mb`), with the front facing north. Front wall, the repeated aisle, back wall; seen from the front, bottom layer last:

  ```
         front (z0)   repeated (z1)  back (z2)
  roof   SSSSSSSSS    SLLLLLLLS      SSSSSSSSS
         G.......G    .........      G.......G
         G.......G    .........      G.......G
         G.......G    .........      G.......G
  base   CCCCKCCCC    S.......S      CCCCCCCCC
  ```

  `C` Aluminium Casing (`fabcore:aluminium_casing`), `S` Stone Bricks, `G` Create Metal Girder, `L` Glass, `K` the controller (bottom middle of the front), `.` any block (the soil, the crop sticks, the open sides). So it is 5 blocks high outside and at most 9 × 12 with front and back wall.
- **Decided (user, 2026-12-20):** Fab Core's hatches may replace any Aluminium Casing of the base (front and back wall), as Fab Core's rule for stage 4+ casings says; water, fertilizer, FE and the Plant Fiber output go through them. The instance's `.mb` has them (`hatches.predicate.nbt`, `me_hatches.predicate.nbt` on the casing, patched with `nbtio.py` on 2026-12-20), and the floor positions take any block; not yet seen in game.
- **Decided (user):** it keeps Moisture and Nutrients of these sticks up from the water and fertilizer it is given.
- **Decided (user, 2026-12-20):** fertilizer is every item of the data map `soil_additives` with `nutrients` (bone meal, Plant Fiber, ...); it gives as many Nutrients as on crop sticks. An item is used up only when its whole value fits into the sticks.
- **Decided (user, 2026-12-20):** water: 10 mB per point of Moisture.
- **Decided (user, 2026-12-20):** at every growth tick it fills each crop sticks whose Moisture or Nutrients are below 50 up to 100. These numbers (mB per point, threshold, target) are settings.
- **Decided (user):** weeds inside it are removed as soon as they appear, and infested plants are cleaned. The Plant Fiber they give goes into the greenhouse's output.
- **Decided (user, 2026-12-20):** a switch lets the player allow weeds and infestation in the greenhouse on purpose, for the higher mutation chances of infested parents; while it is set, the greenhouse removes no weeds.
- **Decided (user):** it needs FE; without energy it does nothing.
- **Decided (user, 2026-12-20):** it uses 20 FE/t plus 2 FE/t per crop sticks it serves (a full greenhouse with 70 sticks: 160 FE/t). Both numbers are settings.
- **Built:** the settings are the section `greenhouse` of `data/fabcrops/fabcrops/settings/default.json` (optional; these are its defaults):

  ```json
  "greenhouse": {
    "water_per_moisture": 10,
    "refill_below": 50,
    "fill_to": 100,
    "energy_per_tick": 20,
    "energy_per_crop_sticks": 2
  }
  ```
- **Built (Claude's choices, to be confirmed):** the energy of a whole growth tick (FE/t × ticks) is taken at once at its start, all or nothing; without it the machine shows *Waiting: Not enough energy* and does nothing. With no crop sticks on the floor it shows *Waiting: No crop sticks on the floor*, otherwise *Working*. Weeds stay when their Plant Fiber does not fit into the output. The strongest fertilizer is used first. The planted floor is found as the bounding box of the formed structure, one block in from every side, one block above its lowest layer. Crop sticks count as managed for two growth ticks after they were served (Jade's line).

- **Decided (user, 2026-12-20), built (0.30.0):** Fab Crops ships its own MBD2 definitions: `importMultiblocks` and `mbd2Assets` are set up by the shared plugin `fabmods.neoforge-mod` for every mod, which imports the definitions with its own ID namespace into `mods/<mod>/src/main/mbd2/` and puts them into its jar; Fab Core's `Mbd2Definitions.register(bus, container, anchor class)` registers them.
- **Decided (user, 2026-12-20):** the weeds switch is a button on the machine screen, saved with the machine. A new greenhouse removes weeds. While weeds are allowed, it neither removes weeds nor cleans infested plants.
- **Decided (user, 2026-12-20):** a second switch on the machine screen lets the greenhouse harvest ripe plants by itself. The harvest goes into the output hatches; when they are full, it harvests no more. The plants stay and start again, as with a harvest by hand. **Built (0.30.0):** a harvest happens only when all its items fit into the output; after the first one that does not fit, it harvests nothing more in that growth tick. Infested plants give their lower yield as usual.
- **Decided (user, 2026-12-20):** a new greenhouse harvests (switch on). **Built.**
- **Open (Claude's choices when building):** harvesting costs no extra energy; it harvests before it removes weeds, so the harvest has room first.
 of a machine with recipes, Fab Core's `MachineScreens.setCenter`) shows *Crop Sticks: n*, the energy use in FE/t and the switch *Weeds: removed* / *Weeds: allowed*. Not yet seen in game.
- **Decided (user, 2026-12-20):** Jade shows a green line "Managed by Greenhouse" on crop sticks that a greenhouse serves, besides Moisture and Nutrients as before.
- **Decided (user, 2026-12-20):** Fab Core's machine screen (`MachineScreens`) and hatch handling (`Hatches`, auto IO, hatches first) apply only to `fabcore:` machines today. They will apply to every machine whose ID namespace is in a list that other mods add to; Fab Crops adds `fabcrops`. **Built (Fab Core 0.19.0).**
- **Decided (user, 2026-12-20):** the list is the data file `data/<namespace>/fabcore/machine_namespaces.json` with `{"namespaces": ["fabcrops"]}`; the entries of all data packs are merged, so KubeJS can add to it too.

**Open:**

- The crafting recipe of the controller. For now it has none (creative tab only).
- The pattern uses Create's Metal Girder, so the greenhouse needs Create (always in the modpack, but not in Fab Crops' development runs, where it cannot be formed).
- **Built (2026-12-20, after "not formed" in game):** the girder predicate takes every `create:metal_girder` (`blocks_create_metal_girder`), because Create changes the girder's block state with its neighbours; the casing uses `visible_fabcore_aluminium_casing`, which also takes the `formed=true` state Fab Core sets. The stone bricks use `visible_minecraft_stone_bricks`: the shared `states_minecraft_stone_bricks` of Fab Core's GeckoLib machines hides the bricks while formed (proxy with an empty renderer), which the greenhouse must not. Not yet confirmed in game.
- **Built (2026-12-20):** the open cells (`.`) take `any` **or** `air`. MBD2 21.1.3 checks a structure on a snapshot of the blocks, which holds only the cells that a repeated aisle at its *maximum* length (10) gives a predicate other than plain `any`; the back wall of a shorter greenhouse then lies on untracked cells and never matches. With `any` + `air` every cell is tracked. The game test `theSmallestGreenhouseForms` builds 3 rows and waits for MBD2 to form it (Create is in Fab Crops' development runs for it).
- The predicates are copies from the import (`hatches.predicate.nbt`, ...) in Fab Crops' folder; when Fab Core's hatches change, import again.
- The status lamp and the screen of a machine without recipes (Fab Core shows MBD2's state) are not yet seen in game.

## Guide book

**Built.** The "Fab Crops Guide" explains the mod in the game. It needs the optional mod GuideME.

- The guide ID is `fabcrops:guide`. The pages are Markdown files in `assets/fabcrops/guides/fabcrops/guide`, so a resource pack can replace or add pages.
- Players craft it from a book and crop sticks. It is also in the creative tab.
- It describes only what is built. The numbers in it are the defaults of the mod and do not follow changed settings.

## Fab Core integration

**Built** (0.23.0) for the crops; Fab Core's Latex item and machines are its part. Fab Crops gives Fab Core raw materials that only breeding provides, so that the two mods depend on each other. The first is rubber, which the modpack has no other source of; Fab Core processes it (see [Rubber](../../fab-core/docs/DESIGN.md#rubber) there).

- **Decided:** the **Rubber Dandelion** (the real Russian dandelion, *Taraxacum kok-saghyz*, whose roots gave rubber in the Second World War) is bred from the vanilla dandelion. It is a crop that can only be bred and gives **Latex**. No tree is needed.
- **Decided:** Yield gives more latex, so breeding pays off for Fab Core.
- **Decided:** the vanilla dandelion becomes a crop of its own (`fabcrops:dandelion`, seed `minecraft:dandelion`). The crossbreeding recipe has two dandelions as parents and `requires` Yield 6 or more, as *kok-saghyz* was selected from dandelions. It needs no other mod and rewards breeding.
- **Decided:** no gene for latex content; Yield covers it, and a new gene would change the genome of every crop for one crop.
- **Decided:** the Latex item is `fabcore:latex` in Fab Core. The crop file of the Rubber Dandelion is in Fab Crops at `data/fabcore/fabcrops/crop/rubber_dandelion.json`, in the namespace of Fab Core like the crops of other mods, and only counts when Fab Core is loaded. Fab Core still runs alone; since 0.30.0 Fab Crops requires Fab Core for the [Managed Greenhouse](#managed-greenhouse).
- **Built** (0.23.0): the crop `fabcrops:dandelion` (seed `minecraft:dandelion`, harvest 1 dandelion, 400 s at Growth 1), the crop `fabcore:rubber_dandelion` (bred only, seed bag with the Latex icon, harvest 2 `fabcore:latex`, 640 s) and the crossbreeding recipe `data/fabcore/fabcrops/crossbreeding/rubber_dandelion.json` (two dandelions, Yield 6 or more, chance 20 %), both with the condition `mod_loaded fabcore`. Game tests in `RubberDandelionGameTests`.
- **Built:** both crops draw their plant from model-only blocks of Fab Crops (`fabcrops:dandelion`, `fabcrops:rubber_dandelion`, class `PlantModelBlock`, four stages by `age`), like the weeds: the vanilla dandelion has only one stage, and every crop must change its look while it grows. The textures are placeholders drawn in code (the Rubber Dandelion ripe with a milky white head).
- **Open:** the values of both crops (growth time, harvest, default genome, the 20 % chance) are Claude's first proposals. Not yet seen in game: the plant looks, and the Rubber Dandelion with Fab Core installed (the development runs of Fab Crops do not load Fab Core, so the tests check the recipe file with carrots in place of the result).

## Modpack integration

- **Built:** crops, crop families (tags), crossbreeding recipes, settings, soils, the crop sticks recipe and loot are data pack files. KubeJS should be able to change them, but this is **not tested** yet.
- **Planned:** the value range 1–10 and the limit for recessive alleles (8) are fixed in `NumericGene`. Move them to the settings file.
- **Built:** crops of other mods need only a crop file that names their items and blocks, see [Crops of other mods](#crops-of-other-mods).
- **Open:** KubeJS events, for example on harvest and crossbreeding, for effects that JSON cannot describe.

## Roadmap

1. **Done:** project setup and `/fabcrops info`.
2. **Done:** genome, crop files, two-stage crop sticks, Jade display.
3. **Done:** growth and harvest with the effects of Growth and Yield; the seed item with its looks and EMI entries; potato, carrot, wheat and beetroot.
4. **Done:** breeding with one parent (multiplying) and two parents, inheritance, mutation, the EMI view and Ferrowheat.
5. **Done:** soil values in the crop sticks (moisture and nutrients), fertilized breeding, the Spade, and the trait Frugal.
6. **Done:** the Crop Analyzer.
7. **Done:** weeds, infested plants, Plant Fiber and Mulch; the EMI views Crop and Crossbreeding; crop families with tiers and their EMI view (0.21.0), with even chances from 0.25.0; the crops of Mystical Agriculture (0.22.0); the Dandelion and the Rubber Dandelion for Fab Core (0.23.0). The Seed Cabinet (0.26.0). The Crop Analyzer selects the crossed sticks of the child (0.27.0). **Next:** the Seed Analyzer and the "Infested" button in the Crop Analyzer.
8. **Done:** growth accelerators (0.29.0).
9. About 15 crops in several tiers, with their own seed textures.
10. Climate and traits; more vanilla crops; later trees and more machines. The [Managed Greenhouse](#managed-greenhouse) is built (0.30.0).
