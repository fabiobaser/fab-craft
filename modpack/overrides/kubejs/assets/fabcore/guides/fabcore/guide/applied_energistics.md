---
navigation:
  title: Applied Energistics 2
  icon: ae2:controller
  position: 12
---

# Applied Energistics 2

Applied Energistics 2 (AE2) stores everything in one network and crafts from it. In this pack its key devices take the
components of Fab Core; everything else keeps the recipes of AE2. The guide book of AE2 explains how its networks work.
To the archive, it is the
next best thing to an archive: one that also carries boxes.

## Storage

- **Processors.** The <ItemLink id="ae2:inscriber" /> presses all processors, for terminals, drives, cells and buses. The presses lie in
  meteorites.
- **Silicon.** AE2 smelts its silicon from <ItemLink id="ae2:certus_quartz_dust" /> in a furnace. It is good for the processors of AE2; the chips of
  Fab Core need the silicon of the Arc Furnace.
- **Power.** An <ItemLink id="ae2:energy_acceptor" /> feeds the network with power.
- **Channels.** Without an <ItemLink id="ae2:controller" /> a network has 8 channels, enough for a drive, a terminal and a few buses.

| Block or item | Takes in this pack |
|---|---|
| <ItemLink id="ae2:inscriber" /> | <ItemLink id="fabcore:insulated_copper_wire" /> |
| <ItemLink id="ae2:controller" /> | 2 <ItemLink id="fabcore:vacuum_tube" />s |
| <ItemLink id="ae2:cell_component_16k" />, and with it 64k | <ItemLink id="fabcore:electronic_circuit" /> |
| <ItemLink id="ae2:cell_component_256k" /> | <ItemLink id="fabcore:digital_circuit" /> |
| <ItemLink id="appmek:chemical_cell_housing" />, for all chemical cells | <ItemLink id="fabcore:electronic_circuit" /> |
| <ItemLink id="ae2:quantum_ring" /> | <ItemLink id="fabcore:advanced_digital_circuit" /> |

## Autocrafting

A <ItemLink id="ae2:pattern_provider" /> hands the ingredients of a pattern to a <ItemLink id="ae2:molecular_assembler" /> or a machine. A crafting CPU of <ItemLink id="ae2:crafting_unit" />s plans the jobs.

| Block | Takes in this pack |
|---|---|
| <ItemLink id="ae2:pattern_provider" /> | 2 <ItemLink id="fabcore:vacuum_tube" />s |
| <ItemLink id="ae2:molecular_assembler" /> | <ItemLink id="fabcore:vacuum_tube" /> |
| <ItemLink id="ae2:crafting_unit" /> | 2 <ItemLink id="fabcore:vacuum_tube" />s |
| <ItemLink id="ae2:4k_crafting_storage" /> | <ItemLink id="fabcore:electronic_circuit" /> |
| <ItemLink id="ae2:crafting_accelerator" /> | <ItemLink id="fabcore:electronic_circuit" /> |

## Addons

| Addon | Block | Takes in this pack |
|---|---|---|
| ExtendedAE | <ItemLink id="extendedae:machine_frame" />, for its Crystal Assembler and with it the extended devices | <ItemLink id="fabcore:digital_circuit" /> |
| Advanced AE | <ItemLink id="advanced_ae:reaction_chamber" /> | <ItemLink id="fabcore:digital_circuit" /> |
| Advanced AE | <ItemLink id="advanced_ae:quantum_unit" />, for the Quantum Computer and the Quantum Crafter | <ItemLink id="fabcore:quantum_circuit" /> |
| AE2 Lightning Tech | <ItemLink id="ae2lt:overload_machine_frame" />, for most of its machines | <ItemLink id="fabcore:advanced_digital_circuit" /> |
| AE2 Lightning Tech | <ItemLink id="ae2lt:tianshu_supercomputer_controller" /> and <ItemLink id="ae2lt:matter_warping_matrix_controller" /> | <ItemLink id="fabcore:quantum_circuit" /> |

The <ItemLink id="ae2lt:lightning_collector" /> and the <ItemLink id="ae2lt:lightning_simulation_room" /> of AE2 Lightning Tech need no component of Fab Core.

## Ars Énergistique

Ars Énergistique stores the Source of Ars Nouveau in the network. It keeps its own recipes, most of them on the
<ItemLink id="ars_nouveau:enchanting_apparatus" />. The archive has no entry on Source; what stands here comes from sensor scans.

- **Storage.** A <ItemLink id="arseng:source_storage_cell_1k" /> holds about 1,000,000 Source, a <ItemLink id="ars_nouveau:source_jar" /> 10,000. The
  bigger cells take the components of the table above.
- **In and out.** The <ItemLink id="arseng:me_source_jar" /> gives access to the Source of the whole network. Sourcelinks and devices look only
  for normal jars nearby, so connect it to one with a <ItemLink id="ars_nouveau:relay" /> and the <ItemLink id="ars_nouveau:dominion_wand" />.
- **Power.** The <ItemLink id="arseng:source_acceptor" /> turns 1 Source into 16 AE, as much as 32 FE, for the network it is connected to.
- **Tunnels.** Use a <ItemLink id="ars_nouveau:source_gem" /> on a placed <ItemLink id="ae2:me_p2p_tunnel" /> for Source, or a <ItemLink id="ars_nouveau:novice_spell_book" /> for
  spells. A spell shot at the entrance flies on from the exit.

Some items of the addons are switched off, see [Disabled Items](disabled_items.md).
