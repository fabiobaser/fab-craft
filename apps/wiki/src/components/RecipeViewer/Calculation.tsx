import React, {type ReactNode} from 'react';
import clsx from 'clsx';
import type {StackEdge, StackNode} from '@site/src/lib/recipe-viewer/recipeGraph';
import {Entry, StackIcon} from './parts';
import styles from './styles.module.css';

type Tile = {
  /** The node a click selects */
  id: string;
  label: string;
  icon: string | null | undefined;
  detail: string;
  selected: boolean | undefined;
};

const byLabel = (a: Tile, b: Tile) => a.label.localeCompare(b.label);

/** One tile per recipe category (machine, crafting table …) with all its runs */
function machinesOf(nodes: readonly StackNode[]): Tile[] {
  const machines = new Map<string, Tile & {runs: number}>();
  for (const {id, data, selected} of nodes) {
    if (!data.recipe) continue;
    const before = machines.get(data.recipe.category);
    const runs = (before?.runs ?? 0) + data.runs!;
    machines.set(data.recipe.category, {
      id: before?.id ?? id,
      label: data.label,
      icon: data.icon,
      runs,
      detail: `${runs}× run`,
      selected: before?.selected || selected,
    });
  }
  return Array.from(machines.values());
}

/** What the wanted amount of the target needs: machines, tools and the leaves of the plan */
export function Calculation({nodes, edges, onSelect}: {nodes: readonly StackNode[]; edges: readonly StackEdge[]; onSelect: (id: string) => void}): ReactNode {
  /** Items that are only catalysts: needed, but not used up */
  const isTool = ({id}: StackNode) => {
    const uses = edges.filter((edge) => edge.source === id);
    return uses.length > 0 && uses.every((edge) => edge.data!.catalyst);
  };
  const tile = ({id, data, selected}: StackNode): Tile => ({id, label: data.label, icon: data.icon, detail: data.detail, selected});
  const consumed = nodes.filter((node) => node.data.role === 'input' && !isTool(node));
  const machines = machinesOf(nodes).sort(byLabel);
  const sections = [
    {title: 'Tools (not consumed)', list: nodes.filter(isTool).map(tile).sort(byLabel)},
    {title: 'Raw materials', list: consumed.filter((node) => !node.data.usedAsInput).map(tile).sort(byLabel)},
    {title: 'Inputs', list: consumed.filter((node) => node.data.usedAsInput).map(tile).sort(byLabel)},
  ].filter(({list}) => list.length > 0);

  if (machines.length === 0 && sections.length === 0) {
    return <p className={styles.muted} style={{textAlign: 'center'}}>Nothing is needed for this item.</p>;
  }
  return (
    <div className={styles.calculation}>
      {machines.length > 0 ? (
        <section className={styles.machines}>
          <h3 className={styles.sectionTitle}>Machines</h3>
          <ul className={styles.list}>
            {machines.map(({id, label, icon, detail, selected}) => (
              <li key={id}>
                <button type="button" className={clsx(styles.button, styles.buttonFull, selected && styles.buttonActive)} onClick={() => onSelect(id)}>
                  <Entry icon={icon} name={label} id={detail} />
                </button>
              </li>
            ))}
          </ul>
        </section>
      ) : null}
      <div style={{flex: 1, minWidth: 0}}>
        {sections.map(({title, list}) => (
          <section key={title}>
            <h3 className={styles.sectionTitle}>{title}</h3>
            <ul className={styles.tiles}>
              {list.map(({id, label, icon, detail, selected}) => (
                <li key={id}>
                  <button
                    type="button"
                    className={clsx(styles.button, styles.calcTile, selected && styles.buttonActive)}
                    onClick={() => onSelect(id)}>
                    <StackIcon icon={icon} />
                    <span>{label}</span>
                    <span className={clsx(styles.muted, styles.tabular)}>{detail}</span>
                  </button>
                </li>
              ))}
            </ul>
          </section>
        ))}
      </div>
    </div>
  );
}
