// The quest Paimon in the chapter The Hunt counts whether the player kills Paimon or spares him.
//
// Sparing is a criterion of data/fabcraft/advancement/hunt/paimon.json. The kill cannot be one: his death scene takes 13
// seconds, and the game forgets who hit him after 5, so player_killed_entity never fires. Everybody near him gets it here.

EntityEvents.death('wrathofpaimon:paimon', event => {
  const { entity, level, server } = event
  server.runCommandSilent(`execute in ${level.dimension} positioned ${entity.x} ${entity.y} ${entity.z} run ` +
    'advancement grant @a[distance=..96] only fabcraft:hunt/paimon killed')
})
