# Technical components

Parts for the controller recipes of the later stages, inspired by GregTech and FTB Skies 2: Aero. Items and recipes: the guide page `components.md`, `data/fabcore/recipe/component/`, the guide pages of the Assembler and the chip machines. Generators: `components.py`, `chip_machines.py`.

## Decided

- Every component belongs to one of the seven stages.
- Stages 3 and 4 make their parts by hand (Metalworking Bench, crafting table). From stage 5 on every component has an expensive hand recipe, and the **Assembler** makes it at twice the yield, except the circuits, the UV Emitter, the Pump and the Conveyor Module, which it makes at the hand yield. The chips and the digital and quantum circuits come only from machines.
- The modpack is meant to eat material. The circuits cost as much copper per stack as their counterparts in GregTech: New Horizons made with machines: Analog like the Electronic Circuit (LV; also by hand), Electronic like the Good Electronic Circuit, Digital like the Processor Assembly, Advanced Digital like the Workstation, Quantum like the Mainframe. Costs are always compared per stack of 64. From the Electronic Circuit on, each circuit holds the one before it. Pump, Conveyor Module and Robot Arm are near their LV counterparts; the Motor already was and stays.
- The ingredients and hand yields of the other components are agreed as built.
- Mekanism's Control Circuits each hold one of our circuits: Basic a Vacuum Tube, Advanced an Analog, Elite an Electronic, Ultimate a Digital Circuit (`modpack/overrides/kubejs/server_scripts/mekanism.js`). So that nothing locks itself, the Thermal Evaporation Plant (brine for the first aluminium) takes Basic instead of Advanced Control Circuits, and the Chemical Dissolution Chamber (hydrofluoric acid for the first chips) Elite instead of Ultimate.
- Boards: **Phenolic Board** (not "Analog Circuit Board") → Analog Circuit; **Ceramic Board** (from Alumina; no fibreglass, since epoxy comes in stage 7) → Electronic Circuit. Two Digital Circuits: Digital and Advanced Digital.
- Silicon starts in stage 6 (Arc Furnace, doped plates, Transistor, Electronic Circuit), so that stage 7 is not overfull. Siemens Reactor and Crystal Puller stay in stage 7.
- The Quantum Circuit is the last goal of stage 7. The UV Emitter is the light source of the Lithography Stepper.

## Chip production

- A long chain in nine steps, each with its own machine; the Wafer Saw does slicing and dicing. They may be large, like the real ones. A chip machine may take recipes of other chains where that makes sense. No Cleanroom: the chain is long enough.
- Wafers are one item per step. From the Lithography Stepper on, the type (Logic, Memory, Processor, Quantum) is a data component, shown in the tooltip with the step ("Logic · Step 6 of 9"). The photomask decides the type and is not used up.
- The Quantum Wafer needs platinum when doped: 2 nuggets per 4 wafers.
- Dopants come from existing machines: Phosphorus from bone meal, quartz and coke (Arc Furnace); Boron from brine and hydrogen chloride (Leaching Plant) through Boric Acid (Arc Furnace).

## Open

- Sizes, durations, power and controller recipes of the Assembler and the nine chip machines.
- The recipes and amounts of what feeds the chain (dopants, Photoresist, Epoxy Board, Lead Frame, photomasks). The amounts of the nine steps themselves are agreed as built.
- Whether there is more than one Robot Arm.
- Whether the AE2 processors need the components.
- Not yet formed in game: the ten machines.
