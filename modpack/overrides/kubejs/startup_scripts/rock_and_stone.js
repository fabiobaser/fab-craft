// Ore deposits of Create: Rock & Stone. Without this list the mod turns on a deposit for every ore block it finds in
// the pack, platinum included. A deposit never runs out, so nobody would need the platinum veins of the End.
//
// Only the deposits named here generate, in chunks that are new. A number behind the name replaces the mod's weight:
// .deposit('create_rns:deposit_tin', 25)

if (Platform.isLoaded('create_rns')) {
  StartupEvents.rnsEnableDeposits(event => {
    event.overworld()
      .deposit('create_rns:deposit_coal')
      .deposit('create_rns:deposit_iron')
      .deposit('create_rns:deposit_copper')
      .deposit('create_rns:deposit_zinc')
      .deposit('create_rns:deposit_gold')
      .deposit('create_rns:deposit_redstone')
      .deposit('create_rns:deposit_tin')
      .deposit('create_rns:deposit_osmium')
      .deposit('create_rns:deposit_lead')
      .deposit('create_rns:deposit_uranium')

    event.nether()
      .deposit('create_rns:deposit_nether_gold')
      .deposit('create_rns:deposit_nether_quartz')
      .deposit('create_rns:deposit_nether_cobalt')
  })
}
