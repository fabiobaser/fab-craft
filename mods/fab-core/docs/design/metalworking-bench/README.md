# Metalworking Bench: mockup

Block on which the player makes metal parts (plate, rod, gear, blade, wire) from ingots by hand, with a tool that wears
out. A screen like the vanilla Stonecutter. Open [index.html](index.html) in a browser (interactive: choose material and
tool, click a form, click the result to make a part).

Agreed by the user on 2026-12-20 and **Built** (0.21.0) as proposed; the inventory has no label, the info line takes its place. Since 0.48.0 it has the look of the [machine screens](../machine-ui/README.md) ([mockup](mockup_dark_frame.png), next to the Deep Scanner); index.html shows the old one. In game: [ingame.png](ingame.png) (a form that can be made, and one that needs the File) and [ingame_block.png](ingame_block.png). See [tools.md](../../decisions/tools.md#metalworking-bench) for the decisions.

## Screen

1. **Material slot**: ingots, or rods for wire.
2. **Tool slot**: Hammer, File or Draw Plate, with its durability bar.
3. **Form list**: only the forms the material can become; a form whose tool is missing or whose material is short is greyed out.
4. **Info line**: the cost of the chosen form and the tool it needs.
5. **Result slot**: one part per click; it takes the material and wears the tool by one.
6. Player inventory.

The block has no item capability, so hoppers, pipes and AE2 cannot reach the slots.

Shift-click on the result makes as many parts as material, tool and inventory allow (decided). Material and tool go back
to the player when the screen closes, like the Stonecutter, so the bench stores nothing.
