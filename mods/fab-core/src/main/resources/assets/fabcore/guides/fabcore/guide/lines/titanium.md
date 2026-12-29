---
navigation:
  parent: production_lines.md
  title: Titanium
  icon: ftbmaterials:titanium_ingot
  position: 6
since: "0.26.0"
---

# Titanium

Hot titanium reacts with air, so it cannot be smelted with carbon like iron. The line uses
the Kroll process: the ore becomes liquid titanium tetrachloride, which molten magnesium reduces to metal under argon.
The magnesium goes round in a loop with the [Electrolytic Cell](../machines/electrolytic_cell.md) of stage 5.

| Step | Machine | Input | Output |
|---|---|---|---|
| 1 | [Magnet Separator](../machines/magnet_separator.md) | <ItemLink id="minecraft:sand" /> | 25 % <ItemLink id="fabcore:ilmenite_sand" /> |
| 2 | [Slag Furnace](../machines/slag_furnace.md) | 2 <ItemLink id="fabcore:ilmenite_sand" /> + <ItemLink id="ftbmaterials:coal_coke_gem" /> | <ItemLink id="fabcore:titanium_slag" />, 50 % <ItemLink id="fabcore:pig_iron" /> |
| 3 | [Chlorinator](../machines/chlorinator.md) | <ItemLink id="fabcore:titanium_slag" /> + <ItemLink id="ftbmaterials:coal_coke_gem" /> + 500 mB Chlorine | 500 mB Titanium Tetrachloride |
| 4 | [Kroll Reactor](../machines/kroll_reactor.md) | 500 mB Titanium Tetrachloride + 2 <ItemLink id="fabcore:magnesium_ingot" /> + 100 mB Argon | <ItemLink id="fabcore:titanium_sponge" />, 2 <ItemLink id="fabcore:magnesium_chloride" /> |
| 5 | [Vacuum Remelter](../machines/vacuum_remelter.md) | 2 <ItemLink id="fabcore:titanium_sponge" /> | <ItemLink id="ftbmaterials:titanium_ingot" /> |
| 6 | [Rolling Mill](../machines/rolling_mill.md) | <ItemLink id="ftbmaterials:titanium_ingot" /> | <ItemLink id="ftbmaterials:titanium_plate" /> |

## The magnesium loop

| Machine | Input | Output |
|---|---|---|
| [Leaching Plant](../machines/leaching_plant.md) (5) | 1000 mB Brine + 200 mB Hydrogen Chloride + <ItemLink id="fabcore:quicklime" /> | <ItemLink id="fabcore:magnesium_chloride" /> |
| [Electrolytic Cell](../machines/electrolytic_cell.md) (5) | <ItemLink id="fabcore:magnesium_chloride" /> | <ItemLink id="fabcore:magnesium_ingot" />, 500 mB Chlorine |

The Kroll Reactor gives back as much magnesium chloride as it takes magnesium. The Electrolytic Cell splits it into
magnesium for the Kroll Reactor and chlorine for the Chlorinator, and even makes twice the chlorine the Chlorinator
uses. So the Leaching Plant is only needed to start the loop and to make up for losses: two magnesium chloride from
brine are enough for a first batch.

## Notes

- **Per ingot:** two sponges, so two slag, four ilmenite sand and on average 16 sand, 4 coke and 200 mB argon.
- **Raw titanium ore,** if you have some, goes straight into the Slag Furnace: with one coke it gives 2 titanium slag. A furnace
  does not smelt it.
- **Gases:** chlorine comes from the loop (or from brine in the [Electrolyzer](../machines/electrolyzer.md)), hydrogen chloride
  from the [Chemical Reactor](../machines/chemical_reactor.md), argon from the [Air Separator](../machines/air_separator.md), which takes it out of
  Compressed Air. Build it before the Kroll Reactor; it needs no titanium.
- **By-products:** the pig iron from the Slag Furnace goes into the [Bessemer Converter](../machines/bessemer_converter.md)
  of the [Steel](steel.md) line.
- **Shapes:** the Rolling Mill rolls rods into wire; the [Extrusion Press](../machines/extrusion_press.md) presses ingots
  into rods.

Titanium plates make the <ItemLink id="fabcore:titanium_casing" /> of stage 7.
