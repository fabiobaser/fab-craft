// Forgeweave's steel is a pack metal (FTB Materials unifies it): its plates, gears, rods, wires and dusts are made in
// machines, not by hand. This removes Forgeweave's crafting recipes for them; Create's and Immersive Engineering's
// pressing recipes stay. The smeltery is limited by the datapack overrides in kubejs/data/forgeweave, written by
// modpack/forgeweave/generate_overrides.py. See modpack/README.md, "Forgeweave".

const FORGEWEAVE_STEEL_PARTS = [
  'steel_plate', 'steel_double_plate', 'steel_gear', 'steel_rod', 'steel_wire',
  'steel_dust', 'steel_tiny_dust', 'steel_small_dust_from_dust', 'steel_small_dust_from_tiny_dust',
]

ServerEvents.recipes(event => {
  FORGEWEAVE_STEEL_PARTS.forEach(id => event.remove({ id: `forgeweave:${id}` }))
  console.info(`Removed ${FORGEWEAVE_STEEL_PARTS.length} Forgeweave steel crafting recipes`)
})
