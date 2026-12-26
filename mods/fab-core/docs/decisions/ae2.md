# Applied Energistics 2

The hatches for AE2 are in [hatches.md](hatches.md). What is disabled and how: `modpack/README.md`, "Disabled items".

## Decided

- The addons ExtendedAE, Advanced AE and AE2 Lightning Tech stay in the pack. Disabled as too strong: Quantum Armor with its cards, Celestweave armor with its modules, the Electromagnetic Railgun, the Infinite Storage Cell and the Mysterious Cells, the Overloaded Controllers, and the Infinity Cells of ExtendedAE.
- Parts that serve only those items are disabled with them (Claude's choice): Overload Module Base, Overload Device Workbench, the Firmament Spirit Cores, Overloaded Frequency Card, Wireless Receiver.
- The guide book has a page that lists every item disabled in the pack.
- Powah stays in the pack, but all its generators and energy storage are disabled the same way.
- Overload TNT stays: recipes may need it later. Only its easter egg, which made Mysterious Cells, is off.
- AE2 comes early: storage and simple automation, with small autocrafting and the ME Controller, from the electricity of stage 5 on; bigger cells and crafting CPUs in stage 6; 256k, the quantum bridge and the machines of the addons in stage 7. The recipes are in `modpack/overrides/kubejs/server_scripts/ae2.js`, agreed as built.
- Only key devices take components of Fab Core; processors, cables, buses and small cells do not, since that would be tedious.
- AE2 keeps its own silicon from Certus Quartz Dust in the furnace, so that processors work in stage 5. This is an exception to "Silicon starts in stage 6" in [components.md](components.md).
- The Reaction Chamber of Advanced AE takes a Digital Circuit (Claude's choice): without it, it could be built in stage 5.

- The quest book has a chapter Applied Energistics 2 from stage 5 to 7, in the tech group like Power. No stage depends on it (Claude's choice).
- Ars Énergistique (added by the user, 2026-12-26) belongs to the AE2 quests (the user). Its five quests are optional, because Ars Nouveau is; they start after the ME Drive and the Essences of Ars Nouveau. It keeps its own recipes: the bigger cells are gated by the components of AE2 (Claude's choice).
- Its ME Source Jar is not found by the Sourcelinks and devices of Ars Nouveau, which look only for normal jars (read in the jars of 2.1.1-beta and Ars Nouveau 5.14.0). A Source Relay connects it, so quest and guide page say so.

## Open

- ExtendedAE, Advanced AE and AE2 Lightning Tech have no quests yet.
- Not yet seen in game: the chapter, the changed recipes and the disabled items.
