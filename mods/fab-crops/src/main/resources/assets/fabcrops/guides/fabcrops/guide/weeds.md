---
navigation:
  title: Weeds
  parent: index.md
  icon: plant_fiber
  position: 35
item_ids:
  - plant_fiber
  - mulch
since: "0.19.0"
---

# Weeds

Weeds grow in empty <ItemLink id="crop_sticks" />, simple and crossed. Each sticks have a 0.5% chance every 5 seconds, so
empty sticks get weeds after about 17 minutes. [Nutrients](soil.md) in the empty sticks attract them: with 100% the chance
is 3 times as high, with 50% twice as high. Next to an **Underfed** plant it is 3 times as high again. Do not fertilize
sticks before you plant something in them.

Weeds are vines that climb up the sticks. They take 2% Nutrients per minute out of the sticks, and so do the
vines of an infested plant. Weeds in crossed sticks stop them from breeding. You cannot plant a seed in sticks with weeds.

## Spreading

Weeds are fully grown after 2 minutes, when they reach the top of the sticks. Then they spread: every 5 seconds there is a 5% chance that they move to one of the
four sides.

- Empty sticks there get young weeds.
- A plant there becomes **Infested**. Each point of its [Resilience](genetics.md) lowers the chance by 10%, so a plant
  with Resilience 10 is immune.

Only weeds spread. Infested plants do not.

## Infested Plants

You see an infested plant by the vines on its sticks. It grows at half speed and gives only 75% of its harvest. It never dies, and it stays infested until you
clean it.

An infested parent is also good for something: all [mutations](breeding.md) are twice as likely, the bad ones too. You can
let weeds in on purpose to get more mutations. With fertilizer as well, a number goes up with 20% and down with 10%.

## Hoe

Use any hoe on weeds to take them out, or on an infested plant to clean it. The plant stays. You get 1 or 2
<ItemLink id="plant_fiber" />. Breaking sticks with weeds gives Plant Fiber too.

## Plant Fiber

- Use it on crop sticks to add 5% [Nutrients](soil.md).
- Put it into a composter.
- Craft 4 of it into <ItemLink id="mulch" />.

<RecipeFor id="mulch" />

## Mulch

Use <ItemLink id="mulch" /> on crop sticks, with or without a plant. For 60 minutes, no weeds grow in them and the plant
cannot become infested. You see the mulch at the bottom of the sticks. Mulch does not work on sticks that already have
weeds, and it does not clean an infested plant.
