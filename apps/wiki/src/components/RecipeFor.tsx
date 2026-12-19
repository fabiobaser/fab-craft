import React, {type ReactNode} from 'react';
import {useModData} from '@site/src/lib/modData';
import {madeBy} from '@site/src/lib/recipes';
import RecipeCard from './RecipeCard';

/**
 * The crafting recipes that make an item, like GuideME's `<RecipeFor>`: `<RecipeFor id="fabcore:clay_kiln" />`.
 * Machine recipes, harvests and crossbreeding are left out; the item page shows those.
 */
export default function RecipeFor({id}: {id: string}): ReactNode {
  const {recipes} = useModData();
  const crafting = madeBy(recipes, id).filter((r) => r.kind === 'shaped' || r.kind === 'shapeless');
  if (!crafting.length) return <p>No crafting recipe for <code>{id}</code>.</p>;
  return (
    <>
      {crafting.map((recipe, i) => (
        <RecipeCard key={recipe.id ?? i} recipe={recipe} />
      ))}
    </>
  );
}
