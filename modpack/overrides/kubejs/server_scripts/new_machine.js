// Crafting recipe for the Multiblocked2 machine mbd2:new_machine.
// Change the pattern and items as you like, then run /reload in game.
ServerEvents.recipes(event => {
  event.shaped('mbd2:new_machine', [
    'III',
    'IRI',
    'III'
  ], {
    I: 'minecraft:iron_ingot',
    R: 'minecraft:redstone'
  })
})
