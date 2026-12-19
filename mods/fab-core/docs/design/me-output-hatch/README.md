# ME Output Hatch: mockup

[index.html](index.html) is the mockup (open it in a browser; the states can be switched). Agreed with the user (2026-12-19): one cell slot (not variant B), everything the network takes moves every tick, the cell drops with its contents when the hatch is broken. See "Hatch rework" in [DESIGN.md](../../DESIGN.md).

1. **The screen**: title, one slot for an AE2 storage cell with its fill (bytes and types, as AE2 shows them), a read-only grid of what is in the cell, a status line and the player's inventory. No direction buttons and no IO tab.
2. **States**: Online (the hatch moves the cell's contents into the network), Offline (no network or no channel: the cell buffers), Cell full (the machine waits), No cell (the machine waits).
3. **Variant B**: two cell slots, one for items and one for fluids (or chemicals with Applied Mekanistics).
4. **Machine screen**: a machine whose products do not fit shows *Waiting: ME Output Hatch full*.
5. **Decided**: one cell slot; the hatch moves everything every tick (settings in `hatches.json`); partitioned cells are honoured; the cell drops when the hatch is broken. The mockup's table still shows the proposals of before the decision (20 ticks).
