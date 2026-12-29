---
navigation:
  parent: mechanics.md
  title: Several Recipes at Once
  icon: fabcore:clay_kiln
  position: 4
since: "0.44.0"
---

# Several Recipes at Once

The *Fabrica* was not built one ingot at a time. Neither should you.

Every machine that makes bulk materials runs up to **8 recipes at once**: ores, metals, chemicals, polymers, plates and
rods, in every stage from the Clay Kiln on. You build nothing for it. Eight recipes take as long as one.

## How it works

- When a recipe starts, the machine takes as many as it has ingredients, room for the products and power for, up to 8.
  Three ingots in a Rolling Mill are three recipes.
- What arrives later waits for the next start. So fill the machine first, or keep its inputs stocked.
- The screen shows the number under the products: *Parallel: 8* is the most the machine can do, *Parallel: 3 / 8* what it
  runs right now.

## What it costs

Nothing comes for free. Eight recipes take eight times the ingredients, fluids, steam, fuel and power of one, so each
product costs as much as before.

- With too little power the machine gets slower, but loses nothing. The plain
  <ItemLink id="fabcore:energy_input_hatch" /> takes 10,000 FE per tick; the
  <ItemLink id="fabcore:high_current_energy_input_hatch" /> takes far more.
- One mould is enough for all of them, since it is not used up.
- Machines that turn need no faster shaft and no more stress.

## With overclocking

[Overclocking](overclocking.md) makes each of the recipes faster, and the two multiply: 8 recipes at 8 times the speed
make 64 times as much. The machine and its energy hatches must hold the power of one tick of all recipes together,
otherwise it runs fewer of them. A High-Current Energy Input Hatch solves that.

## The exceptions

| Machine | Recipes at once |
|---|---|
| [Assembler](../machines/assembler.md) and all machines of the [chip production](../machine_groups/chip_production.md) | 1 |
| [Stamp Mill](../machines/stamp_mill.md) | 1 for each stamp, up to 5 |
| [Boiler](../machines/boiler.md) | 1 for each middle layer, up to 4 |
| [Jumbo Dynamo](../machines/jumbo_dynamo.md) | 8 |
