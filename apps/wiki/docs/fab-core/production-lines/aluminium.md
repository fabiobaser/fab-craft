---
title: Aluminium
sidebar_position: 5
since: "0.26.0"
---
Aluminium holds on to its oxygen so tightly that no fire can free it. The line of [stage 5](../stage-5/index.md) has two
processes: the Bayer process makes pure alumina from bauxite (steps 1 to 3), and the Hall-Héroult process splits the
alumina with electric current (step 4).

| Step | Machine | Input | Output |
|---|---|---|---|
| 1 | [Ball Mill](../stage-5/ball-mill.md) | 2 <Item id="ftbmaterials:bauxite_dust" /> + 1000 mB Water | 1000 mB Bauxite Slurry |
| 2 | [Leaching Plant](../stage-5/leaching-plant.md) | 1000 mB Bauxite Slurry + 200 mB Sodium | 2 <Item id="fabcore:alumina_hydrate" />, <Item id="fabcore:red_mud" /> |
| 3 | [Calciner](../stage-5/calciner.md) | <Item id="fabcore:alumina_hydrate" /> | <Item id="fabcore:alumina" /> |
| 4 | [Electrolytic Cell](../stage-5/electrolytic-cell.md) | 2 <Item id="fabcore:alumina" /> + <Item id="ftbmaterials:graphite_ingot" /> | 2 <Item id="ftbmaterials:aluminum_ingot" /> |
| 5 | [Rolling Mill](../stage-6/rolling-mill.md) (6) or [Steam Hammer](../stage-4/steam-hammer.md) (4) | <Item id="ftbmaterials:aluminum_ingot" /> | <Item id="ftbmaterials:aluminum_plate" /> |

- **Per ingot:** one bauxite dust and half a graphite ingot. The graphite is the anode that burns away in the cell.
- **Sodium** stands for the caustic soda of the Bayer process. It is a Mekanism gas: an Electrolytic Separator splits
  brine into sodium and chlorine. Keep the chlorine: the [Titanium](./titanium.md) line needs it.
- **Power:** every machine of this line uses FE. The Electrolytic Cell uses the most: 512 FE per tick.
- **By-products:** red mud is left over.
- **Shapes:** the [Extrusion Press](../stage-5/extrusion-press.md) presses ingots into rods and a block of aluminium into 18
  <Item id="fabcore:aluminium_profile" />; the Rolling Mill rolls rods into wire.

Alumina is also the abrasive of the [Lapping Machine](../stage-7/lapping-machine.md) and, with a copper plate, the
<Item id="fabcore:ceramic_board" /> in the Calciner. Aluminium plates make the
<Item id="fabcore:aluminium_casing" /> of stage 6.
