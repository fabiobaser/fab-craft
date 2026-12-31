// Metal from Mystical Agriculture and Productive Bees comes out of the Flotation Cell of stage 6, and only as raw ore
// (decided, see mods/fab-core/docs/decisions/ore-routes.md). Until then the veins are the way to metal. Crops and bees
// can be grown from the start, and their essences and combs stored.
//
// - Essences: the crafting recipes to ingots are removed. A batch keeps Mystical Agriculture's amounts.
// - Combs: the centrifuge gives only the wax. A batch gives what the centrifuge gave on average.
// - Everything that is not a metal (coal, redstone, gems, ...) stays as the mods made it, and so do the metals of magic
//   mods and tools.

// Every batch, like the dirty dust of the Flotation Cell.
const FLOTATION = { ticks: 100, water: 500, frother: 25, air: 100, fePerTick: 1024 }

// Metal: raw ore, amount from 8 essences. Aluminium has no raw ore in the pack: its ore is bauxite.
const ESSENCES_PER_METAL = 8
const ESSENCE_RAW_ORES = {
  iron: ['minecraft:raw_iron', 6],
  copper: ['minecraft:raw_copper', 6],
  gold: ['minecraft:raw_gold', 4],
  osmium: ['ftbmaterials:osmium_raw_ore', 4],
  tin: ['ftbmaterials:tin_raw_ore', 4],
  lead: ['ftbmaterials:lead_raw_ore', 4],
  zinc: ['ftbmaterials:zinc_raw_ore', 4],
  silver: ['ftbmaterials:silver_raw_ore', 4],
  nickel: ['ftbmaterials:nickel_raw_ore', 4],
  aluminum: ['ftbmaterials:bauxite_stone_ore', 8],
  platinum: ['ftbmaterials:platinum_raw_ore', 2],
  uranium: ['ftbmaterials:uranium_raw_ore', 2],
  iridium: ['ftbmaterials:iridium_raw_ore', 2],
}

// Alloy: the raw materials of its metals, in the alloy's ratio.
const ALLOY_RAW_MATERIALS = {
  bronze: [['minecraft:raw_copper', 3], ['ftbmaterials:tin_raw_ore', 1]],
  brass: [['minecraft:raw_copper', 2], ['ftbmaterials:zinc_raw_ore', 2]],
  steel: [['minecraft:raw_iron', 3], ['minecraft:coal', 1]],
  constantan: [['minecraft:raw_copper', 2], ['ftbmaterials:nickel_raw_ore', 2]],
  electrum: [['minecraft:raw_gold', 2], ['ftbmaterials:silver_raw_ore', 2]],
  invar: [['minecraft:raw_iron', 3], ['ftbmaterials:nickel_raw_ore', 1]],
}
const ESSENCES_PER_ALLOY = 13

// Bee: combs in, raw ore out. The centrifuge gave one with a chance of 40 % (uranium 20 %, iridium 15 %).
const COMB_RAW_ORES = {
  iron: [5, 'minecraft:raw_iron', 2],
  copper: [5, 'minecraft:raw_copper', 2],
  gold: [5, 'minecraft:raw_gold', 2],
  tin: [5, 'ftbmaterials:tin_raw_ore', 2],
  zinc: [5, 'ftbmaterials:zinc_raw_ore', 2],
  lead: [5, 'ftbmaterials:lead_raw_ore', 2],
  silver: [5, 'ftbmaterials:silver_raw_ore', 2],
  nickel: [5, 'ftbmaterials:nickel_raw_ore', 2],
  osmium: [5, 'ftbmaterials:osmium_raw_ore', 2],
  aluminum: [5, 'ftbmaterials:bauxite_stone_ore', 2],
  platinum: [5, 'ftbmaterials:platinum_raw_ore', 2],
  titanium: [5, 'ftbmaterials:titanium_raw_ore', 2],
  tungsten: [5, 'ftbmaterials:tungsten_raw_ore', 2],
  radioactive: [5, 'ftbmaterials:uranium_raw_ore', 1],
  iridium: [20, 'ftbmaterials:iridium_raw_ore', 3],
}

// Alloy bee: combs for the raw materials above. The centrifuge gave 4 to 6 nuggets of the alloy, of steel 7 to 12.
const ALLOY_COMBS = { bronze: 7, brass: 7, constantan: 7, electrum: 7, invar: 7, steel: 4 }

