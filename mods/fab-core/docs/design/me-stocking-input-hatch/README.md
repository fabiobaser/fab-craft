# ME Stocking Input Hatch: mockup

[index.html](index.html) is the mockup (open it in a browser; the states can be switched). Agreed with the user (2026-12-19) as proposed, including the answers in section 4. See "Hatch rework" in [DESIGN.md](../../DESIGN.md).

1. **The screen**: title, a row of 9 config slots (ghost slots: ingredient and amount to keep), below it a row with what the hatch holds now (red count when short), a status line and the player's inventory. No direction buttons and no IO tab.
2. **States**: Stocked, Network short (tooltip shows keeping / holds / network has), Offline (the machine uses up what the hatch holds), Not set.
3. **Setting a slot**: drag from EMI or click with a stack, bucket or tank; the amount starts at the stack's size (64 items, 1,000 mB); click with an empty hand opens the amount field, mouse wheel ±1 (Shift ±64 or ±1,000 mB); right-click clears, and what the hatch held for it goes back to the network.
4. **Machine screen**: the machine waits for its inputs as today; the Hatches tab shows *7 / 9 stocked*.
5. **Decided** (section 4 of the mockup): refill every tick (`me_stocking_interval`); at most 4,096 items or 64,000 mB per slot; offline keeps what it holds; a cleared slot returns its stock; breaking returns everything when online, else items drop and fluids are lost; chemicals only with Applied Mekanistics; only the network fills it; no ingredient in two slots.
