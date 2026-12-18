import React, {use, type ReactNode} from 'react';
import clsx from 'clsx';
import type {Recipe, Slot} from '@site/src/lib/recipe-viewer/dump';
import {CategoriesContext, recipeName} from '@site/src/lib/recipe-viewer/categories';
import {bySimplicity} from '@site/src/lib/recipe-viewer/preference';
import {stackKey} from '@site/src/lib/recipe-viewer/items';
import {quantity, yieldOf} from '@site/src/lib/recipe-viewer/recipeGraph';
import {StackIcon} from './parts';
import styles from './styles.module.css';

/** Equal slots of a recipe added up, such as the eight planks of a chest */
function ingredientsOf({inputs, catalysts}: Recipe) {
  const lines = new Map<string, {slot: Slot; amount: number; catalyst: boolean}>();
  for (const [slots, catalyst] of [
    [inputs, false],
    [catalysts, true],
  ] as const) {
    for (const slot of slots) {
      const id = JSON.stringify([catalyst, slot.tag, slot.options]);
      const line = lines.get(id);
      if (line) line.amount += slot.amount;
      else lines.set(id, {slot, amount: slot.amount, catalyst});
    }
  }
  return Array.from(lines);
}

function nameOf({tag, options}: Slot): string {
  if (tag) return `#${tag}`;
  const name = options[0].name ?? options[0].id ?? '?';
  return options.length > 1 ? `${name} or ${options.length - 1} others` : name;
}

/** Category, yield and ingredients of a recipe */
export function RecipeSummary({product, recipe}: {product: string; recipe: Recipe}): ReactNode {
  const categories = use(CategoriesContext);
  return (
    <span className={styles.tileColumn}>
      <span title={recipe.category} className={styles.tileLine}>
        <StackIcon icon={categories.get(recipe.category)?.icon} />
        <span>{recipeName(categories, recipe)}</span>
      </span>
      <span className={clsx(styles.small, styles.muted)}>
        {quantity(recipe.outputs.find((o) => stackKey(o) === product)!, yieldOf(recipe, product))} per run
      </span>
      {ingredientsOf(recipe).map(([id, {slot, amount, catalyst}]) => (
        <span key={id} className={clsx(styles.tileLine, styles.small)}>
          <StackIcon icon={slot.options[0].icon} />
          <span>
            {quantity(slot.options[0], amount)} {nameOf(slot)}
            {catalyst ? ' · not consumed' : null}
          </span>
        </span>
      ))}
    </span>
  );
}

/** A tile of a recipe: the kind of recipe on top, the ingredients on the left, the result on the right */
export function RecipeTile({recipe}: {recipe: Recipe}): ReactNode {
  const categories = use(CategoriesContext);
  return (
    <>
      <span title={recipe.category} className={styles.tileHead}>
        <StackIcon icon={categories.get(recipe.category)?.icon} />
        <span>{recipeName(categories, recipe)}</span>
      </span>
      <span className={styles.tileBody}>
        <span className={styles.tileColumn}>
          {ingredientsOf(recipe).map(([id, {slot, amount, catalyst}]) => (
            <span key={id} className={styles.tileLine}>
              <StackIcon icon={slot.options[0].icon} />
              <span>
                {quantity(slot.options[0], amount)} {nameOf(slot)}
                {catalyst ? <span className={styles.muted}> · not consumed</span> : null}
              </span>
            </span>
          ))}
        </span>
        <span aria-label="yields" role="img" className={styles.arrow}>
          →
        </span>
        <span className={styles.tileColumn}>
          {recipe.outputs.map((output, index) => (
            <span key={index} className={styles.tileLine}>
              <StackIcon icon={output.icon} />
              <span>
                {quantity(output, output.amount)} {output.name ?? output.id}
                {output.chance < 1 ? <span className={styles.muted}> · {+(output.chance * 100).toFixed(2)}%</span> : null}
              </span>
            </span>
          ))}
        </span>
      </span>
    </>
  );
}

type RecipeListProps = {
  /** The item made (`stackKey`) */
  product: string;
  recipes: readonly Recipe[];
  current: Recipe;
  rejected: Recipe | undefined;
  onChoose: (product: string, recipe: Recipe) => void;
};

/** All recipes of an item; exactly one of them is in the plan. */
export function RecipeList({product, recipes, current, rejected, onChoose}: RecipeListProps): ReactNode {
  return (
    <section className={styles.pad}>
      <h3 className={styles.sectionTitle}>Recipes ({recipes.length})</h3>
      <ul className={clsx(styles.list, styles.scrollList, styles.stack)}>
        {recipes.toSorted(bySimplicity).map((recipe, index) => (
          <li key={index}>
            <button
              type="button"
              aria-pressed={recipe === current}
              onClick={() => recipe !== current && onChoose(product, recipe)}
              className={styles.tile}>
              <RecipeTile recipe={recipe} />
              {recipe === rejected ? (
                <span role="alert" className={styles.alert}>
                  Not possible here: it would create a loop.
                </span>
              ) : null}
            </button>
          </li>
        ))}
      </ul>
    </section>
  );
}
