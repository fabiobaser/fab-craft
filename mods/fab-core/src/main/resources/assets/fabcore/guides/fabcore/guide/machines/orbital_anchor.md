---
navigation:
  parent: machines.md
  title: Orbital Anchor
  icon: fabcore:orbital_anchor
  position: 9
item_ids:
  - fabcore:orbital_anchor
  - fabcore:power_regulator
since: "0.30.0"
---

# Orbital Anchor

The Orbital Anchor calls the *Fabrica*. She answers with supply capsules, and the first of them carries what the ground
cannot make yet: the <ItemLink id="fabcore:power_regulator" />, which opens stage 5.
She has been waiting for a call since before you could hold a hammer.

## How it works

A ship in orbit passes overhead and is gone again. To drop something at the right place she has to know where that place
is, to within a few hundred metres. The Anchor gives her a fixed point: a tall mast sends one strong, steady signal, and
the ship measures how its pitch falls while she flies over. From that she works out where the sender stands. The first
navigation satellites found ships at sea in the same way, only the other way round.

The Anchor grows with you. It stands through all later stages, and each new phase adds to what is already there. So far
the archive has released the plans of the first phase, **Signal**.

## Crafting

<RecipeFor id="orbital_anchor" />

## Building it

<GameScene zoom="0.5" interactive={true}>
  <ImportStructure src="scenes/orbital_anchor_structure.snbt" />
</GameScene>

The Orbital Anchor is 21 × 19 × 21 blocks (width × height × depth). Most of it is plain building material:

| Blocks | Where |
|---|---|
| 297 <ItemLink id="minecraft:stone_bricks" /> | the frame and the cross of the plate, the footings |
| 164 <ItemLink id="minecraft:light_gray_concrete" /> | the fields of the plate |
| 44 <ItemLink id="fabcore:steel_casing" /> | the core and the tops of the footings |
| 48 <ItemLink id="create:metal_girder" /> or <ItemLink id="minecraft:iron_bars" /> | the mast |
| 1 <ItemLink id="minecraft:redstone_lamp" /> | the tip of the mast |

Everything else on the plate may be anything, also air: put your chests and machines there.

Place the controller, <ItemLink id="fabcore:orbital_anchor" />, in the middle of the front bottom row of the core, one
block above the plate. It forms by itself. [Hatches](../mechanics/hatches.md) replace the casings of the core:
an <ItemLink id="fabcore:energy_input_hatch" /> is needed, an <ItemLink id="fabcore:item_input_hatch" /> helps.

It does not work in a world with a ceiling, such as the Nether.

## Phase 1: Signal

1. **Deliver the parts.** An Item Input Hatch takes them in, or press *Deliver* on the screen to give them out of your
   inventory.
2. **Charge it.** The Anchor needs 50M FE, at no less than 1,024 FE/t. With less it waits and keeps what it has. One
   [Jumbo Dynamo](jumbo_dynamo.md) takes about 40 minutes, two take 20. The lamp blinks while it charges.
3. **Find the capsule.** It comes down 150 to 300 blocks away. The Anchor knows the place to within about 50 blocks. Look
   for the column of smoke, it stands until somebody opens the capsule.

| Parts | Power | At least | Capsule |
|---|---|---|---|
| 32 <ItemLink id="fabcore:steel_beam" />, 16 <ItemLink id="fabcore:copper_coil" />, 8 <ItemLink id="fabcore:magnetic_steel_rod" />, 4 <ItemLink id="fabcore:redstone_control_module" /> | 50M FE | 1,024 FE/t | 1 <ItemLink id="fabcore:power_regulator" /> and supplies |

## Supply capsules

Every capsule holds one Power Regulator and a few supplies from the holds. Sometimes the crew has put in something of
their own.

You need one Power Regulator for the [Cable Coater](cable_coater.md) and one for the
[Electrolytic Cell](electrolytic_cell.md). *Call* on the Anchor's screen brings another capsule for 5M FE and no parts, as
often as you like. If you lose a Power Regulator, call for a new one.

No explosion harms a capsule, and it does not vanish. The Anchor's screen lists the capsules that nobody has opened.
Where no dry ground is found, the capsule comes down beside the Anchor.

If you break the controller, its item keeps the delivered parts and the charge.

Before: [Bessemer Converter](bessemer_converter.md), [Jumbo Dynamo](jumbo_dynamo.md). Next:
[Cable Coater](cable_coater.md)
