---
navigation:
  parent: mechanics.md
  title: World Info Overlay
  icon: minecraft:compass
  position: 11
since: "0.56.0"
---

# World Info Overlay

A few lines in the bottom right corner of the screen say where you are and what the place is like. The instruments of the
*Fabrica* showed four hundred values. These are the ones somebody looked at.

## What it shows

| Row | Shown from the start | Says |
|---|---|---|
| XYZ | yes | your position and the direction you look in |
| Chunk | yes | the chunk you are in, and in brackets where you stand in it, from 0 to 15 |
| Biome, Dimension | yes | their names |
| Light | yes | the light of blocks at your feet, and the light of the sky |
| Time | yes | the day, and the time on a clock with 24 hours |
| Claim | no | whose chunk this is, and whether it is force loaded (with FTB Chunks); it then runs without a player near it, and the settings of FTB Chunks say whether also while the whole team is offline |
| Stage | no | the stage of the quest book that your party is in |
| FPS, TPS, Ping | no | how well your computer, the server and the connection keep up; 20 TPS is full speed |
| Weather, Moon | no | the weather and the phase of the moon |
| Slime Chunk | no | whether slimes spawn deep below this chunk |
| Played | no | how long you have played in this world |

A row that has nothing to say where you are is left out, such as the time in the Nether.

## The colour of the light

| Colour | Monsters |
|---|---|
| Green | it is too bright for them |
| Yellow | they can come at night |
| Red | it is dark enough for them now |

## Changing it

In the main menu or the pause menu, open Mods, choose Fab Core and then Config. There you turn rows on and off, change
their order, and choose the corner, the size and the background. A key that shows and hides the overlay can be set in the
controls, under Fab Core. It has none from the start.
