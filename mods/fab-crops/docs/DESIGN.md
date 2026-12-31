# Fab Crops: design

Fab Crops is a crop breeding mod, inspired by [CropsNH](https://github.com/GTNewHorizons/CropsNH) but not a copy: plants carry real genomes with dominant and recessive alleles.

## What belongs here

Only what cannot be looked up: the user's decisions with their reason, what is agreed but not built (**Planned**), and unanswered questions or Claude's own assumptions (**Open**). Statements without a mark are decided and built.

Look these up instead of writing them down here:

| What | Where |
|---|---|
| How a mechanic works for the player | `src/main/resources/assets/fabcrops/guides/fabcrops/guide/<page>.md` |
| All numbers and chances | `src/main/resources/data/fabcrops/fabcrops/settings/default.json` |
| JSON formats | the codecs (`crop/Crop`, `breeding`, `Settings`) and the files in `src/main/resources/data` |
| Fertilizers, free nutrients, growth accelerators | `data/fabcrops/data_maps/` |
| Tier and families of each Mystical Agriculture crop | `src/generator/mystical_agriculture.json` |
| When and in which version something was built | git history, the wiki's changelog |
| Mockups | [design/](design) |

## Principles

- New seeds come only from breeding, with no recipes and no loot. The starting crops are vanilla crops.
- All content and balancing is JSON, so that a modpack and KubeJS can add, change and remove it.
- CropsNH is licensed under LGPL-3.0. Do not copy its code or textures.

## Genome

Six genes with two alleles each: Growth, Yield, Fertility, Resilience (1–10), Climate and Trait.

- Two dominant numbers express the higher one, a dominant one hides a recessive one, two recessive ones (8–10) express their average, rounded down. So a value above 7 needs two recessive alleles.
- Climate and Trait show only when purebred; a mixed pair expresses `temperate` or `none`. Traits come only from mutation.
- Alleles are kept in ascending order, because it does not matter which parent gave which.
- Nutrient demand is Growth + Yield. It stops one perfect plant from being the best choice everywhere.
- **Planned:** the effects of Climate (the biomes a plant grows best in; Resilience tolerates the wrong one) and of the traits Nocturnal (faster at night, slower by day), Luminous (emits light) and Double Harvest (chance of a double harvest). Frugal is built.
- **Planned:** move the range 1–10 and the recessive limit 8 from `NumericGene` into the settings.

## Crop sticks

- They stand on farmland and dirt blocks, because later trees grow on grass and dirt. An axe breaks them in 1 second, anything else in 3, so that nobody breaks them by accident.
- A vanilla crop planted directly on farmland stays a vanilla plant without a genome.
- The **Spade** takes a plant out without breaking the sticks, so that their soil values are kept.
- **Open:** that crossed sticks cannot be planted by hand is an assumption.

## Soil values

- Plants never die from bad supply; they only grow slower.
- The ground covers a demand of 6 for free, enough for every crop with its default genome, so beginners need no fertilizer. New crop files must keep to this (a game test checks it).
- More Nutrients never make a plant faster than normal: the user decided against a growth bonus, so that Growth stays worth breeding.
- **Open:** filling the sticks with pipes, hoppers or dispensers; showing wet sticks in the world.

## Subsoil and biome

**Planned.** A crop can also require a **subsoil** (the block below the soil, for example an ore) and a **biome**. Both are optional.

**Open:** names and format in the crop file (proposal: `subsoil` like `soil`, `biome` as biome, list or tag); whether the plant falls out or stops growing when a requirement is not met; whether a child of crossbreeding must meet them; how the biome relates to the Climate gene; what Jade and the Crop Analyzer show; when they are built. The EMI views already have a place for both.

## Seeds

- A seed with the default genome is the normal item of the crop (for example a vanilla potato), also when it comes back from the sticks. The user decided against always giving `fabcrops:seed`. Every other seed is `fabcrops:seed`, one item for all crops, because data packs cannot add items.
- Every crop must look different: an own texture `textures/item/seed/<name>.png`, otherwise the crop's icon on a seed bag. **Planned:** own textures for this mod's crops.
- EMI treats all seeds of a crop as the same thing, whatever their genome.

## Growth and harvest

- Nothing about growth is random, so the remaining time is exact. Chances are set per 5 seconds and scaled to the growth tick, so `tick_interval` does not change them. The tick is 2 seconds so that accelerators can ripen a plant in 2.
- A harvest never gives an extra seed; plants are multiplied only with crossed sticks. Breaking the sticks or losing the soil always returns the seed, so a bred plant is never lost.
- The user found the first pace too tedious; the settings since 0.24.0 are the faster values they chose, the growth times of the MA tiers included.
- **Open:** whether plants need light.

### Growth accelerators

- Blocks below the soil make a plant faster; they are the endgame of growth speed. A tier 1 crop with Growth 10 over a full column of all six MA accelerators ripens in 2 seconds, a tier 5 crop in 4. Fab Crops brings none of its own.
- Every tier is worth the same step: a full column up to a tier is about 2.05 times as fast as one up to the tier below. An additive bonus equal for all tiers was rejected, because higher tiers then saved only a few seconds. The calculation is in the Claude Sheet "Fab Crops growth accelerators vs Mystical Agriculture".
- An accelerated plant uses its supply faster by the same factor, so a harvest costs the same.
- Random ticks of other mods do nothing to crop sticks; only the data map counts.
- **Open:** whether the Crop Analyzer shows the acceleration.

## Crops of other mods

- A crop file for another mod is in that mod's namespace with a `mod_loaded` condition; without it, unknown items stop the world from loading. Soils of other mods are optional tag entries.
- Limits: only the model of the named `plant` block is drawn (Farmer's Delight's rice lacks its upper part), and rules in the other mod's code do not apply.

### Mystical Agriculture

Fab Crops takes over all crops of Mystical Agriculture (MA). This opens many resources to breeding and is meant to make MA harder.

- MA crops come only from breeding; MA's seed recipes are removed. A modpack can bring one back with a data pack.
- An MA crop grows only on the essence farmland of its tier or a higher one, so MA's farmland stays a step of the climb. The Elemental crops are tier 2.
- Each family has members on every step, so that it is climbed farmland by farmland. A crop can be in several, which links them. *Farm* is the way in: the vanilla crops give Inferium and the first animals, from there *Stone* and *Water* open; *Mob* is entered from *Farm*, *End* through Enderman or Sculk. *Alloy* is its own family so that *Metal* does not get too large.
- Crop files are generated from the table and have the conditions of MA's own seed recipes, so crops for resources of missing mods are left out. A game test notices an MA crop missing from the table.
- Ferrowheat was removed; the Iron crop replaces it.

**Open (built without a decision):** the values per tier and the default genome; 1 essence per harvest at Yield 1 with MA's essence recipes unchanged; the seed shows the essence as icon, MA's seed items are not used; essence farmland has the nutrients of normal farmland.

**Open:**

- Whether removing the seed recipes needs a switch in the settings.
- What soil crops above Supremium need (only addons have some).
- Whether Fab Crops alone needs more crops that can only be bred than the Rubber Dandelion.
- Whether it is wanted that *Mob*, *Alloy* and *End* have no tier 1 member.

## Breeding

- One ripe parent gives an exact copy without mutation: the only way to multiply a bred plant. Two parents are crossed, allele by allele, also between different crops.
- Dominance is not inherited, it follows from the value.
- Fertilizer makes only good mutations more likely and costs both parents Nutrients. An infested parent doubles all chances, good and bad: free but risky. Both stack.
- Breeding and the Crop Analyzer use the same chances (class `Chances`), so they always agree.

## New crops through crossbreeding

- **Recipes** (two parent crops, a chance, the genes both parents need) are for special crosses, also across families. They are checked first, each with its own chance. Fab Crops has one, the Rubber Dandelion.
- EMI has two views, designed on the canvas "EMI views" (https://claude.ai/artifact/XJDwYFx2i8yMFrEcJYwzp3, private) and in [design/emi-views](design/emi-views/README.md): **Crossbreeding** is about the seed, with a 3D scene of the setup (with LDLib2); **Crop** is about what a crop produces and opens from its harvest items.

## Crop families

The counterpart of the mutation pools of CropsNH. A family is a tag of the crop registry.

- If both parents share a family, every member that can grow on the soil below the sticks has the same chance, the parents included, as in CropsNH. This replaced a fixed family chance and weights. Members that cannot grow there are left out before the chances are split, so no attempt is lost.
- `tier` orders the EMI view and names the farmland of MA crops; it does not limit the child.
- `requires` in the crop file leaves a crop out if the parents lack the genes.
- EMI shows one view per family with a row per tier, because every pair of parents would give too many entries.
- **Open:** that parent crops are never left out for `requires`; the translation key `family.<namespace>.<family>`; which families exist without MA (none now); whether families need a folder of their own if crop tags are used for something else.

## Weeds

- Weeds do not look like a crop: vines that climb the sticks. Only fully grown weeds spread, so the player has time to react. Infested plants grow slower but are never lost and do not spread.
- Players can let weeds in on purpose for the higher mutation chances.
- Nutrients in empty sticks and Underfed neighbours attract weeds.
- Plant Fiber is the only by-product: compost, weak fertilizer, and Mulch against weeds. There is no separate sickness.
- Two fertilizers better than bone meal, Ammonium Sulfate (50 Nutrients) and NPK Fertilizer (100), come from Fab Core, which also gives them their values ([its design](../../fab-core/docs/decisions/chemistry.md#fertilizer)). Fab Crops has no fertilizer item of its own.
- **Planned:** a button "Infested" next to "With Fertilizer" in the Crop Analyzer. It needs a mockup first.

## Crop Analyzer

Mockups: [design/crop-analyzer](design/crop-analyzer/README.md) (the dark frame; what it shows comes from version D and the tabs from proposal A).

- Parents are plants in the world, seeds, or one of each. The crossed sticks are always the last of the selection, because the soil below them decides the child; they need not be near the parents.
- It and the Seed Cabinet have the look of [Fab Core's machine screens](../../fab-core/docs/design/machine-ui/README.md) (Fabio, 2026-12-31), no longer the copper case.
- Tabs **Genes** and **Crops**: two parents can have many children, whose percentages did not fit in one row.
- **Open:** whether it also takes over the Seed Analyzer; the price of its recipe.

## Seed Analyzer

**Planned.** It reveals the hidden alleles; without it players see only expressed values. Jade and the tooltips show both alleles for now, which helps with testing; hide them when it exists.

## Seed Cabinet

Mockups: [design/seed-cabinet](design/seed-cabinet/README.md) (the dark frame with the layout of version A).

- 3 × 2 × 1, looks like an old wooden seed cabinet, stores any number of `fabcrops:seed`, but no vanilla seeds. It keeps them when broken, like a shulker box.
- Built in Java, not with MBD2, which can neither store any number of genomes nor show this screen.
- Hoppers and pipes put seeds in, but only players take them out.
- A **Cheat** tab in creative mode gives any seed with any genes.
- **Open:** the crafting recipe; the item tag `fabcrops:seed_cabinet` for what it stores; whether the row tooltip hides alleles once the Seed Analyzer exists; under which family a crop without one shows (now only "All seeds").

## Managed Greenhouse

An MBD2 multiblock of Fab Crops (`fabcrops:managed_greenhouse`), built of Fab Core's blocks with its machine screen and hatches ([Multiblocks](../../fab-core/docs/decisions/multiblocks.md)). For it, Fab Core, MBD2 and LDLib2 became required.

- No closed room: base frame, corner posts and glass roof, open sides. 7 crop sticks wide, 3 to 10 rows long. Any block may stand on the floor or be the soil; it serves only crop sticks.
- It keeps Moisture and Nutrients up, removes weeds and harvests, all for FE; without energy it does nothing. Two switches, both on for a new greenhouse: remove weeds (off to use infestation for mutations) and harvest. A harvest happens only if all of it fits into the output.
- **Open (Claude's choices):** the energy of a growth tick is taken at once, all or nothing; weeds stay when their Plant Fiber does not fit; the strongest fertilizer goes first; harvesting costs no extra energy and comes before weeding.
- **Open:** the controller has no recipe yet (creative tab only). The pattern needs Create's Metal Girder.
- Its predicates are copies of Fab Core's; when Fab Core's hatches change, import again.
- Not yet confirmed in game: that it forms, its hatches, its screen and status lamp.

## Fab Core integration

Fab Crops gives Fab Core raw materials that only breeding provides, so that the two mods depend on each other. The first is rubber ([Rubber](../../fab-core/docs/decisions/stages.md#rubber)).

- The **Rubber Dandelion** (*Taraxacum kok-saghyz*, whose roots gave rubber in the Second World War) is bred from two vanilla dandelions with Yield 6 or more and gives Latex. No tree is needed.
- Yield gives more latex. There is no gene for latex content: it would change the genome of every crop for one crop.
- Latex is an item of Fab Core; the crop file is in Fab Crops, in Fab Core's namespace.
- **Open:** growth time, harvest, genome and the 20 % chance. Not yet seen in game: the plant looks.

## Modpack integration

- KubeJS should be able to change everything that is a data pack file; this is **not tested** yet.
- **Open:** KubeJS events, for example on harvest and crossbreeding, for effects that JSON cannot describe.

## Roadmap

1. Next: the Seed Analyzer and the "Infested" button.
2. About 15 crops in several tiers, with their own seed textures.
3. Climate and traits; more vanilla crops; later trees and more machines.
