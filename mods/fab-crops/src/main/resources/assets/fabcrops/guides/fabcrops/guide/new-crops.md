---
navigation:
  title: New Crops
  parent: index.md
  icon: minecraft:iron_nugget
  position: 50
---

# New Crops

Some crops exist only through breeding. You need the right two parents, and often both parents need certain genes. Then
each child has a chance to be the new crop.

If EMI is installed, look up a seed there. It shows both parents, the chance, the genes they need, the soil and the
genome of a new seed, and what you can breed from it. With LDLib2 installed, it also shows the setup in 3D: both
parents ripe on their soil, with crossed crop sticks between them.

## Ferrowheat

<ItemImage id="seed" components='fabcrops:crop="fabcrops:ferrowheat"' scale="2" />

Ferrowheat grows iron nuggets.

| | |
| --- | --- |
| Parents | Wheat and Potato |
| Both parents need | Resilience 6 or more |
| Chance | 15% |

Normal Wheat has Resilience 3 and normal Potatoes have 4. Breed both to 6 first. Start with the Potato, then cross it with
the Wheat to pass on its Resilience.

## Crop families

Crops belong to families. If both parents are in the same family, each child has a 5% chance to be another crop of
that family instead of one of the parent crops. The chances of [new crops](#ferrowheat) from both parents come first.

- Each crop has a tier. A family gives only crops up to one tier above the highest parent, so you climb a family step by
  step.
- Some crops come more often than others, and some need certain genes in both parents.
- Two parents of the same crop can also give another crop of their family.
- As always, the child must be able to grow on the soil below the crossed crop sticks.

If EMI is installed, look up a seed there. The Crop Family view lists all crops of a family by tier. The tooltip of each
seed shows its tier, its weight (how often it comes against the others) and the genes both parents need. The Crop view
lists the families of a crop.

Fab Crops itself has no families yet. Modpacks can add them.
