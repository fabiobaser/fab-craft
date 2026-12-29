---
navigation:
  parent: mechanics.md
  title: Overclocking
  icon: fabcore:overclocking_hatch
  position: 5
item_ids:
  - fabcore:overclocking_hatch
since: "0.36.0"
---

# Overclocking

Every machine of the *Fabrica* was built to run at the speed its makers thought wise. They are not here to object.

The <ItemLink id="fabcore:overclocking_hatch" /> makes a machine that runs on FE faster. It replaces a casing block like
any other [hatch](hatches.md), and its one slot takes up to 64 circuits of one kind. The circuits are not used up. The
machine needs the same ingredients and makes the same products, only faster and with more power.

## Crafting

<RecipeFor id="overclocking_hatch" />

## How fast

A better circuit gives more, and each further circuit gives less than the one before: four times as many circuits give
twice the bonus.

| Circuits | 1 | 4 | 16 | 64 |
|---|---|---|---|---|
| <ItemLink id="fabcore:analog_circuit" /> | × 1.13 | × 1.25 | × 1.5 | × 2 |
| <ItemLink id="fabcore:electronic_circuit" /> | × 1.38 | × 1.75 | × 2.5 | × 4 |
| <ItemLink id="fabcore:digital_circuit" /> | × 1.88 | × 2.75 | × 4.5 | × 8 |
| <ItemLink id="fabcore:quantum_circuit" /> | × 2.88 | × 4.75 | × 8.5 | × 16 |

## What it costs

The power grows faster than the speed. The machine's screen shows both.

| Speed | Power per tick | Energy for each recipe |
|---|---|---|
| × 2 | × 3 | × 1.5 |
| × 4 | × 9 | × 2.25 |
| × 8 | × 27 | × 3.4 |
| × 16 | × 81 | × 5.1 |

- With too little power an overclocked machine waits again and again, and can end up slower than without circuits. Take
  some out until the power suffices.
- The plain <ItemLink id="fabcore:energy_input_hatch" /> takes 10,000 FE per tick. Beyond that, use the
  <ItemLink id="fabcore:high_current_energy_input_hatch" />.
- If a recipe needs more FE at once than the machine and its energy hatches can hold, it cannot start, and the screen says
  so: add an energy hatch or take circuits out.

## Rules

- It works on the machines of stages 5 to 7. Machines that run on steam, fire or rotation have no use for circuits.
- It multiplies with the [recipes a machine runs at once](parallel_recipes.md). If the power is not enough for all of
  them, the machine runs fewer.
- Only one Overclocking Hatch counts for a machine, the fastest. It cannot be shared by two machines.
- A change of the circuits takes effect with the next recipe.
