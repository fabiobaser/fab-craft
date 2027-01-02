import {createContext} from 'react';
import type {Category, Recipe} from './dump';

export type Categories = ReadonlyMap<string, Category>;

/** The recipe categories of the loaded dump, by id */
export const CategoriesContext = createContext<Categories>(new Map());

/** The name on the recipe tab in the game, or the id without one */
export function categoryName(categories: Categories, id: string): string {
  return categories.get(id)?.name ?? id;
}

/** Like `categoryName`, but tells shapeless crafting apart. */
export function recipeName(categories: Categories, {category, backingRecipe}: Recipe): string {
  const shapeless = category === 'minecraft:crafting' && backingRecipe?.serializer === 'minecraft:crafting_shapeless';
  return shapeless ? 'Shapeless Crafting' : categoryName(categories, category);
}
