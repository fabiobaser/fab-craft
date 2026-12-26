---
navigation:
  title: Wireless Power
  icon: fluxnetworks:flux_core
  position: 14
item_ids:
  - fluxnetworks:flux_dust
  - fluxnetworks:flux_core
  - fluxnetworks:flux_block
  - fluxnetworks:flux_plug
  - fluxnetworks:flux_point
  - fluxnetworks:flux_controller
  - fluxnetworks:flux_configurator
  - fluxnetworks:basic_flux_storage
  - fluxnetworks:herculean_flux_storage
  - fluxnetworks:gargantuan_flux_storage
---

# Wireless Power

Flux Networks carries power without cables, over any distance. In this pack it belongs to the endgame: it comes with the
reactors of the page [Power](power.md), after stage 7. Until then, Mekanism's Universal Cables do the work.

## Flux Dust

Flux Dust is not crafted. Place obsidian two blocks above bedrock, so that one block of air is between them, drop
redstone into the gap and hit the obsidian. A <ItemLink id="fluxnetworks:flux_block" /> does the same as the bedrock.

## Flux Cores

Every device is built from Flux Cores, and they take parts of the endgame:

| Item | Takes in this pack |
|---|---|
| 4 <ItemLink id="fluxnetworks:flux_core" /> | <ItemLink id="fabcore:quantum_circuit" />, 4 <ItemLink id="mekanismgenerators:fission_reactor_casing" />, 4 <ItemLink id="fluxnetworks:flux_dust" /> |

A first pair of plug and point takes 12 Flux Cores, so three Quantum Circuits.

## Building a network

- The <ItemLink id="fluxnetworks:flux_plug" /> takes power in. Put it at the reactor's turbine or an energy cube.
- The <ItemLink id="fluxnetworks:flux_point" /> gives power out. Put it at the energy hatch of a machine.
- Open both and choose the same network.
- Each device starts with a limit of 800,000 FE per tick. Raise it in its screen when a reactor gives more.
- The <ItemLink id="fluxnetworks:flux_controller" /> charges the items you carry. A network has only one.
- The <ItemLink id="fluxnetworks:basic_flux_storage" /> stores power for the whole network.
