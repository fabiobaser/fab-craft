# Fab Core: questions for later

Questions the user has set aside on purpose. They are not forgotten [**Open**](DESIGN.md) points: bring one up only when the work touches it or the user asks. When one is decided, move the decision into [DESIGN.md](DESIGN.md) and remove it here.

| Question | Context |
|---|---|
| How are the Stamp Mill's controller and its Create input (`fabcore:stamp_mill_input`) crafted? | The player places a Create shaft at `K`, which Fab Core swaps for the input block; see "Stamp Mill" in DESIGN.md |
| What does the vending machine do, and which block of it is the controller? | Only its model is built |
| The guide pages list the default recipes as text, so a modpack that changes recipes has to change the pages too. | GuideME cannot show MBD2 recipes itself |
| MBD2 machine sounds are silent in game: MBD2 21.1.1.a with LDLib2 2.2.51 starts on the client the sound of the state the machine has just left, which stops at once. | To be fixed later; details in the skill `new-multiblock`. Check newer MBD2 versions first |
| Are there bigger hatches of a later material (more slots, tank size, throughput)? | Decided for now: no. Since the hatch rework each hatch exists in one material only (see "Hatch rework" in DESIGN.md) |
