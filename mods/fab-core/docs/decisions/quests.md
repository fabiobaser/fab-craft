# Quest book and controller recipes

The FTB Quests files are in `modpack/overrides/config/ftbquests/quests`, the controller recipes in `data/fabcore/recipe/controller/`.

## Quest book

- One chapter per stage in the group "Tech Stages", linear progression. A chapter opens with the gate machine of the stage before; stages 5, 6 and 7 open with the Power Regulator, the Heat Regulator and the Process Computer out of the capsules of the [Orbital Anchor](orbital-anchor.md).
- Very detailed: one quest per multiblock (task: the controller), per intermediate product, and per building block and hatch. The technical components have no quests of their own; the guide book page Components covers them (their leftover quest texts were deleted at the user's word).
- Dependencies follow the recipes, transitively reduced. A dependency on another chapter goes through a quest link. Lines should not cross where the dependencies allow it.
- Rewards are helper items and some XP, never a controller.
- The rubber of stage 2 and the Mixing Mill and Vulcanizer of stage 4 are required.
- EMI's recipe keys work over task and reward buttons and the "Valid items" list, not over the quests of the chapter map.
- Quest IDs must fit a signed 64-bit number (first hex digit 0–7): FTB Quests replaces larger ones and drops the dependencies on them.
- **Open:** texts and rewards of stages 5–7 and the chip production; the reconstructed dependencies of stages 1–4; the remaining crossings (2 in stage 4, 1 in stage 7, one line past the Motor in stage 5), which the dependencies force.

## Controller recipes

- Only materials of the machine's stage or an earlier one, and only components that come before it in the quest order. Gate machines cost a bit more. Nothing before the Hammer Mill needs iron.
- Boiler and Blowing Engine take Raw Rubber as seals. Every electric controller takes two Insulated Copper Wire, except the Cable Coater, which makes it. The controllers of stages 4–6 take the components of their stage, with the Gearbox in stage 5.
- Nether quartz for the Redstone Control Module in stage 4 is accepted.
- **Open:** patterns and choice of parts of stages 4–6; stage 7 takes no components yet.
- **Open (for the modpack):** a plain furnace still smelts raw iron, and Create, Mekanism and FTB Materials have own ways to iron ingots, which skip the Bloomery chain.

## Power

- Power has three stages: electricity from steam (the Jumbo Dynamo, see [stages.md](stages.md#the-steam-stage-4)), then MDG as the big midgame from stage 5 to 7, then the Fusion Reactor of Mekanism Generators as a variation for the endgame. Quest book and guide cover it, with MDG's oil refinery line. Order and gating (KubeJS `power.js`: bigger machines need components of later stages) are Claude's proposal, accepted by the user.
- FTB Quests cannot check a structure, so formed machines have checkmark tasks.
- **Open (Claude's proposals, not answered yet):** Mekanism's Heat Generator moves behind stage 5; the Fission Reactor is needed only for the polonium of the Fusion Reactor; MDG's steam turbine gets parts of stage 7; Powah stays out.
- **Open:** the V12 differs from the Inline-6 only in the quest book (same blocks). MDG's further refinery units are not in the quest book. The quests of the gated machines do not depend on Turbine Blades or Lightweight Frames.
- Not yet seen in game: the chapter Power and the changed recipes.