const ESSENCE_RING = ['EEE', 'E E', 'EEE']
// Essence, recipe, pattern, result, amount: as in Mystical Agriculture.
const ESSENCES_WITHOUT_RECIPE = [
  ['sulfur', 'sulfur', ['EEE'], 'ftbmaterials:sulfur_dust', 8],
  ['saltpeter', 'niter', ['EEE'], 'ftbmaterials:niter_dust', 8],
  ['graphite', 'graphite_ingot', ESSENCE_RING, 'ftbmaterials:graphite_ingot', 5],
  ['ruby', 'ruby', ESSENCE_RING, 'ftbmaterials:ruby_gem', 6],
  ['sapphire', 'sapphire', ESSENCE_RING, 'ftbmaterials:sapphire_gem', 6],
  ['apatite', 'apatite', ESSENCE_RING, 'ftbmaterials:apatite_gem', 16],
]

ServerEvents.recipes(event => {
  const added = []
  const missing = []

  const flotation = (name, input, count, outputs) => {
    const items = outputs.map(o => ({ content: { item: o[0], count: o[1] } }))
    const fluid = (id, amount) => ({ content: { fluid: id, amount: amount } })
    event.custom({
      type: 'fabcore:flotation_cell',
      duration: FLOTATION.ticks,
      priority: 0,
      inputs: {
        item: [{ content: Object.assign({ count: count }, input) }],
        fluid: [
          fluid('minecraft:water', FLOTATION.water),
          fluid('fabcore:frother', FLOTATION.frother),
          fluid('fabcore:compressed_air', FLOTATION.air),
        ],
        forge_energy: [{ content: FLOTATION.fePerTick, perTick: true }],
      },
      outputs: { item: items },
    }).id(`fabcraft:flotation_cell/${name}`)
    added.push(name)
  }

  const essence = (metal, count, outputs) => {
    const ingotRecipe = new RegExp(`^mysticalagriculture:essence/[a-z0-9_]+/${metal}_ingot$`)
    const ids = []
    event.forEachRecipe({ id: ingotRecipe }, recipe => { ids.push(String(recipe.getId())) })
    // Crops without an ingot recipe are switched off.
    if (ids.length === 0) return
    ids.forEach(id => event.remove({ id: id }))
    flotation(`${metal}_essence`, { item: `mysticalagriculture:${metal}_essence` }, count, outputs)
  }
  Object.keys(ESSENCE_RAW_ORES).forEach(metal => essence(metal, ESSENCES_PER_METAL, [ESSENCE_RAW_ORES[metal]]))
  Object.keys(ALLOY_RAW_MATERIALS).forEach(alloy => essence(alloy, ESSENCES_PER_ALLOY, ALLOY_RAW_MATERIALS[alloy]))

  // Mystical Agriculture's recipes of these essences do not load: their result is a tag, FTB Materials puts its item
  // there, and the recipe type cannot read that. The same recipes with the item. Silicon and lumium have the same
  // problem and are left out: silicon starts in stage 6, and lumium is a metal.
  ESSENCES_WITHOUT_RECIPE.forEach(([essence, id, pattern, item, count]) => {
    event.shaped(Item.of(item, count), pattern, { E: `mysticalagriculture:${essence}_essence` }).id(`fabcraft:essence/${id}`)
  })

  // The recipe of each comb in the centrifuge, by its bee.
  const centrifuge = {}
  event.forEachRecipe({ type: 'productivebees:centrifuge' }, recipe => {
    const json = JSON.parse(String(recipe.json))
    const bee = json.ingredient && json.ingredient.components && json.ingredient.components['productivebees:bee_type']
    if (bee) centrifuge[bee] = (centrifuge[bee] || []).concat(String(recipe.getId()))
  })
  const comb = (bee, count, outputs) => {
    const ids = centrifuge[`productivebees:${bee}`]
    if (!ids) {
      missing.push(bee)
      return
    }
    const ingredient = {
      type: 'productivebees:component',
      items: 'productivebees:configurable_honeycomb',
      components: { 'productivebees:bee_type': `productivebees:${bee}` },
    }
    ids.forEach(id => event.remove({ id: id }))
    event.custom({ type: 'productivebees:centrifuge', ingredient: ingredient, outputs: [{ item: { item: 'productivebees:wax' } }] })
      .id(`fabcraft:centrifuge/honeycomb_${bee}`)
    flotation(`${bee}_honeycomb`, ingredient, count, outputs)
  }
  Object.keys(COMB_RAW_ORES).forEach(bee => comb(bee, COMB_RAW_ORES[bee][0], [COMB_RAW_ORES[bee].slice(1)]))
  Object.keys(ALLOY_COMBS).forEach(alloy => comb(alloy, ALLOY_COMBS[alloy], ALLOY_RAW_MATERIALS[alloy]))

  console.info(`Bees and essences: ${added.length} recipes for the Flotation Cell: ${added.join(', ')}`)
  if (missing.length > 0) console.warn(`Bees and essences: no comb recipe of ${missing.join(', ')}, look for its new name`)
})
