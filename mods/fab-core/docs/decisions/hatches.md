# Hatches

List, capacities and intervals: `data/fabcore/hatches/hatches.json` and the hatch script `hatches.py` of the skill `new-multiblock`. Recipes: `data/fabcore/recipe/*_hatch.json`. Behaviour: Javadoc of `multiblock/Hatches`, `multiblock/HatchAutoIO` and the classes in `ae2`.

## Decided

- From stage 4 on, every casing block that occurs more than once in a pattern may be a hatch; no rule says which layer takes inputs or outputs. In machines with Refractory Bricks only the casing takes hatches; the exceptions are the Coking Oven, which is built of bricks alone, and the Matte Smelter.
- One hatch per type, crafted as such; no type buttons, no variant per stage, with the two exceptions below. The material shows how advanced it is and is the one its recipe needs; every hatch fits every machine of stages 4–7. The old per-stage hatches were removed without a migration.
- The plain hatches are steel: their recipe part is Mekanism's basic transport block, which needs steel. They have no recipe without Mekanism.
- **Two bigger hatches** are deliberate exceptions, because the later machines need them: the **Advanced Item Hatch** (`advanced_item`, aluminium, stage 5) for recipes with many ingredients, and the **High-Current Energy Hatch** (`high_current_energy`, titanium, stage 6) for the power of stage 7 and the later phases of the [Orbital Anchor](orbital-anchor.md). It must not need anything from behind the Anchor's gate at the end of stage 6. There are no bigger fluid, chemical or heat hatches.
- **Crude Fluid** and **Crude Chemical Hatch** of riveted iron, for stage 4 before steel, since water, steam and air cannot be moved by hand. Items are moved by hand until then. Steam stays a Mekanism chemical. Fab Core makes no steam pipe: before steel, steam moves only between touching hatches through auto IO.
- A hatch is an input by default; the player switches it with a button or any wrench (`c:tools/wrench`), contents stay. Fab Core makes no wrench. The texture shows type (ring colour) and direction (arrows); mockup: [design/hatches](../design/hatches/README.md).
- Hatches may be shared by machines, with the same direction for all. A chain (output of A is input of B) is not built by sharing: A and B stand apart, connected by a pipe.
- AE2 hatches have no direction. Their textures refer to AE2's own; Fab Core holds no copy. A machine takes any number of them, of every type.
- Outputs go to AE2 hatches first, then to output hatches, then to the controller.
- **Auto IO** ([mockup](../design/auto-io/README.md)): each side is only on or off, what it does follows the direction; all on by default; sides facing the same machine are locked. AE2 and Debug hatches have none.
- **ME Output Hatch** ([mockup](../design/me-output-hatch/README.md)): one storage cell slot; a recipe starts only if its outputs fit; everything the network takes moves every tick; the cell drops with its contents, also in creative mode. A machine with item and fluid products takes two.
- **ME Stocking Input Hatch** ([mockup](../design/me-stocking-input-hatch/README.md)): 9 slots kept in stock from the network, input only, no ingredient in two slots, only the network fills it. Broken online everything returns; offline items drop and fluids are lost.
- The ME Interface Hatch stays next to them.
- **Overclocking Hatch** (Fabio's idea, numbers approved by Fabio on 2026-12-28): one slot for up to 64 circuits of one kind, which are not used up, each giving less than the one before. There is no hatch for parallel recipes: the machines run several at once by themselves ([stages](stages.md#all-stages)). Only for machines that run on FE. Analog, Electronic, Digital and Quantum Circuit; full of them, a machine runs 2, 4, 8 and 16 times as fast. The power per tick triples with each doubling of the speed; ingredients and yield stay. One hatch per machine, not shared. All values are data (`overclocking/settings.json`).

## Planned

- The hatch screens get the look planned for the [machine screens](multiblocks.md#machine-screen) ([mockup](../design/machine-ui/mockup_hatch_screens.png)). **Open (Claude's choices in the mockup):** the light strips have the colour of the hatch's kind; Auto IO is a tab with a view of its own; the AE2 hatches are not drawn yet.
- **Debug Hatch** (`fabcore:debug_hatch`): creative tab only, no recipe, own creative look, unlimited. **Open (Claude's proposal):** allowed at every hatch position; slots filled from EMI or by clicking, each supplied without limit; switches for unlimited FE and heat, and one that destroys every output, so a machine can be tested without output hatches.

## Open

- **Overclocking (Claude's choices, not yet played):** the recipe of the hatch; a second hatch in a machine does not stop it from forming, only the faster one counts; with too little power an overclocked machine may be slower than a plain one. Its texture and texts are not yet seen in game.
- The recipe parts and capacities of the two bigger hatches are Claude's choice; their textures and screens are not yet seen in game.
- Ring colours: item purple, fluid cyan, chemical yellow, energy green, heat orange.
- A limit for the amount per auto IO move.
- A hatch of another material than the casing around it does not join its connected texture.
- Not tried: auto IO of heat; dragging a fluid or chemical itself (not a bucket) from EMI into a stocking slot; mouse wheel and amount field there.
- Not reported to MBD2: its auto IO panel offers IN, OUT and BOTH whatever the hatch's direction.
