---
navigation:
  title: New Crops
  parent: index.md
  icon: minecraft:wheat_seeds
  position: 50
since: "0.13.0"
since_sections:
  Crop families: "0.21.0"
---

# New Crops

Some crops exist only through breeding. You need the right two parents, and often both parents need certain genes. Then
each child has a chance to be the new crop.

If JEI or EMI is installed, look up a seed there. It shows both parents, the chance, the genes they need, the soil and the
genome of a new seed, and what you can breed from it. With LDLib2 installed, it also shows the setup in 3D: both
parents ripe on their soil, with crossed crop sticks between them.

## Crossbreeding recipes

A crossbreeding recipe names two parent crops, the new crop, its chance and the genes both parents need. Fab Crops
has one, if Fab Core is installed: two dandelions with Yield 6 or more give the [Rubber Dandelion](rubber-dandelion.md). Modpacks
add more with data packs.

## Crop families

Crops belong to families. If both parents are in the same family, the child can be any crop of that family, the
parent crops included, and each has the same chance. The chances of [crossbreeding recipes](#crossbreeding-recipes) from
both parents come first; the family shares the rest.

- Only crops that can grow on the soil below the crossed crop sticks count. With 5 crops in a family of which 4 grow on
  the soil, each of the 4 has a chance of 25%.
- Some crops need certain genes in both parents. Without them, the crop does not count.
- Two parents of the same crop can also give another crop of their family.
- If the parents share several families, the crops of all of them count, each once.

If JEI or EMI is installed, look up a seed there. The Crop Family view lists all crops of a family by tier. The tooltip of each
seed shows its tier and the genes both parents need. The Crop view lists the families of a crop.

With [Mystical Agriculture](mystical-agriculture.md) installed, Fab Crops has families for its crops. Modpacks can add more.
