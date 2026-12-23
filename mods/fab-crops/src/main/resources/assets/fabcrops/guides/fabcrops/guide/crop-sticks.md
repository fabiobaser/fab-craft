---
navigation:
  title: Crop Sticks
  parent: index.md
  icon: crop_sticks
  position: 10
item_ids:
  - crop_sticks
  - spade
since: "0.3.0"
---

# Crop Sticks

<RecipeFor id="crop_sticks" />

<GameScene zoom="4">
  <Block x="0" id="minecraft:farmland" />
  <Block x="2" id="minecraft:farmland" />
  <Block x="2" y="1" id="crop_sticks" />
  <Block x="0" y="1" id="crop_sticks" p:crossed="true" />
  <BlockAnnotation x="2" y="1">Crop Sticks hold one plant.</BlockAnnotation>
  <BlockAnnotation x="0" y="1">Crossed Crop Sticks are for breeding.</BlockAnnotation>
</GameScene>

**Simple sticks** hold one plant. Right-click them with a seed to plant it. They can stand on farmland, grass and dirt, but
each crop grows only on its own soil. All crops so far need farmland.

**Crossed sticks** are for [breeding](breeding.md). Use a second <ItemLink id="crop_sticks" /> on empty sticks to make them.
You cannot plant seeds in them.

Break the sticks with an axe. This takes 1 second, and 3 seconds without an axe. You also get the seed of the plant.

Crop Sticks also store water and fertilizer, see [Soil](soil.md).

## Spade

<RecipeFor id="spade" />

Use the <ItemLink id="spade" /> on a plant to take it out. You get its seed, and the harvest too if it is ripe. The sticks
stay and keep their soil values. Use it on empty crossed sticks to turn them back into simple sticks.

## Without Sticks

A crop that you plant on farmland without sticks is a normal plant. It has no genome.
