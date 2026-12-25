// A new player starts with one book: the guide of Fab Core, the ship's archive. The books of the other mods are
// switched off in their configs (see "Starting book" in modpack/README.md) and stay craftable.
//
// This listens to the event itself and not to PlayerEvents.loggedIn, because it has to run before the other mods.

const TemporalSiteManager = Platform.isLoaded('tbos')
  ? Java.loadClass('com.nightbeam.tbos.site.TemporalSiteManager')
  : null

NativeEvents.onEvent('highest', 'net.neoforged.neoforge.event.entity.player.PlayerEvent$PlayerLoggedInEvent', event => {
  const player = event.entity

  // Remnants: Roguelite Dungeons (tbos) has no setting for its Archivist's Journal. It gives the journal, with a message in the chat, to
  // every player it has not greeted yet, so the player is marked as greeted first.
  if (TemporalSiteManager) TemporalSiteManager.data(player.server.overworld()).markGreeted(player.uuid)

  // Only on the very first login: players of existing worlds get nothing.
  if (player.stats.playTime == 0) player.give(Item.of('guideme:guide[guideme:guide_id="fabcore:guide"]'))
})
