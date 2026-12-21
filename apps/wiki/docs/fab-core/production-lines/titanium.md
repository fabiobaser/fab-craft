---
title: Titanium
sidebar_position: 6
since: "0.26.0"
---
Hot titanium reacts with air, so it cannot be smelted with carbon like iron. The line of [stage 6](../stage-6/index.md) uses
the Kroll process: the ore becomes liquid titanium tetrachloride, which molten magnesium reduces to metal under argon.
The magnesium goes round in a loop with the [Electrolytic Cell](../stage-5/electrolytic-cell.md) of stage 5.

| Step | Machine | Input | Output |
|---|---|---|---|
| 1 | [Magnet Separator](../stage-6/magnet-separator.md) | <Item id="minecraft:sand" /> | 25 % <Item id="fabcore:ilmenite_sand" /> |
| 2 | [Slag Furnace](../stage-6/slag-furnace.md) | 2 <Item id="fabcore:ilmenite_sand" /> + <Item id="ftbmaterials:coal_coke_gem" /> | <Item id="fabcore:titanium_slag" />, 50 % <Item id="fabcore:pig_iron" /> |
| 3 | [Chlorinator](../stage-6/chlorinator.md) | <Item id="fabcore:titanium_slag" /> + <Item id="ftbmaterials:coal_coke_gem" /> + 500 mB Chlorine | 500 mB Titanium Tetrachloride |
| 4 | [Kroll Reactor](../stage-6/kroll-reactor.md) | 500 mB Titanium Tetrachloride + 2 <Item id="fabcore:magnesium_ingot" /> + 100 mB Argon | <Item id="fabcore:titanium_sponge" />, 2 <Item id="fabcore:magnesium_chloride" /> |
| 5 | [Vacuum Remelter](../stage-6/vacuum-remelter.md) | 2 <Item id="fabcore:titanium_sponge" /> | <Item id="ftbmaterials:titanium_ingot" /> |
| 6 | [Rolling Mill](../stage-6/rolling-mill.md) | <Item id="ftbmaterials:titanium_ingot" /> | <Item id="ftbmaterials:titanium_plate" /> |

## The magnesium loop

| Machine | Input | Output |
|---|---|---|
| [Leaching Plant](../stage-5/leaching-plant.md) (5) | 1000 mB Brine + 200 mB Hydrogen Chloride + <Item id="fabcore:quicklime" /> | <Item id="fabcore:magnesium_chloride" /> |
| [Electrolytic Cell](../stage-5/electrolytic-cell.md) (5) | <Item id="fabcore:magnesium_chloride" /> | <Item id="fabcore:magnesium_ingot" />, 500 mB Chlorine |

The Kroll Reactor gives back as much magnesium chloride as it takes magnesium. The Electrolytic Cell splits it into
magnesium for the Kroll Reactor and chlorine for the Chlorinator, and even makes twice the chlorine the Chlorinator
uses. So the Leaching Plant is only needed to start the loop and to make up for losses: two magnesium chloride from
brine are enough for a first batch.

## Notes

- **Per ingot:** two sponges, so two slag, four ilmenite sand and on average 16 sand, 4 coke and 200 mB argon.
- **Raw titanium ore,** if you have some, goes straight into the Slag Furnace: with one coke it gives 2 titanium slag.
- **Gases:** chlorine comes from the loop (or from brine in a Mekanism Electrolytic Separator), hydrogen chloride from a
  Mekanism Chemical Infuser, argon is a gas that Fab Core adds to Mekanism.
- **By-products:** the pig iron from the Slag Furnace goes into the [Bessemer Converter](../stage-4/bessemer-converter.md)
  of the [Steel](./steel.md) line.
- **Shapes:** the Rolling Mill rolls rods into wire; the [Extrusion Press](../stage-5/extrusion-press.md) presses ingots
  into rods.

Titanium plates make the <Item id="fabcore:titanium_casing" /> of stage 7.
