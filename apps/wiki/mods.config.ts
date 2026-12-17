/**
 * The mods of the wiki. Each entry gets its own docs in docs/<id>, its own sidebar and an entry in the mod switcher.
 * name and version are read from mods/<folder>/gradle.properties, so they never go out of date.
 */
export type ModConfig = {
  /** URL path and folder in docs/; also the docs plugin id */
  id: string;
  /** Folder of the mod in the repository's mods/ */
  folder: string;
  /** One sentence for the mod switcher and the home page */
  description: string;
  /** Item whose texture is the mod's icon */
  icon: string;
};

const mods: ModConfig[] = [
  {
    id: 'fab-core',
    folder: 'fab-core',
    description: 'Multiblock machines of an ore and metal production chain in seven stages.',
    icon: 'fabcore:riveted_iron_casing',
  },
  {
    id: 'fab-crops',
    folder: 'fab-crops',
    description: 'Crop breeding with genomes: improve genes and cross crops to find new ones.',
    icon: 'fabcrops:crop_sticks',
  },
];

export default mods;
