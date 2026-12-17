---
navigation:
  parent: stage-7.md
  title: Siemens Reactor
  icon: fabcore:siemens_reactor
  position: 2
item_ids:
  - fabcore:siemens_reactor
---

# Siemens Reactor

The Siemens Reactor purifies metallurgical silicon into polysilicon, pure enough for chips.

## How it works

A chip needs silicon with less than one foreign atom in a billion. No smelting can reach that, so the silicon is turned
into a liquid that can be distilled, and then turned back into silicon.

First, metallurgical silicon powder reacts with hydrogen chloride to trichlorosilane (SiHCl3), a liquid that boils at
32 °C. It is distilled again and again until it is extremely pure. Then it goes into the Siemens reactor: a steel bell
over a base plate, with thin rods of pure silicon standing inside it in pairs. An electric current heats the rods to
about 1100 °C. Trichlorosilane and hydrogen flow into the bell, and on the hot rods the silicon comes out of the gas
and grows on them, layer by layer, while hydrogen chloride leaves with the offgas. After several days the rods have
grown as thick as an arm. They are broken into chunks of polysilicon.

In the game, both steps happen in one machine, with hydrogen chloride and hydrogen as Mekanism gases. While it works,
the silicon rods glow and pulse behind the viewing port.

## Building it

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/siemens_reactor_structure.snbt" />
</GameScene>

The Siemens Reactor is 3 × 5 × 3 blocks (width × height × depth) of <ItemLink id="fabcore:titanium_casing" />. The centre
blocks of the second, third and fourth layer may be anything, also air.

Place the controller, <ItemLink id="fabcore:siemens_reactor" />, in the middle of the front bottom row. It forms by
itself.

## Formed

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/siemens_reactor_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="3" y="5" z="3" />
</GameScene>

A tall domed steel bell on a base plate, the gas inlet on the west and the offgas outlet on the east, a viewing port
onto the glowing silicon rods, and cooling water and the power cabinet at the back. While working, the rods glow.

## Inputs and outputs

- 1 input slot
- 2 gas tanks of 16 000 mB each
- 1 output slot
- FE storage of 102 400 FE

Hydrogen comes from a Mekanism Electrolytic Separator, hydrogen chloride from a Mekanism Chemical Infuser.

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| <ItemLink id="fabcore:metallurgical_silicon" /> + 300 mB Hydrogen Chloride + 200 mB Hydrogen | <ItemLink id="fabcore:polysilicon" /> | 15 s | 512 FE/t |

Before: [Arc Furnace](arc_furnace.md). Next: [Crystal Puller](crystal_puller.md)
