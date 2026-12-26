---
navigation:
  parent: machines.md
  title: Vending Machine
  icon: fabcore:vending_machine
  position: 20
item_ids:
  - fabcore:vending_machine
since: "0.35.0"
---

# Vending Machine

The Vending Machine sells supplies for coins. It stood in the crew quarters of the plans, between the showers and the
canteen. It never refused anyone who had the right change.

## How it works

Click any block of the finished machine. Its shop shows what it offers, the price, and your coins. Put what you want into
the basket, then choose **Checkout** and **Place Order**. The items go straight into your inventory.

- The machine needs no power, never runs out and has no owner. Every player pays from their own account.
- A basket that you leave alone for a minute is emptied. Nothing is paid before you place the order.
- It only sells. It does not buy.

The shop and the coins come from FTB Economy; without that mod the machine is only furniture. What it sells is up to the
modpack.

## Crafting

<RecipeFor id="vending_machine" />

## Building it

<GameScene zoom="3.0" interactive={true}>
  <ImportStructure src="scenes/vending_machine_structure.snbt" />
</GameScene>

The Vending Machine is 2 × 3 × 1 blocks (width × height × depth): the controller,
<ItemLink id="fabcore:vending_machine" />, and five <ItemLink id="minecraft:iron_block" />. The controller is in the
middle row, on the side the scene shows. The machine forms by itself.

## Formed

<GameScene zoom="3.0" interactive={true}>
  <ImportStructure src="scenes/vending_machine_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="2" y="3" z="1" />
</GameScene>

A tall machine with a lit window, a coin slot and a tray.
