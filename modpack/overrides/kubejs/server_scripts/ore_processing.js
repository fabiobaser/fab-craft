// The ore multiplication is Fab Core's: 1, 2 or 5 ingots per raw ore, depending on the machines (decided, see
// mods/fab-core/docs/decisions/ore-routes.md). Dust and clumps melt to ingots in Fab Core's furnaces, so the ways of
// other mods to them must not give more:
// - Mekanism's ore processing of the metals in this chain is removed (ore and raw ore -> dust, clump, shard, slurry,
//   crystal). Ingot -> dust stays, it gains nothing.
// - Neo Vitae's Athanor gives 1.5 fragments per ore or raw ore instead of 3 to 5, and its Alchemy Table no longer
//   grinds ore. Aluminium, platinum, titanium and uranium have no way through Neo Vitae: it would skip their lines.

const MEKANISM_ORE_PROCESSING = /^mekanism:processing\/(iron|copper|gold|tin|lead|osmium|uranium)\/((clump|crystal|dirty_dust|shard|slurry)\/.+|dust\/from_(dirty_dust|ore|raw_block|raw_ore))$/
const NEO_VITAE_METALS = '(iron|copper|gold|tin|zinc|lead|osmium|nickel|silver|antimony|tungsten|iridium)'
const NEO_VITAE_FRAGMENTS = new RegExp(`^neovitae:athanor/cutting_fluids/fragments_from_(ore|raw)_${NEO_VITAE_METALS}$`)
const NEO_VITAE_ORE_GRINDING = new RegExp(`^neovitae:alchemytable/dust_${NEO_VITAE_METALS}$`)
const NEO_VITAE_CLOSED = /^neovitae:(athanor|alchemytable|materials)\/.*_(aluminum|bauxite|platinum|titanium|uranium)(_dust)?$/
const NEO_VITAE_SECOND_FRAGMENT = 0.5

ServerEvents.recipes(event => {
  const removed = { mekanism: [], neovitae: [] }
  const collect = (list, id) => event.forEachRecipe({ id: id }, recipe => { list.push(String(recipe.getId())) })
  collect(removed.mekanism, MEKANISM_ORE_PROCESSING)
  collect(removed.neovitae, NEO_VITAE_ORE_GRINDING)
  collect(removed.neovitae, NEO_VITAE_CLOSED)

  const fragments = []
  event.forEachRecipe({ id: NEO_VITAE_FRAGMENTS }, recipe => {
    const json = JSON.parse(String(recipe.json))
    const fragment = json.guaranteed_outputs[0].id
    json.guaranteed_outputs = [{ count: 1, id: fragment }]
    json.chance_outputs = [{ chance: NEO_VITAE_SECOND_FRAGMENT, item: { count: 1, id: fragment } }]
    json.spiritus_boost = false // it would add to the chance
    fragments.push([String(recipe.getId()), json])
  })

  removed.mekanism.concat(removed.neovitae).forEach(id => event.remove({ id: id }))
  fragments.forEach(e => {
    event.remove({ id: e[0] })
    event.custom(e[1]).id(e[0].replace('neovitae:', 'kubejs:neovitae/'))
  })
  console.info(`Ore processing: removed ${removed.mekanism.length} Mekanism and ${removed.neovitae.length} Neo Vitae recipes, `
    + `lowered ${fragments.length} Neo Vitae recipes`)
})
