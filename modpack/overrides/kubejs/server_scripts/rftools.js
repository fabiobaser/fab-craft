// Teleporting with RFTools Utility, tied to the stages by the components of Fab Core like Tempad (see tempad.js):
// - Stage 5: Matter Transmitter and Matter Receiver (fixed blocks) take Vacuum Tubes instead of redstone.
// - Stage 6: the Charged Porter (portable) takes an Electronic Circuit. The Advanced Charged Porter is made from it.

ServerEvents.recipes(event => {
  const IRON = '#c:ingots/iron'
  const PEARL = '#c:ender_pearls'
  const FRAME = 'rftoolsbase:machine_frame'
  const TUBE = 'fabcore:vacuum_tube'

  const replace = (name, pattern, key) => {
    const id = `rftoolsutility:${name}`
    event.remove({ id: id })
    event.shaped(id, pattern, key).id(id)
  }

  // Stage 5
  replace('matter_transmitter', ['PPP', 'TFT', 'III'], { P: PEARL, T: TUBE, F: FRAME, I: IRON })
  replace('matter_receiver', ['III', 'TFT', 'PPP'], { P: PEARL, T: TUBE, F: FRAME, I: IRON })

  // Stage 6
  replace('charged_porter', [' P ', 'PRP', 'ILI'],
    { P: PEARL, R: 'minecraft:redstone_block', I: IRON, L: 'fabcore:electronic_circuit' })
})
