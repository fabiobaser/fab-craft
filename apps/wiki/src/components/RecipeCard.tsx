import React, {type ReactNode} from 'react';
import Link from '@docusaurus/Link';
import clsx from 'clsx';
import {fallbackItemName, useModData} from '@site/src/lib/modData';
import type {Recipe, Stack} from '@site/src/lib/recipes';
import {useModelIcon} from '@site/src/lib/useModelIcon';
import styles from './RecipeCard.module.css';

/** A recipe: the block that makes it, its inputs (or crafting grid), an arrow, its outputs and its facts. */
export default function RecipeCard({recipe, current}: {recipe: Recipe; current?: string}): ReactNode {
  const {items} = useModData();
  const byPage = recipe.page ?? (recipe.by ? items[recipe.by]?.page : undefined);
  const label = <span>{recipe.label}</span>;
  return (
    <div className={styles.card}>
      <div className={styles.head}>
        {recipe.by ? <Icon id={recipe.by} /> : null}
        {!recipe.by && recipe.byIcon ? <img className={clsx(styles.headIcon, styles.flat)} src={recipe.byIcon} alt="" /> : null}
        {byPage ? <Link to={byPage}>{label}</Link> : label}
        {recipe.kind === 'shapeless' ? <span className={styles.note}>shapeless</span> : null}
      </div>
      <div className={styles.body}>
        {recipe.grid ? (
          <div className={styles.grid} style={{gridTemplateColumns: `repeat(${Math.max(...recipe.grid.map((r) => r.length))}, auto)`}}>
            {recipe.grid.flatMap((row, y) =>
              row.map((stack, x) => <Slot key={`${x},${y}`} stack={stack} current={current} />),
            )}
          </div>
        ) : (
          <div className={styles.stacks}>
            {recipe.inputs.map((stack, i) => (
              <Slot key={i} stack={stack} current={current} />
            ))}
          </div>
        )}
        <span className={styles.arrow} aria-label="makes">
          →
        </span>
        <div className={styles.stacks}>
          {recipe.outputs.map((stack, i) => (
            <Slot key={i} stack={stack} current={current} />
          ))}
        </div>
      </div>
      {recipe.info.length ? <div className={styles.info}>{recipe.info.join(' · ')}</div> : null}
    </div>
  );
}

function Icon({id}: {id: string}): ReactNode {
  const {items} = useModData();
  const model = useModelIcon(items[id]?.model);
  const url = model ?? items[id]?.icon;
  return url ? <img className={clsx(styles.headIcon, !model && styles.flat)} src={url} alt="" /> : null;
}

/** One slot: an item with count or chance, a tag, or a fluid as text */
function Slot({stack, current}: {stack: Stack | null; current?: string}): ReactNode {
  const {items} = useModData();
  const item = stack?.id ? items[stack.id] : undefined;
  const model = useModelIcon(item?.model);
  if (!stack) return <span className={styles.slot} />;
  if (!stack.id && !stack.tag) {
    return (
      <span className={styles.fluid}>
        {stack.amount ? <strong>{stack.amount}</strong> : null}
        {stack.text ? <span>{stack.text}</span> : null}
      </span>
    );
  }
  const name = stack.tag
    ? `Any item of #${stack.tag}`
    : (stack.text ?? (item?.name && item.name !== stack.id ? item.name : fallbackItemName(stack.id!)));
  const url = model ?? item?.icon;
  const target = item?.page ?? item?.described?.[0]?.permalink;
  const content = (
    <>
      {url ? (
        <img className={clsx(styles.slotIcon, !model && styles.flat)} src={url} alt={name} />
      ) : (
        <span className={styles.missing}>{stack.tag ? '#' : name.slice(0, 2)}</span>
      )}
      {stack.count ? <span className={styles.count}>{stack.count}</span> : null}
      {stack.chance !== undefined ? <span className={styles.chance}>{stack.chance} %</span> : null}
    </>
  );
  const title = [name, stack.tag ? undefined : stack.id].filter(Boolean).join('\n');
  return target && target !== current ? (
    <Link to={target} className={clsx(styles.slot, styles.filled)} title={title}>
      {content}
    </Link>
  ) : (
    <span className={clsx(styles.slot, styles.filled, stack.id === undefined && styles.tag)} title={title}>
      {content}
    </span>
  );
}
