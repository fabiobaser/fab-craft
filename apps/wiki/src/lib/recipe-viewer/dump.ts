/**
 * The format of a recipe dump (formatVersion 3), as Fab Core's /recipedump writes it
 * (mods/fab-core/src/main/java/dev/fabmods/core/compat/recipedump). The wiki imports a dump with
 * `npm run import-recipes` into static/recipes/.
 */

export const FORMAT_VERSION = 3;

export type StackKind = 'item' | 'fluid' | 'other';

/** A concrete stack: an item, a fluid or another ingredient such as a Mekanism chemical. */
export interface Stack {
  readonly kind: StackKind;
  readonly id: string | null;
  /** Items: count. Fluids: millibuckets. */
  readonly amount: number;
  /** 1 = always. Outputs below 1 are chance outputs. */
  readonly chance: number;
  /** For kind "other": Java class of EMI's stack or JEI's ingredient, such as Mekanism's ChemicalEmiStack or ChemicalStack. */
  readonly otherType: string | null;
  /** Data component patch, only when it differs from the default. */
  readonly components: {readonly [key: string]: unknown} | null;
  /** English display name */
  readonly name: string | null;
  /** File name of the rendered icon in the icons folder next to the dump */
  readonly icon: string | null;
  /** Stack left behind after use (such as an empty bucket) */
  readonly remainder: Stack | null;
}

/** One input or catalyst slot. All slots of a recipe are needed; the options of a slot are alternatives. */
export interface Slot {
  readonly amount: number;
  readonly chance: number;
  readonly options: readonly [Stack, ...Stack[]];
  /** Tag id, when the viewer shows the slot as one tag */
  readonly tag: string | null;
  readonly tagRegistry: string | null;
}

export interface BackingRecipe {
  readonly id: string;
  readonly type: string | null;
  readonly serializer: string | null;
  /** The recipe as JSON; the import keeps it only for shaped crafting */
  readonly json: unknown;
  readonly reconstructed: boolean;
}

export interface Recipe {
  /** Unique within a dump */
  readonly key: string;
  readonly id: string | null;
  readonly category: string;
  /** true when no data pack recipe is behind it (made by the viewer or a plugin) */
  readonly synthetic: boolean;
  readonly inputs: readonly Slot[];
  readonly catalysts: readonly Slot[];
  readonly outputs: readonly Stack[];
  readonly backingRecipe: BackingRecipe | null;
}

export interface Category {
  readonly id: string;
  /** English name, as on the recipe tab in the game */
  readonly name: string | null;
  readonly icon: string | null;
}

export interface Dump {
  readonly formatVersion: number;
  readonly meta: {
    readonly timestamp: string;
    readonly minecraftVersion: string;
    readonly neoforgeVersion: string;
    readonly exporter: {readonly id: string; readonly version: string};
    readonly mods: readonly {readonly id: string; readonly name: string; readonly version: string}[];
  };
  readonly categories: readonly Category[];
  readonly recipes: readonly Recipe[];
}
