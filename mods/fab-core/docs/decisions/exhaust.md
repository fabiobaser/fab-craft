# Exhaust

Settings per machine: `data/fabcore/exhaust/<machine>.json`. Behaviour: Javadoc of `multiblock/Exhaust` and `compat/mdg/MdgExhaust`.

- Burning multiblocks from stage 4 on use MDG's exhaust pipes, silencers and stacks. Each has an **Exhaust Port** in its top layer (not called bulkhead, to tell it from MDG's Exhaust Wall Bulkhead). Without a stack in the open the fumes collect around the machine and give status effects.
- Smoke only while the machine really works; where fumes escape, a steady thick column.
- The burning machines of stages 1–3 get no port: they come before steel, so MDG's pipes cannot be made for them.
- MDG's `ExhaustNetwork` is not part of its API and may change with updates.
- Not yet seen in game.

**Open:**

- MDG's pipes need steel, which comes only after the Boiler, so its first fumes always escape. Is that wanted, or does Fab Core offer an early chimney?
- MDG stays optional (Claude's choice); without it the fumes do nothing.
- Whether Slag Furnace, Calciner and Electrolytic Cell get a port, and whether later machines get one of their own casing.
- Whether a missing stack also lowers the machine's speed, as with MDG's gensets.
- Radius, effects and smoke of each machine.
