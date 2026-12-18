import React, {type ReactNode} from 'react';
import clsx from 'clsx';
import Link from '@docusaurus/Link';
import {useModData} from '@site/src/lib/modData';
import type {Recipe} from '@site/src/lib/recipe-viewer/dump';
import {stackKey, type ItemLink} from '@site/src/lib/recipe-viewer/items';
import type {Choices, StackEdge, StackNode} from '@site/src/lib/recipe-viewer/recipeGraph';
import {RecipeList} from './RecipeList';
import {Entry, ItemLinkTo, StackIcon} from './parts';
import styles from './styles.module.css';

/**
 * The wiki page about an item: the first page that lists it under `items`. A recipe node's machine is the item with
 * the id of its recipe category, such as `fabcore:blast_furnace`.
 */
function useGuidePage(node: StackNode | undefined): string | undefined {
  const {items} = useModData();
  const id = node?.data.role === 'recipe' ? node.data.recipe?.category : node?.data.id;
  return id ? items[id]?.described?.[0]?.permalink : undefined;
}

const roleNames = {
  input: 'Raw material',
  intermediate: 'Intermediate',
  recipe: 'Recipe',
  output: 'Target',
  excess: 'Excess',
};

type InspectorProps = {
  node: StackNode | undefined;
  /** The item's own plan, if the node is an ingredient with a recipe */
  link: ItemLink | undefined;
  nodes: readonly StackNode[];
  edges: readonly StackEdge[];
  onSelect: (id: string | undefined) => void;
  /** Takes another item of the group into the plan */
  onChoose: (groupKey: string, optionKey: string) => void;
  onToggleInput: (key: string, isInput: boolean) => void;
  onChooseRecipe: (product: string, recipe: Recipe) => void;
  /** Default recipe (`Recipe.key`) per item */
  recipeDefaults: Choices;
  onToggleDefaultRecipe: (product: string, recipe: Recipe, isDefault: boolean) => void;
  /** Sets the wanted amount of the target */
  onChangeAmount: (amount: number) => void;
  /** The last recipe refused because it would close a loop */
  rejected: Recipe | undefined;
};

