---
navigation:
  title: Breeding
  parent: index.md
  icon: minecraft:bone_meal
  position: 40
since: "0.13.0"
---

# Breeding

Crossed <ItemLink id="crop_sticks" /> get a new plant from the **ripe** plants on their four sides. Plants at the corners do
not count.
Our ancestors bred plants for ten thousand years without knowing why it worked.

## One Parent: Copy

<GameScene zoom="4">
  <ImportStructure src="scenes/copy.snbt" />
  <BlockAnnotation x="1" y="1">A ripe plant</BlockAnnotation>
  <BlockAnnotation x="0" y="1">An exact copy of the plant grows here.</BlockAnnotation>
</GameScene>

The new plant is an exact copy. This is the only way to multiply a bred plant.

## Two Parents: Cross

<GameScene zoom="4">
  <ImportStructure src="scenes/cross.snbt" />
  <BlockAnnotation x="2" y="1">Parent: Wheat</BlockAnnotation>
  <BlockAnnotation x="1" y="1">The child grows here.</BlockAnnotation>
  <BlockAnnotation x="0" y="1">Parent: Potato</BlockAnnotation>
</GameScene>

For each gene, the child gets one random allele from each parent. With more than two ripe plants around the sticks, two
random ones are the parents.

If the parents are different crops, the child is one of the two, but it still gets genes from both. This way you can bring a
good gene from one crop into another. Some pairs can also give a [new crop](new-crops.md).

## Time

Every 5 seconds, the chance of a child is 3% for each point of Fertility. With two parents, their average
counts.

| Fertility | Average time |
| --- | --- |
| 3 | just under a minute |
| 5 | 32 seconds |
| 10 | 15 seconds |

Crossed sticks with [weeds](weeds.md) do not breed. The child starts as a young plant in simple sticks. The second sticks are used up. The parents do not change.

## Mutation

When two parents breed, each allele they pass on has a 10% chance to mutate:

- A number goes up or down by 1.
- The Climate moves one step, for example from Temperate to Hot.
- A missing Trait has a smaller chance of 1% to become a random Trait.

Mutation is the only way to get alleles that neither parent has. A copy never mutates.

**Fertilizer doubles only the good chances:** a number that goes up, and a new Trait. Bad mutations do not become more
likely. Both parents need at least 15% [Nutrients](soil.md). Each of them pays 15% for the child.

**An infested parent doubles all chances**, the good and the bad ones. See [Weeds](weeds.md).

## Tip

Breed two good plants until the child is better than both. Take out bad children with a <ItemLink id="spade" />, so that the
sticks stay. Use a <ItemLink id="crop_analyzer" /> to see before what two plants or seeds can give. Copy the child, and use it and its copy as the next parents.
