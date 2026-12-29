---
navigation:
  parent: machine_groups/chemistry.md
  title: Air Separator
  icon: fabcore:air_separator
  position: 6
item_ids:
  - fabcore:air_separator
since: "0.29.0"
---

# Air Separator

The Air Separator takes Compressed Air apart into nitrogen, oxygen and argon. The [Kroll Reactor](kroll_reactor.md)
needs the argon for titanium, the [Haber-Bosch Converter](haber_bosch_converter.md) the nitrogen for ammonia.
You have breathed argon all your life. It did nothing, and that is what it is good at.

## How it works

Air is about 78 % nitrogen, 21 % oxygen and almost 1 % argon. To separate them, the air is compressed, cleaned and
cooled until it turns liquid, at nearly 200 °C below zero. The liquid runs down over the trays of a tall column while
vapour rises through it. Nitrogen boils first and leaves at the top, oxygen boils last and collects at the bottom, and
argon gathers in between, where it is drawn off. The column stands in a cold box, a casing filled with insulation.

Argon reacts with nothing. That is why hot metals and molten silicon are kept under it.

The Air Separator runs on FE and takes Compressed Air from the [Blowing Engine](blowing_engine.md).

## Crafting

<RecipeFor id="air_separator" />

## Building it

<GameScene zoom="1.3" interactive={true}>
  <ImportStructure src="scenes/air_separator_structure.snbt" />
</GameScene>

The Air Separator is 3 × 7 × 3 blocks (width × height × depth) of <ItemLink id="fabcore:aluminium_casing" />. The centre
blocks of the second to the sixth layer may be anything, also air.

Place the controller, <ItemLink id="fabcore:air_separator" />, in the middle of the front bottom row. It forms by
itself.

## Formed

<GameScene zoom="1.3" interactive={true}>
  <ImportStructure src="scenes/air_separator_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="3" y="7" z="3" />
</GameScene>

Formed, the machine keeps its blocks. The Aluminium Casing blocks join into one frame: the bevelled edge stays only
around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 1 input tank of 8000 mB for Compressed Air
- 3 output gas tanks of 16 000 mB for nitrogen, oxygen and argon
- FE storage of 409 600 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| 1000 mB Compressed Air | 750 mB Nitrogen, 200 mB Oxygen, 50 mB Argon | 10 s | 2048 FE/t |

One Air Separator makes as much argon as one Kroll Reactor uses, and takes half of the air of one Blowing Engine.

Gas that no longer fits goes back into the air, so a full tank does not stop the machine. You can change that with the
void mode on its screen. The [Chemical Reactor](chemical_reactor.md) needs oxygen for sulfuric acid, and so do the
[Pressure Leach Vessel](pressure_leach_vessel.md) and the machines of stage 7.

Before: [Blowing Engine](blowing_engine.md). Next: [Kroll Reactor](kroll_reactor.md),
[Haber-Bosch Converter](haber_bosch_converter.md)

Production lines: [Titanium](../lines/titanium.md), [Silicon and Chips](../lines/chips.md), [Carbon Composites](../lines/carbon_composites.md)
