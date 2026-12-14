# Extreme Crops: design

Extreme Crops is a crop breeding mod for NeoForge 1.21.1. It is inspired by [CropsNH](https://github.com/GTNewHorizons/CropsNH) but is not a copy of it: plants carry real genomes with dominant and recessive alleles.

Each section is marked **Built**, **Planned** (agreed, not built) or **Open** (not decided).

## Principles

- New seeds come only from breeding. There are no recipes and no loot for them. The starting crops are vanilla crops.
- All content and balancing must be configurable through JSON, so that the mod fits into a modpack. KubeJS must be able to add, change and remove it.
- Code, configuration and in-game text are in English.
- CropsNH is licensed under LGPL-3.0. Do not copy its code or textures.

## Genome

**Built:** the genes, their alleles, the expressed values, and the display in Jade. **Planned:** every effect in the last column. The values do nothing yet.

A plant has six genes. Each gene has two alleles, one from each parent.

| Gene | ID | Values | Dominant | Recessive | Effect |
|---|---|---|---|---|---|
| Growth | `growth` | 1–10 | 1–7 | 8–10 | Grows faster, raises nutrient demand |
| Yield | `yield` | 1–10 | 1–7 | 8–10 | More items per harvest, raises nutrient demand |
| Fertility | `fertility` | 1–10 | 1–7 | 8–10 | Higher chance of seeds and of successful crossbreeding |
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

A plant is *purebred* for a gene when both alleles are equal, otherwise it is a *hybrid*.

### Traits

| Trait | ID | Effect (planned) |
|---|---|---|
| Nocturnal | `nocturnal` | Grows faster at night and slower by day |
| Luminous | `luminous` | The plant emits light |
| Double Harvest | `double_harvest` | Chance of a double harvest |
| Frugal | `frugal` | Lower nutrient demand |

### Derived values

**Planned.** These are not genes and are not inherited.

- **Nutrient demand:** growth + yield, lowered by Frugal. It stops one perfect plant from being the best choice everywhere.
- **Underfed:** the nutrient demand is higher than the supply. The plant grows slower and attracts weeds.
- **Infested:** weeds have attacked the plant. See [Weeds](#weeds).

## Crop sticks

**Built.**

- Placed crop sticks are four vertical sticks. Seeds are planted in these.
- Using a second crop sticks item on empty sticks adds the crossbars. These *crossed* sticks (block state `crossed=true`) are for crossbreeding and cannot be planted by hand. They drop two items.
- Crop sticks stand on every block in the block tag `extremecrops:crop_sticks_placeable_on`. The default is farmland and everything in `#minecraft:dirt`, because later trees grow on grass and dirt.
- Each crop has its own list of soils. If the soil below a plant changes to one that the crop does not accept, the plant falls out and the sticks stay.
- A vanilla crop planted directly on farmland stays a vanilla plant without a genome.

**Not built:** plants do not grow and cannot be harvested. A seed that drops from the sticks is the plain item and does not keep a bred genome. This must change before genomes can differ from the default.

## Crop files

**Built.** One JSON file per crop in `data/<namespace>/extremecrops/crop/<name>.json` (a data pack registry that is synced to the client):

```json
{
  "seed": "minecraft:potato",
  "plant": "minecraft:potatoes",
  "soil": "#extremecrops:soil/farmland",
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

- `seed`: the item that plants the crop.
- `plant`: the block whose model the planted crop uses.
- `soil`: a block, a list of blocks, or a `#tag`.
- `genome`: the genes of a seed that was not bred. `climate` and `trait` are optional.

Starting crops have low, dominant values. High values come from mutation.

## Inheritance

**Planned.** The child gets its alleles for each gene separately:

1. Parent A passes on one of its two alleles, 50/50.
2. Parent B passes on one of its two alleles, 50/50.
3. Each passed allele can mutate.
4. The expressed value follows from the two alleles.

Hidden alleles are passed on like visible ones. Dominance is not inherited: it follows from the value.

Example: two parents with growth `[5 | 9]` both express 5. Their child is `[9 | 9]` with a chance of 25 % and then expresses 9.

## Mutation of alleles

**Planned.** Mutation changes alleles. It does not create new crops.

- The base chance is 5 % per passed allele.
- Fertilizer on both parents doubles the chance.
- At least one infested parent doubles the chance. Both multipliers stack, so the maximum is 20 %.
- Number genes change by 1, up or down with equal chance. When a 7 becomes an 8, the allele changes from dominant to recessive.
- Climate moves one step: `cold` ↔ `temperate` ↔ `hot`.
- Trait has its own base chance of 0.5 %, with the same multipliers. `none` becomes a random trait.

Start values for the settings file:

```json
{
  "mutation_chance": 0.05,
  "trait_mutation_chance": 0.005,
  "fertilizer_multiplier": 2.0,
  "infested_multiplier": 2.0,
  "increase_chance": 0.5
}
```

## New crops through crossbreeding

**Planned.** A new crop needs the right parents, and the parents need suitable genes. Example file:

```json
{
  "parents": ["minecraft:wheat", "minecraft:potato"],
  "result": "extremecrops:ferrowheat",
  "chance": 0.15,
  "requires": { "resilience": { "min": 6 } }
}
```

The `chance` here is for the new crop and is independent of the mutation chance.

**Open:** how crossed sticks choose between spreading a parent and creating a new crop, how ripe the parents must be, whether `requires` applies to both parents, and whether `parents` name seeds or crop files.

## Weeds

**Planned**, together with crossbreeding.

- **Spawn:** weeds grow in empty crop sticks. The chance is higher next to underfed plants.
- **Spread:** weeds move to neighbouring crop sticks. Empty sticks become weeds, plants become *infested*.
- **Infested plants** grow at half speed and give less yield, but are never lost. An infested parent has a higher mutation chance, so players can allow weeds on purpose.
- **Resilience** resists: the chance per growth tick is `spread_chance × (1 − resilience × 0.1)`, using the expressed value. Resilience 10 is immune.
- **Mulch** on crop sticks prevents new weeds and infestation for a limited time.
- **Removal:** use a hoe. This gives Plant Fiber, which makes mulch or fertilizer.
- There is no separate sickness.

Start values for the settings file:

```json
{
  "enabled": true,
  "spawn_chance": 0.01,
  "underfed_spawn_multiplier": 3.0,
  "spread_chance": 0.05,
  "infested_growth_multiplier": 0.5,
  "infested_yield_multiplier": 0.75,
  "infested_mutation_multiplier": 2.0,
  "block_chance_per_resilience": 0.1
}
```

`infested_mutation_multiplier` and `infested_multiplier` in the mutation settings are the same value. Keep only one of them.

## Seed Analyzer

**Planned.** Without it, players see only expressed values. It reveals the hidden alleles. Jade shows both alleles for now because that helps with testing; hide them when the analyzer exists.

## Modpack integration

- **Built:** crops, soils, the crop sticks recipe and loot are data pack files. KubeJS should be able to change them, but this is **not tested** yet.
- **Planned:** the value range 1–10 and the limit for recessive alleles (8) are fixed in `NumericGene`. Move them to a settings file together with crossbreeding.
- **Planned:** show the breeding tree in EMI.
- **Open:** KubeJS events, for example on harvest and crossbreeding, for effects that JSON cannot describe.

## Roadmap

1. **Done:** project setup and `/ecrops info`.
2. **Done:** genome, crop files, two-stage crop sticks, Jade display.
3. Growth, harvest and the gene effects; seeds that keep their genome; all vanilla starting crops.
4. Crossbreeding, inheritance, mutation, weeds and the Seed Analyzer.
5. About 15 crops in several tiers, with the breeding tree in EMI.
6. Fertilizer, water and climate effects in full; later trees and machines.
