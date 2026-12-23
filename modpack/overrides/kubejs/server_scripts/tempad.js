// Tempad (teleporting to saved places), tied to the stages by the components of Fab Core. Without this, everything is
// iron, glass, ender pearls and some netherite scrap, so it could be built long before the stages ask for travel.
//
// Every device that opens a Timedoor takes a component; Time Steel, cells, cards and upgrades keep Tempad's recipes:
// - Stage 5: the Timedoor Projector (a fixed block) takes Vacuum Tubes instead of copper.
// - Stage 6: the Tempad (teleports from anywhere) and the Time Twister (back to where you were) take an Electronic
//   Circuit, the Tempad instead of quartz.

ServerEvents.recipes(event => {
  const TIME_STEEL = 'tempad:time_steel'
  const TINTED = '#c:glass_blocks/tinted'
  const PEARL = '#c:ender_pearls'
  const BATTERY = 'tempad:chronon_battery'
  const TUBE = 'fabcore:vacuum_tube'
  const ELECTRONIC = 'fabcore:electronic_circuit'

  const replace = (id, result, pattern, key) => {
    event.remove({ id: id })
    event.shaped(result, pattern, key).id(id)
  }

  // Stage 5
  replace('tempad:timedoor_projector', 'tempad:timedoor_projector',
    ['TT ', 'GEC', 'III'],
    { T: TUBE, G: '#c:glass_blocks/colorless', E: PEARL, C: 'tempad:chronon_cell', I: '#c:storage_blocks/iron' })

  // Stage 6
  replace('tempad:tempad', 'tempad:tempad',
    ['GGG', 'LER', 'TBT'],
    { G: TINTED, L: ELECTRONIC, E: PEARL, R: 'minecraft:redstone_lamp', T: TIME_STEEL, B: BATTERY })
  replace('tempad:time_twister', 'tempad:time_twister',
    ['TGL', 'BEG', 'TG '],
    { T: TIME_STEEL, G: TINTED, L: ELECTRONIC, B: BATTERY, E: PEARL })
})
