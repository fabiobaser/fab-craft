---
navigation:
  parent: machines.md
  title: Orbital Anchor
  icon: fabcore:orbital_anchor
  position: 9
item_ids:
  - fabcore:orbital_anchor
  - fabcore:power_regulator
  - fabcore:heat_regulator
  - fabcore:process_computer
  - fabcore:field_emitter
since: "0.30.0"
since_sections:
  "Phase 2: Anchor Field": "0.32.0"
  "Phase 3: Orbit Correction": "0.32.0"
  "Phase 4: Landing": "0.32.0"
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

The Anchor grows with you. It stands through all later stages, and each new phase adds to what is already there; nothing
is torn down. There are four phases: **Signal** after stage 4, **Anchor Field** after stage 5, **Orbit Correction** after
stage 6 and **Landing** after stage 7. Each takes blocks, parts and power. The first three end with a capsule that opens
the next stage, the last one with the ship herself.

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

Everything else on the plate may be anything, also air: put your chests and machines there. Only the places of the later
phases should stay free. The <ItemLink id="fabcore:machine_projector" /> lists the Anchor once for each phase and shows
them: click the standing controller with it.

Place the controller, <ItemLink id="fabcore:orbital_anchor" />, in the middle of the front bottom row of the core, one
block above the plate. It forms by itself. [Hatches](../mechanics/hatches.md) replace the casings of the core:
an <ItemLink id="fabcore:energy_input_hatch" /> is needed, an <ItemLink id="fabcore:item_input_hatch" /> helps.

The screen says how many blocks of a phase are missing and where the next one goes. Without them the Anchor waits, but it
still calls capsules.

Each phase lists its parts below. A modpack may ask for more: the screen shows all of them. Some the Anchor may only have to
see: they count, but stay in your inventory or in the hatch.

It does not work in a world with a ceiling, such as the Nether.

## Phase 1: Signal

1. **Deliver the parts.** An Item Input Hatch takes them in, or press *Deliver* on the screen to give them out of your
   inventory.
2. **Charge it.** The Anchor needs 50M FE, at no less than 1,024 FE/t. With less it waits and keeps what it has. One
   [Jumbo Dynamo](jumbo_dynamo.md) takes about 40 minutes, two take 20. The lamp blinks while it charges.
3. **Call the capsule.** Press *Call* on the screen. Nothing comes down before you do. The first capsule of a phase is free.
4. **Find it.** It comes down 150 to 300 blocks away. The Anchor knows the place to within about 50 blocks. Look
   for the column of smoke, it stands until somebody opens the capsule.

| Parts | Power | At least | Capsule |
|---|---|---|---|
| 32 <ItemLink id="fabcore:steel_beam" />, 16 <ItemLink id="fabcore:copper_coil" />, 8 <ItemLink id="fabcore:magnetic_steel_rod" />, 4 <ItemLink id="fabcore:redstone_control_module" /> | 50M FE | 1,024 FE/t | 1 <ItemLink id="fabcore:power_regulator" /> and supplies |

## Phase 2: Anchor Field

<GameScene zoom="0.4" interactive={true}>
  <ImportStructure src="scenes/orbital_anchor_phase_2.snbt" />
</GameScene>

After stage 5 the Anchor gets a field of its own, and for the first time it reaches up. It is still too weak for a ship,
but it can steer a capsule: from now on they come down close by, at the exact place the screen names.

| Blocks | Where |
|---|---|
| 96 blocks of copper, of any age and also waxed | eight coils, three blocks high |
| 120 <ItemLink id="fabcore:aluminium_casing" /> | the ring on the coils |

| Parts | Power | At least | Capsule |
|---|---|---|---|
| 64 <ItemLink id="fabcore:aluminium_profile" />, 8 <ItemLink id="fabcore:motor" />, 4 <ItemLink id="fabcore:pump" />, 8 <ItemLink id="fabcore:analog_circuit" /> | 1G FE | 8,192 FE/t | 1 <ItemLink id="fabcore:heat_regulator" /> and supplies, 30 to 60 blocks away |

The <ItemLink id="fabcore:heat_regulator" /> opens stage 6: the [Kroll Reactor](kroll_reactor.md) needs one, and the
[Arc Furnace](arc_furnace.md) another.

## Phase 3: Orbit Correction

<GameScene zoom="0.4" interactive={true}>
  <ImportStructure src="scenes/orbital_anchor_phase_3.snbt" />
</GameScene>

