---
navigation:
  parent: index.md
  title: "Stage 7: Composites & Chips"
  icon: fabcore:crystal_puller
  position: 7
---

# Stage 7: Composites & Chips

The last stage has two chains of modern materials.

Silicon for chips: the metallurgical silicon of stage 6 (from the [Arc Furnace](machines/arc_furnace.md)) is purified into
polysilicon in the [Siemens Reactor](machines/siemens_reactor.md), and the
[Crystal Puller](machines/crystal_puller.md) grows a single crystal, the silicon boule, from the melt.

Carbon composites: the [Resin Reactor](machines/resin_reactor.md) makes epoxy resin and precursor fibre, the
[Carbon Oven](machines/carbon_oven.md) bakes the fibre into carbon fibre, and the [Autoclave](machines/autoclave.md)
cures fibre and resin into a carbon composite.

Chips: the chip production turns the boule into chips in nine steps, each in its own machine. The
[Wafer Saw](machines/wafer_saw.md) slices it into wafers, the [Lapping Machine](machines/lapping_machine.md) polishes
them, the [Oxidation Furnace](machines/oxidation_furnace.md) grows a glass layer, the [Spin Coater](machines/spin_coater.md)
coats them with photoresist, the [Lithography Stepper](machines/lithography_stepper.md) exposes the pattern of a
photomask, which sets the type of the wafer, the [Wet Bench](machines/wet_bench.md) etches it, the
[Ion Implanter](machines/ion_implanter.md) dopes it, and the [Sputter Chamber](machines/sputter_chamber.md) lays the
metal wiring. The Wafer Saw cuts the finished wafer into dies, and the [Packaging Line](machines/packaging_line.md)
packs each die into a chip. The [Assembler](machines/assembler.md) of stage 5 puts the chips into circuits.

The machines are built from <ItemLink id="fabcore:titanium_casing" />. Many of them need gases from Mekanism (hydrogen, hydrogen chloride, oxygen,
ethene) and argon.

This stage has no gate machine yet.

Step by step, with every input and by-product: [Silicon and Chips](lines/chips.md) and [Carbon Composites](lines/carbon_composites.md) lines.

<SubPages />
