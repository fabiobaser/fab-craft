---
title: Metalworking Bench
sidebar_position: 4
since: "0.21.0"
items:
  - fabcore:metalworking_bench
  - fabcore:hammer
  - fabcore:file
  - fabcore:draw_plate
---
The Metalworking Bench makes metal parts by hand: plates, rods, gears, blades and wires. It is slower and dearer than
the machines of the later stages, but it is there from the first copper ingot on.

## Using it

Right-click the bench. Put an ingot (or, for wire, a rod) into the upper slot and a tool into the lower slot. The list
shows every part the material can become; a part that needs another tool or more material is greyed out. Choose a part
and take it from the result slot. Every part takes the material and one use of the tool. Shift-click on the result
makes as many parts as the material, the tool and your inventory allow.

| Part | Material | Tool |
|---|---|---|
| Plate | 2 ingots | <Item id="fabcore:hammer" /> |
| Rod | 1 ingot | <Item id="fabcore:file" /> |
| Gear | 4 ingots | <Item id="fabcore:hammer" /> |
| Blade | 2 ingots | <Item id="fabcore:file" /> |
| Wire | 1 rod | <Item id="fabcore:draw_plate" /> |

Every metal works, as long as the part exists for it: copper, tin, bronze and iron as well as steel, aluminium and
titanium. The machines give more parts for the same metal: the Hammer Mill and the Steam Hammer one plate per ingot, the
Extrusion Press two rods, the Rolling Mill two wires per rod.

The bench also makes two [components](../components.md) of stage 3: <Item id="fabcore:iron_bolts" /> (1 iron rod gives 4, with the File) and the <Item id="fabcore:spring" /> (2 iron wires, with the Draw Plate).

The bench keeps nothing: material and tool go back to you when you close it. It cannot be automated: hoppers, pipes and
AE2 cannot reach it, and an autocrafter cannot use its recipes.

## Tools

Each tool lasts 128 parts.

<RecipeFor id="fabcore:hammer" />

<RecipeFor id="fabcore:file" />

<RecipeFor id="fabcore:draw_plate" />

## Crafting

<RecipeFor id="fabcore:metalworking_bench" />