Four pylons grow out of the footings and lean in over the mast. With them the Anchor pulls the *Fabrica* into a lower
orbit, a little with every pass.

| Blocks | Where |
|---|---|
| 224 <ItemLink id="fabcore:titanium_casing" /> | the pylons |
| 112 <ItemLink id="create:metal_girder" /> or <ItemLink id="minecraft:iron_bars" /> | the pylons |
| 189 <ItemLink id="minecraft:gray_concrete" /> | the feet of the pylons and the landing pad |
| 4 <ItemLink id="minecraft:glowstone" /> | the corners of the landing pad |

The landing pad is 9 × 9 blocks, level with the plate and two blocks beside it: on your left when you stand in
front of the controller and look at it. The projector shows the place.

| Parts | Power | At least | Capsule |
|---|---|---|---|
| 16 <ItemLink id="fabcore:turbine_blade" />, 4 <ItemLink id="fabcore:large_motor" />, 8 <ItemLink id="fabcore:sensor" />, 8 <ItemLink id="fabcore:electronic_circuit" /> | 25G FE | 131,072 FE/t | 1 <ItemLink id="fabcore:process_computer" /> and supplies, on the landing pad |

An ordinary Energy Input Hatch is too small for this. Use an <ItemLink id="fabcore:high_current_energy_input_hatch" />.

The <ItemLink id="fabcore:process_computer" /> opens stage 7: the [Resin Reactor](resin_reactor.md) needs one, and the
[Lithography Stepper](lithography_stepper.md) another.

From now on every capsule comes down in the middle of the pad. Hoppers and pipes can empty it there, and the next capsule
takes the place of an empty one.

## Phase 4: Landing

<GameScene zoom="0.4" interactive={true}>
  <ImportStructure src="scenes/orbital_anchor_phase_4.snbt" />
</GameScene>

A crown closes the pylons. Its emitters bundle the field into a beam, and the beam holds a ship.

| Blocks | Where |
|---|---|
| 88 <ItemLink id="fabcore:titanium_casing" /> | the crown |
| 52 <ItemLink id="fabcore:field_emitter" /> | four groups on the crown |
| 16 <ItemLink id="create:metal_girder" /> or <ItemLink id="minecraft:iron_bars" /> | the spokes |

<RecipeFor id="field_emitter" />

| Parts | Power | At least |
|---|---|---|
| 4 <ItemLink id="fabcore:quantum_circuit" />, 16 <ItemLink id="fabcore:lightweight_frame" />, 10,000 <ItemLink id="minecraft:wheat" />, <ItemLink id="minecraft:carrot" />, <ItemLink id="minecraft:potato" /> or <ItemLink id="minecraft:beetroot" /> in any mix | 973.95G FE | 5,000,000 FE/t |

The harvest is one meal for each settler. With the phases before it, this makes 1T FE. At the minimum it takes 2.7 hours, and
one High-Current Energy Input Hatch is just enough. Two hatches take twice the power.

When the last charge is in, go outside and look up. She takes a minute.

## Supply capsules

Every capsule holds one part for the next stage and a few supplies from the holds. Sometimes the crew has put in something
of their own.

| Capsule | Part | Machines that need one | Another capsule |
|---|---|---|---|
| Signal | <ItemLink id="fabcore:power_regulator" /> | [Cable Coater](cable_coater.md), [Electrolytic Cell](electrolytic_cell.md) | 5M FE |
| Anchor Field | <ItemLink id="fabcore:heat_regulator" /> | [Kroll Reactor](kroll_reactor.md), [Arc Furnace](arc_furnace.md) | 100M FE |
| Orbit Correction | <ItemLink id="fabcore:process_computer" /> | [Resin Reactor](resin_reactor.md), [Lithography Stepper](lithography_stepper.md) | 2.5G FE |

No capsule comes down by itself: press *Call* on the Anchor's screen when you want it. The first one of each phase is free and
falls at once. Each further one costs energy alone, as often as you like. *Other* switches to the capsule
of an earlier phase. If you lose a part, call for a new one.

No explosion harms a capsule, and it does not vanish. The Anchor's screen lists the capsules that nobody has opened.
Where no dry ground is found, the capsule comes down beside the Anchor.

If you break the controller, its item keeps the delivered parts and the charge.

Before: [Bessemer Converter](bessemer_converter.md), [Jumbo Dynamo](jumbo_dynamo.md). Next:
[Cable Coater](cable_coater.md), later [Kroll Reactor](kroll_reactor.md) and [Resin Reactor](resin_reactor.md)
