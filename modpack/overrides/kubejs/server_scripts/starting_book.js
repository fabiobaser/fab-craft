// The Archivist's Journal has no recipe of its own, because every player used to start with one
// (startup_scripts/starting_book.js).
ServerEvents.recipes(event => {
  event.shapeless('tbos:archivists_journal', ['minecraft:book', 'minecraft:amethyst_shard'])
    .id('fabcraft:archivists_journal')
})
