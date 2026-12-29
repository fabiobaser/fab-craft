---
navigation:
  parent: mechanics.md
  title: Water
  icon: mekanismdieselgenerators:end_suction_pump
  position: 10
since: "0.43.3"
---

# Water

Steam begins as water, and so does much of the chemistry after it. A bucket is enough to start a machine. It is not
enough to run one.

## Which pump

| Pump | From | Water | Drive |
|---|---|---|---|
| <ItemLink id="create:mechanical_pump" /> | before steel | 32 mB/t at 64 RPM, 128 mB/t at 256 RPM | rotation |
| <ItemLink id="mekanismdieselgenerators:end_suction_pump" /> | the first steel | 250 mB/t at 64 RPM, 1,000 mB/t at 256 RPM | rotation |
| <ItemLink id="mekanism:electric_pump" /> | electricity | about 50 mB/t; 1,000 mB/t with 8 <ItemLink id="mekanism:upgrade_speed" />s | 40 FE/t; 4,000 FE/t with the upgrades |

The End-Suction Pump is the best choice from the first steel on. The Electric Pump is for places without a shaft.

## Before steel

Lead a <ItemLink id="create:fluid_pipe" /> into a pool of water that refills itself, at least 2 × 2 blocks, and put a
Mechanical Pump into the pipe. Its arrow points to the machine. It moves half its RPM in mB per tick, so 40 RPM are
enough for a [Boiler](../machines/boiler.md) with one middle layer.

## The End-Suction Pump

It is crafted from three steel ingots, a Mechanical Pump and a <ItemLink id="create:shaft" />.

1. Stand on the side of the water and place the pump, so that its suction side faces you.
2. The block at the suction side must be a water source. It is never used up, so a single one is enough.
3. Connect a Create shaft to the far side. The pump needs at least 8 RPM.
4. The water leaves at the top: put a fluid input hatch or a pipe there.

Right against the pump, use a pipe of Mekanism Diesel Generators or of Mekanism. It does not push into a Fluid Pipe of
Create.

| Speed | Water | Stress |
|---|---|---|
| 32 RPM | 125 mB/t | 26 su |
| 64 RPM | 250 mB/t | 64 su |
| 128 RPM | 500 mB/t | 512 su |
| 256 RPM | 1,000 mB/t | 4,096 su |

A <ItemLink id="create:water_wheel" /> gives 256 su at 8 RPM. Three steps from a large to a small cogwheel make 64 RPM
of it. Two pumps at 64 RPM need far less stress than one at 128.

## Pipes and hatches

A pump is only as good as what comes after it.

| Part | Passes |
|---|---|
| <ItemLink id="fabcore:crude_fluid_input_hatch" /> | about 50 mB/t |
| <ItemLink id="fabcore:fluid_input_hatch" /> | about 200 mB/t |
| <ItemLink id="mekanismdieselgenerators:tiny_copper_fluid_pipe" /> | about 200 mB/t |
| <ItemLink id="mekanism:basic_mechanical_pipe" /> | 250 mB/t |
| <ItemLink id="mekanism:advanced_mechanical_pipe" /> | 1,000 mB/t |

If one hatch is not enough, use several, see [Hatches](hatches.md).

## How much you need

| Machine | Water |
|---|---|
| [Boiler](../machines/boiler.md) | 20 mB/t for each middle layer, 80 mB/t at most |
| [Ball Mill](../machines/ball_mill.md), [Flotation Cell](../machines/flotation_cell.md) | up to 5 mB/t |
| [Electrolyzer](../machines/electrolyzer.md) | 2.5 mB/t |

[Overclocking](overclocking.md) raises these amounts with the speed.

The [Jumbo Dynamo](../machines/jumbo_dynamo.md) gives all of its steam back as water. Pipe it back into the Boiler, and
the loop needs only its first filling.
