---
navigation:
  parent: production_lines.md
  title: Aluminium
  icon: ftbmaterials:aluminum_ingot
  position: 5
since: "0.26.0"
---

# Aluminium

Aluminium holds on to its oxygen so tightly that no fire can free it. The line has two
processes: the Bayer process makes pure alumina from bauxite (steps 1 to 3), and the Hall-Héroult process splits the
alumina with electric current (step 4).

| Step | Machine | Input | Output |
|---|---|---|---|
| 1 | [Ball Mill](../machines/ball_mill.md) | 2 <ItemLink id="ftbmaterials:bauxite_dust" /> + 1000 mB Water | 1000 mB Bauxite Slurry |
| 2 | [Leaching Plant](../machines/leaching_plant.md) | 1000 mB Bauxite Slurry + 200 mB Sodium | 2 <ItemLink id="fabcore:alumina_hydrate" />, <ItemLink id="fabcore:red_mud" /> |
| 3 | [Calciner](../machines/calciner.md) | <ItemLink id="fabcore:alumina_hydrate" /> | <ItemLink id="fabcore:alumina" /> |
| 4 | [Electrolytic Cell](../machines/electrolytic_cell.md) | 2 <ItemLink id="fabcore:alumina" /> + <ItemLink id="ftbmaterials:graphite_ingot" /> | 2 <ItemLink id="ftbmaterials:aluminum_ingot" /> |
| 5 | [Rolling Mill](../machines/rolling_mill.md) (6) or [Steam Hammer](../machines/steam_hammer.md) (4) | <ItemLink id="ftbmaterials:aluminum_ingot" /> | <ItemLink id="ftbmaterials:aluminum_plate" /> |

- **Bauxite dust** comes from bauxite ore: the [Jaw Crusher](../machines/jaw_crusher.md) breaks each ore into one dust, with
  50 mB of steam.
- **Per ingot:** one bauxite dust and half a graphite ingot. The graphite is the anode that burns away in the cell.
- **Graphite** is baked in the [Calciner](../machines/calciner.md) from 2 <ItemLink id="ftbmaterials:coal_coke_dust" />, which the
  Jaw Crusher grinds from coke. You need it before the Electrolytic Cell: its controller takes graphite too.
- **Sodium** stands for the caustic soda of the Bayer process. It is a Mekanism gas: the
  [Electrolyzer](../machines/electrolyzer.md) splits brine into sodium and chlorine. Keep the chlorine: the [Titanium](titanium.md) line needs it.
- **Power:** every machine of this line uses FE. The Electrolytic Cell uses the most: 512 FE per tick.
- **By-products:** red mud is left over.
- **Shapes:** the [Extrusion Press](../machines/extrusion_press.md) presses ingots into rods and a block of aluminium into 18
  <ItemLink id="fabcore:aluminium_profile" />; the Rolling Mill rolls rods into wire.

Alumina is also the abrasive of the [Lapping Machine](../machines/lapping_machine.md) and, with a copper plate, the
<ItemLink id="fabcore:ceramic_board" /> in the Calciner. Aluminium plates make the
<ItemLink id="fabcore:aluminium_casing" /> of stage 6.