/** Details of the selected node, and the choices for it */
export function Inspector(props: InspectorProps): ReactNode {
  const {node, link, nodes, edges, onSelect, onChoose, onToggleInput, onChooseRecipe, recipeDefaults} = props;
  const guidePage = useGuidePage(node);
  /** The direct neighbours of the node on one side */
  const neighbours = (title: string, own: 'source' | 'target', other: 'source' | 'target') => {
    const list = edges.filter((edge) => edge[own] === node?.id);
    if (list.length === 0) return null;
    return (
      <section>
        <h3 className={styles.sectionTitle}>{title}</h3>
        {list.map((edge) => {
          const {id, data} = nodes.find((n) => n.id === edge[other])!;
          const detail = `${edge.data!.quantity} ${edge.data!.excess ? 'excess' : 'per run'}${edge.data!.catalyst ? ' · not consumed' : ''}`;
          return (
            <button key={edge.id} type="button" className={clsx(styles.button, styles.buttonFull)} onClick={() => onSelect(id)}>
              <Entry icon={data.icon} name={data.label} id={detail} />
            </button>
          );
        })}
      </section>
    );
  };

  if (!node) {
    return (
      <aside aria-label="Inspector" className={styles.inspector}>
        <p className={clsx(styles.pad, styles.muted, styles.small)} style={{paddingTop: '0.75rem'}}>
          Click a node to see details.
        </p>
      </aside>
    );
  }
  const {data} = node;
  return (
    <aside aria-label="Inspector" className={styles.inspector}>
      <header className={styles.inspectorHead}>
        {data.icon ? <StackIcon icon={data.icon} /> : null}
        <div style={{minWidth: 0, flex: 1}}>
          <h2>{data.label}</h2>
          <p className={clsx(styles.small, styles.muted)} style={{margin: 0, wordBreak: 'break-all'}}>
            {data.id}
          </p>
        </div>
        <button type="button" className={clsx(styles.button, styles.iconButton)} aria-label="Clear selection" onClick={() => onSelect(undefined)}>
          ✕
        </button>
      </header>
      <div className={styles.inspectorBody}>
        {link || guidePage ? (
          <div className={clsx(styles.pad, styles.actions)}>
            {link ? (
              <ItemLinkTo link={link} className={clsx(styles.button, styles.buttonFull, styles.buttonOutline)}>
                Plan this item
              </ItemLinkTo>
            ) : null}
            {guidePage ? (
              <Link to={guidePage} className={clsx(styles.button, styles.buttonFull, styles.buttonOutline)}>
                Show in Guide
              </Link>
            ) : null}
          </div>
        ) : null}
        <dl className={styles.facts}>
          <dt>Type</dt>
          <dd>{roleNames[data.usedAsInput ? 'intermediate' : data.role]}</dd>
          <dt>{data.role === 'recipe' ? 'Runs' : 'Amount'}</dt>
          <dd>
            {data.targetAmount === undefined ? (
              data.detail
            ) : (
              <label style={{display: 'flex', alignItems: 'center', gap: '0.25rem'}}>
                <input
                  key={node.id}
                  type="number"
                  min={1}
                  step={1}
                  aria-label="Target amount"
                  className={styles.amount}
                  defaultValue={data.targetAmount}
                  onChange={(event) => {
                    const amount = event.target.valueAsNumber;
                    if (Number.isSafeInteger(amount) && amount > 0) props.onChangeAmount(amount);
                  }}
                  onBlur={(event) => (event.target.value = String(data.targetAmount))}
                />
                {data.unit}
              </label>
            )}
          </dd>
        </dl>
        {data.role === 'recipe' ? (
          <div style={{padding: '0 0.25rem'}}>
            {neighbours('Ingredients', 'target', 'source')}
            {neighbours('Yields', 'source', 'target')}
          </div>
        ) : null}
        {data.alternatives && data.alternatives.length > 1 ? (
          <RecipeList
            product={data.product!}
            recipes={data.alternatives}
            current={data.recipe!}
            rejected={props.rejected}
            onChoose={onChooseRecipe}
          />
        ) : null}
        {data.groups?.map((group) => (
          <section key={group.key} className={styles.pad}>
            <h3 className={styles.sectionTitle}>
              {group.tag ? `Group #${group.tag}` : 'Group'} ({group.options.length})
            </h3>
            <ul className={clsx(styles.list, styles.scrollList)}>
              {group.options.map((option) => {
                const key = stackKey(option);
                return (
                  <li key={key}>
                    {/* Always exactly one item: it is deselected only by choosing another. */}
                    <label className={styles.check}>
                      <input type="checkbox" checked={key === node.id} onChange={(e) => e.target.checked && onChoose(group.key, key)} />
                      <Entry icon={option.icon} name={option.name ?? option.id ?? '?'} />
                    </label>
                  </li>
                );
              })}
            </ul>
          </section>
        ))}
        {data.components ? (
          <section className={styles.pad}>
            <h3 className={styles.sectionTitle}>Components</h3>
            <pre className={styles.components}>{JSON.stringify(data.components, null, 2)}</pre>
          </section>
        ) : null}
      </div>
      {data.alternatives && data.alternatives.length > 1 ? (
        <footer className={styles.inspectorFoot}>
          <label className={styles.check}>
            <input
              type="checkbox"
              checked={recipeDefaults.get(data.product!) === data.recipe!.key}
              onChange={(e) => props.onToggleDefaultRecipe(data.product!, data.recipe!, e.target.checked)}
            />
            Use as default recipe
          </label>
        </footer>
      ) : null}
      {data.role === 'intermediate' || data.usedAsInput ? (
        <footer className={styles.inspectorFoot}>
          <label className={styles.check}>
            <input type="checkbox" checked={!!data.usedAsInput} onChange={(e) => onToggleInput(node.id, e.target.checked)} />
            Use as input
          </label>
        </footer>
      ) : null}
    </aside>
  );
}
