---
navigation:
  title: Managed Greenhouse
  parent: index.md
  icon: managed_greenhouse
  position: 52
item_ids:
  - managed_greenhouse
since: "0.30.0"
---

# Managed Greenhouse

The Managed Greenhouse keeps the crop sticks inside it supplied. At every growth tick it fills their Moisture and
Nutrients from the water and fertilizer that pipes bring into its hatches, and it removes weeds. It needs FE.
It does the work of a gardener and never asks for a day off.

## Building It

The planted floor is 7 crop sticks wide and 3 to 10 rows long. Around it stands a frame, 9 blocks wide outside; the
room is 3 blocks high inside, from the crop sticks up to the glass roof. Seen from the front, with the controller at the
bottom middle of the front wall:

```
        front wall    each row (3 to 10)   back wall
roof    SSSSSSSSS     SLLLLLLLS            SSSSSSSSS
        G.......G     .........            G.......G
        G.......G     .........            G.......G
        G.......G     .........            G.......G
base    CCCCKCCCC     S.......S            CCCCCCCCC
```

- **C** Aluminium Casing, **K** the controller, **S** Stone Bricks, **G** Create Metal Girder, **L** Glass
- **.** any block: the soil, the crop sticks and the open sides between the girders

The soil under the crop sticks is not part of the structure: any soil the crop sticks stand on works. Besides crop
sticks, the floor may hold any block, such as water, lamps or paths.

## Hatches

Every Aluminium Casing of the front and back wall can be replaced by a hatch of Fab Core:

- **Energy:** 20 FE/t, plus 2 FE/t for each crop sticks it serves (a full greenhouse with 70 sticks: 160 FE/t).
  Without enough energy it does nothing.
- **Water:** 10 mB for each point of Moisture.
- **Fertilizer:** every item that gives Nutrients on crop sticks, such as Bone Meal (25), Plant Fiber (5) and the
  fertilizers of Fab Core (50 and 100). An item is used only when its whole value fits into the sticks.
- **Output:** the Plant Fiber of removed weeds, and the harvest if it is switched on. If there is no room, the weeds
  stay and nothing more is harvested.

## What It Does

At every growth tick, crop sticks whose Moisture or Nutrients are below 50 are filled up to 100. Weeds are removed as
soon as they appear, and infested plants are cleaned. Jade shows "Managed by Greenhouse" on the crop sticks it serves.

The middle of its screen shows how many crop sticks it serves and the energy it uses, and two switches:

- **Weeds: removed** (the default): it removes weeds and cleans infested plants.
- **Weeds: allowed:** it leaves both alone. Infested parents raise the mutation chances, so you can let it happen on
  purpose.
- **Harvest: on** (the default): it harvests ripe plants into the output hatches, as long as they have room. The plants
  stay and grow again. Switch it off while ripe plants next to crossed sticks are meant to be the parents of
  crossbreeding.

The power switch and the Redstone tab of the screen stop it like any other machine.
