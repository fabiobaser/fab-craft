---
navigation:
  title: Seed Cabinet
  parent: index.md
  icon: seed_cabinet
  position: 50
item_ids:
  - seed_cabinet
since: "0.26.0"
since_sections:
  Cheating Seeds: "0.27.0"
---

# Seed Cabinet

<RecipeFor id="seed_cabinet" />

The <ItemLink id="seed_cabinet" /> stores any number of bred seeds. It is 3 blocks wide and 2 high. You place it as a
whole, like a bed: it needs room for all six blocks, and its front faces you. Breaking any part breaks all of it.

It takes only bred seeds, the <ItemLink id="seed" /> items. Vanilla seeds such as
<ItemLink id="minecraft:wheat_seeds" /> stay out.

## Putting Seeds In

- Put seeds into the **Deposit** slot, or shift-click them in your inventory.
- **Store all** puts all seeds of your inventory in at once.
- Hoppers and pipes can put seeds in at every part of the cabinet. They cannot take seeds out.

## Finding Seeds

On the left are the families of the stored crops. Click a family to open it and see its crops, and click a crop to see
only its seeds. **All seeds** lists every crop, also those without a family. The search field at the top filters by the
name of the crop.

On the right is one line for each genome, with the amount and the expressed genes: Growth (Gr), Yield (Yi), Fertility
(Fe), Resilience (Re), Climate and Trait. Values of 8 and more are bright. Click a column head to sort by it, and click
it again to turn the order around. Hover over a line to see the whole genome with both [alleles](genetics.md).

## Taking Seeds Out

1. Click a line to select it. Its seed shows in the **Extract** slot.
2. Set the amount with **-** and **+** (hold Shift for steps of 16), or with **1**, **64** and **All**.
3. Press **Extract**. The seeds go into your inventory, as many as fit there.

Shift-click a line to take one stack at once.

## Cheating Seeds

In creative mode, the screen has a **Cheat** button next to the search field. It swaps the table for an editor of a
genome, and Extract for Give. Press it again to go back.

1. Pick a crop on the left. The list has every crop of the game, also those not stored; the search field filters it.
2. Set the two alleles of each gene with **-** and **+**. Climate and Trait step forward with a click and back with a
   right-click. **Is** shows the value that takes effect. **Reset** brings back the crop's own genome.
3. While **Both alleles** is on, a change sets both alleles at once, so the seed is purebred.
4. Set the amount and press **Give**. The seeds go into your inventory, not into the cabinet.

A seed with the crop's own genome is its plain seed, for example vanilla Wheat Seeds.

## Breaking It

A broken cabinet keeps its seeds, like a shulker box. Its item shows how many it holds, and placing it again brings
them back. In creative mode, an empty cabinet drops nothing.
