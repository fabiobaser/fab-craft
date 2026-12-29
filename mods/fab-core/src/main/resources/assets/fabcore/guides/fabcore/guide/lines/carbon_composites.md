---
navigation:
  parent: production_lines.md
  title: Carbon Composites
  icon: fabcore:carbon_composite
  position: 9
since: "0.26.0"
---

# Carbon Composites

Carbon composite is carbon fibre held together by hardened epoxy resin: light and very stiff. Both start as ethene in
the [Resin Reactor](../machines/resin_reactor.md).

| Step | Machine | Input | Output |
|---|---|---|---|
| 1 | [Resin Reactor](../machines/resin_reactor.md) | 200 mB Ethene + <ItemLink id="minecraft:string" /> | 2 <ItemLink id="fabcore:precursor_fibre" /> |
| 2 | [Carbon Oven](../machines/carbon_oven.md) | <ItemLink id="fabcore:precursor_fibre" /> + 50 mB Argon | <ItemLink id="fabcore:carbon_fibre" /> |
| 3 | [Resin Reactor](../machines/resin_reactor.md) | 200 mB Ethene + 100 mB Oxygen | 250 mB Epoxy Resin |
| 4 | [Autoclave](../machines/autoclave.md) | 4 <ItemLink id="fabcore:carbon_fibre" /> + 250 mB Epoxy Resin | <ItemLink id="fabcore:carbon_composite" /> |
| 4 | or [Autoclave](../machines/autoclave.md) | 2 <ItemLink id="fabcore:carbon_fibre" /> + 4 copper plates + 100 mB Epoxy Resin | 2 <ItemLink id="fabcore:epoxy_board" /> |

- **Per composite:** 2 string, 600 mB ethene (400 for the fibre, 200 for the resin), 100 mB oxygen and 200 mB argon.
- **Gases:** ethene comes from the [Steam Cracker](../machines/steam_cracker.md), oxygen and argon from the
  [Air Separator](../machines/air_separator.md).
- **Two products:** with copper plates in it, the Autoclave presses <ItemLink id="fabcore:epoxy_board" />, the board of
  the digital circuits; without one it makes carbon composite.

The [Assembler](../machines/assembler.md) builds carbon composite and titanium rods into the
<ItemLink id="fabcore:lightweight_frame" /> and the <ItemLink id="fabcore:rotor_blade" />. Epoxy resin also packs the
chips of the [Silicon and Chips](chips.md) line.
