/**
 * The mods of the wiki. Their guide books make up one guide: name and version are read from
 * mods/<folder>/gradle.properties, so they never go out of date.
 */
export type ModConfig = {
  /** Folder of the mod's item pages, of its chapter in the guide, and its anchor in the version history */
  id: string;
  /** Folder of the mod in the repository's mods/ */
  folder: string;
  /**
   * Makes the mod's guide book one chapter of the guide, at this place among the `position`s of the top level. Exactly
   * one mod has none: its pages are the top level.
   */
  chapter?: number;
};

const mods: ModConfig[] = [
  {id: 'fab-core', folder: 'fab-core'},
  // After Components, before Applied Energistics 2
  {id: 'fab-crops', folder: 'fab-crops', chapter: 10},
  // No guide book of its own: its page is in Fab Core's, among what the modpack adds
  {id: 'fab-ores', folder: 'fab-ores', chapter: 11},
];

export default mods;
