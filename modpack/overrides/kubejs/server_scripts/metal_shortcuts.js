// Iron, copper and gold go through Fab Core's machines like every other metal (Fabio, 2026-12-30; decided, see
// mods/fab-core/docs/decisions/ore-routes.md). unification.js does this for the metals of FTB Materials; this file
// closes what is left:
// - vanilla's furnace and blast furnace recipes of ore and raw ore. Gear -> nuggets and netherite scrap stay.
// - Create: crushing and washing give no metal any more, neither from ore nor from gravel, sand, tuff and the coloured
//   stones. What else they give stays (flint, quartz, ...). Crushed ores no longer smelt. Horse armor stays.
// - The dusts of Neo Vitae and the clusters of Thaumaturge do not smelt in a furnace, but in Fab Core's machines, with
//   the same yield.
//
// Two recipes are new, or the pack would lock itself:
// - A furnace makes one iron nugget out of a raw iron (Fabio's choice): the first machine, the Stamp Mill, needs shafts,
//   and those need Andesite Alloy. An ingot this way costs 9 raw iron. No blast furnace recipe, so it stays slow.
// - Gold in the machines of stage 1, one ingot per raw ore. Fab Core has a way for gold only from stage 5 on, and the
//   magic mods need gold earlier.
//
// Not touched: the nodes of Malum, which are made from spirits, and the metal berries of the Twilight Forest.

const VANILLA_ORE_SMELTING = /^minecraft:(iron|copper|gold)_ingot_from_(smelting|blasting)_(raw_[a-z]+|[a-z_]+_ore)$/
const CREATE_CRUSHED_SMELTING = /^create:(smelting|blasting)\/(iron|copper|gold)_ingot_from_crushed$/
const THAUMATURGE_CLUSTER_SMELTING = /^thaumaturge:(iron|copper|gold)_ingot_(blasting_)?from_cluster$/

const CREATE_ORE_TYPES = ['create:crushing', 'create:milling', 'create:splashing']
const CREATE_METAL_RESULT = /^create:crushed_raw_|^(minecraft|create|ftbmaterials):(iron|copper|gold|zinc)_nugget$/
const CREATE_KEPT = /horse_armor$|_node$/
// A recipe that gives only these without its metal is removed.
const CREATE_WASTE = ['create:experience_nugget', 'minecraft:cobblestone', 'minecraft:cobbled_deepslate',
  'minecraft:netherrack', 'minecraft:end_stone', 'minecraft:blackstone']

// Dusts that melt in the furnace of their metal (tag fabcore:washed_ores/<metal>), and those for the Arc Furnace.
const NEO_VITAE_WASHED = ['iron', 'copper', 'gold', 'tin', 'zinc', 'lead', 'osmium']
const NEO_VITAE_ARC_FURNACE = ['nickel', 'silver', 'antimony', 'tungsten', 'iridium']
const NEO_VITAE_DUST_SMELTING = new RegExp(
  `^neovitae:materials/(smelting|blasting)_(${NEO_VITAE_WASHED.concat(NEO_VITAE_ARC_FURNACE).join('|')})_dust$`)

ServerEvents.tags('item', event => {
  NEO_VITAE_WASHED.forEach(metal => {
    if (Item.exists(`neovitae:${metal}_dust`)) event.add(`fabcore:washed_ores/${metal}`, `neovitae:${metal}_dust`)
  })
})

ServerEvents.recipes(event => {
  const removed = {}
  const remove = (name, filter) => {
    const ids = []
    event.forEachRecipe(filter, recipe => { ids.push(String(recipe.getId())) })
    ids.forEach(id => event.remove({ id: id }))
    removed[name] = ids.length
    if (ids.length === 0) console.warn(`Metal shortcuts: no ${name} recipes, look for their new names`)
  }
  remove('vanilla', { id: VANILLA_ORE_SMELTING })
  remove('crushed ore', { id: CREATE_CRUSHED_SMELTING })
  remove('Thaumaturge cluster', { id: THAUMATURGE_CLUSTER_SMELTING })
  remove('Neo Vitae dust', { id: NEO_VITAE_DUST_SMELTING })

  // Create: take the metal out of the results.
  const changed = []
  CREATE_ORE_TYPES.forEach(type => event.forEachRecipe({ type: type }, recipe => {
    const id = String(recipe.getId())
    if (CREATE_KEPT.test(id)) return
    const json = JSON.parse(String(recipe.json))
    const results = json.results || []
    const rest = results.filter(r => !CREATE_METAL_RESULT.test(String(r.id)))
    if (rest.length === results.length) return
    json.results = rest
    const crushed = JSON.stringify(json.ingredients || []).includes('create:crushed_raw_')
    changed.push([id, !crushed && rest.some(r => !CREATE_WASTE.includes(String(r.id))) ? json : null])
  }))
  changed.forEach(e => {
    event.remove({ id: e[0] })
    if (e[1]) event.custom(e[1]).id(e[0])
  })

  // New recipes, in the form of Fab Core's own.
  const item = (id, count) => ({ content: { item: id, count: count } })
  const machine = (name, ticks, inputs, output, count) => {
    event.custom({
      type: `fabcore:${name.split('/')[0]}`,
      duration: ticks,
      priority: 0,
      inputs: inputs,
      outputs: { item: [item(output, count)] },
    }).id(`fabcraft:${name}`)
  }
  const rotation = () => [{ content: { mode: 'RPM', torque_override: { enable: false, value: 0.0 }, value: 1.0 } }]

  event.smelting('minecraft:iron_nugget', 'minecraft:raw_iron').id('fabcraft:iron_nugget_from_raw_iron')

  machine('stamp_mill/raw_gold', 8, { item: [item('minecraft:raw_gold', 1)], create_rotation: rotation() },
    'ftbmaterials:gold_chunk', 1)
  machine('wooden_sluice/gold_chunk', 100, {
    item: [item('ftbmaterials:gold_chunk', 1)],
    fluid: [{ content: { amount: 100, fluid: 'minecraft:water' } }],
    create_rotation: rotation(),
  }, 'ftbmaterials:gold_cluster', 1)
  machine('clay_kiln/gold_cluster', 160, { item: [item('ftbmaterials:gold_cluster', 1)] }, 'minecraft:gold_ingot', 1)

  if (Item.exists('thaumaturge:cluster_iron')) {
    machine('clay_kiln/purified_copper', 160, { item: [item('thaumaturge:cluster_copper', 1)] }, 'minecraft:copper_ingot', 2)
    machine('clay_kiln/purified_gold', 160, { item: [item('thaumaturge:cluster_gold', 1)] }, 'minecraft:gold_ingot', 2)
    machine('roasting_kiln/purified_iron', 160, { item: [item('thaumaturge:cluster_iron', 1)] }, 'fabcore:roasted_iron_ore', 2)
  }
  NEO_VITAE_ARC_FURNACE.filter(metal => Item.exists(`neovitae:${metal}_dust`)).forEach(metal => {
    machine(`arc_furnace/${metal}_neo_vitae_dust`, 200, {
      item: [item(`neovitae:${metal}_dust`, 1), item('ftbmaterials:coal_coke_gem', 1)],
      forge_energy: [{ content: 8192, perTick: true }],
    }, `ftbmaterials:${metal}_ingot`, 1)
  })

  console.info(`Metal shortcuts: removed ${JSON.stringify(removed)}, took the metal out of ${changed.length} Create recipes `
    + `(${changed.filter(e => !e[1]).length} of them removed)`)
})
