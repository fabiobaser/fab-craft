# Exhaust

Settings per machine: `data/fabcore/exhaust/<machine>.json`. Behaviour: Javadoc of `multiblock/Exhaust` and `compat/mdg/MdgExhaust`.

- Burning multiblocks from stage 4 on use MDG's exhaust pipes, silencers and stacks. Each has an **Exhaust Port** in its top layer (not called bulkhead, to tell it from MDG's Exhaust Wall Bulkhead). Without a stack in the open the fumes collect around the machine and give status effects.
- Smoke only while the machine really works; where fumes escape, a steady thick column.
- In the modpack MDG's exhaust blocks are made of iron, not steel (`modpack/overrides/kubejs/server_scripts/power.js`), so the Boiler can have a stack from the start. Without the modpack they need steel.
- The burning machines of stages 1–3 get no port.
- MDG's `ExhaustNetwork` is not part of its API and may change with updates.
- Not yet seen in game.

**Open:**

- MDG stays optional (Claude's choice); without it the fumes do nothing.
- Whether Slag Furnace, Calciner and Electrolytic Cell get a port, and whether later machines get one of their own casing.
- Whether a missing stack also lowers the machine's speed, as with MDG's gensets.
- Radius, effects and smoke of each machine.
