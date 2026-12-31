---
navigation:
  parent: mechanics.md
  title: Fluid Ladle
  icon: fabcore:fluid_ladle
  position: 9
item_ids:
  - fabcore:fluid_ladle
since: "0.50.0"
---

# Fluid Ladle

The Fluid Ladle carries liquids between machines by hand, from the end of the first stage on. Foundries poured metal this
way for centuries. The archive still recommends gloves.

It holds 4,000 mB of one liquid, and any amount below that: an ingot is 144 mB, so a full ladle carries the metal for 27
of them. A bucket only moves exactly 1,000 mB. Gases such as Compressed Air do not stay in it. Its tooltip and the bar
on the item show how full it is.

## In a machine's screen

Pick the ladle up with the mouse and click a tank:

| Click | What happens |
|---|---|
| Left | the ladle takes up as much as it has room for |
| Right | the ladle pours as much as the tank has room for |

This works in the screens of all machines and hatches. An output tank only gives.

## Without the screen

Sneak and right-click a machine, a hatch or a tank with the ladle. If the block takes the liquid, the ladle pours it
in. Otherwise the ladle takes up what the machine has made. Every block of a finished machine counts.

Right-click a water source, or another liquid in the world, to take up 1,000 mB.

## Emptying it

To get rid of a rest that fits nowhere, put the ladle alone into a crafting grid. The liquid is lost.

## Crafting

<RecipeFor id="fluid_ladle" />
