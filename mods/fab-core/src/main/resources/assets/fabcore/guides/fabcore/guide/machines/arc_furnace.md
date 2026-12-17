---
navigation:
  parent: stage-7.md
  title: Arc Furnace
  icon: fabcore:arc_furnace
  position: 1
item_ids:
  - fabcore:arc_furnace
---

# Arc Furnace

The Arc Furnace reduces quartz with coke to metallurgical silicon. It is the first machine of the silicon chain.

## How it works

Quartz is silicon dioxide, and silicon holds its oxygen very tightly. Carbon can only take it at about 2000 °C, and
that heat is reached with electric arcs. In a submerged arc furnace, three huge graphite electrodes, each as thick as a
tree trunk, reach down into a charge of quartz and coke. The current flows through the charge and through arcs at the
electrode tips, deep inside it. The carbon takes the oxygen from the quartz and leaves as carbon monoxide, which burns
at the top under the fume hood:

SiO2 + 2 C → Si + 2 CO

Liquid silicon collects at the bottom and is tapped. It is about 98 % pure: good enough for alloys and chemistry, but
far too impure for chips. The [Siemens Reactor](siemens_reactor.md) purifies it.

In the game, the Arc Furnace needs more power than any other machine. While it works, the arcs flicker, the electrodes
twitch, the tap glows and the status light pulses.

## Building it

<GameScene zoom="2.2" interactive={true}>
  <ImportStructure src="scenes/arc_furnace_structure.snbt" />
</GameScene>

The Arc Furnace is 3 × 4 × 3 blocks (width × height × depth):

- The bottom two layers are <ItemLink id="fabcore:refractory_bricks" />.
- The top two layers are <ItemLink id="fabcore:titanium_casing" />.
- The centre blocks of the second and third layer may be anything, also air.

Place the controller, <ItemLink id="fabcore:arc_furnace" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="2.2" interactive={true}>
  <ImportStructure src="scenes/arc_furnace_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="3" y="4" z="3" />
</GameScene>

A refractory shell with a roof through which three big graphite electrodes reach, held in copper contact shoes, a fume
hood on four posts above it and the transformer at the back. While working, the arcs flicker and the tap glows.

## Inputs and outputs

- 2 input slots
- 1 output slot
- FE storage of 204 800 FE, filled with up to 20 480 FE per tick

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| 2 <ItemLink id="minecraft:quartz" /> + <ItemLink id="ftbmaterials:coal_coke_gem" /> | <ItemLink id="fabcore:metallurgical_silicon" /> | 10 s | 1024 FE/t |

Before: [Vacuum Remelter](vacuum_remelter.md). Next: [Siemens Reactor](siemens_reactor.md)
