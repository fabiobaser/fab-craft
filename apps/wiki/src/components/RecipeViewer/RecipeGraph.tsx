import React, {use, useState, type CSSProperties, type ReactNode} from 'react';
import clsx from 'clsx';
import {Background, Controls, ReactFlow, useEdgesState, useNodesState} from '@xyflow/react';
import type {Recipe} from '@site/src/lib/recipe-viewer/dump';
import {useGroupDefaults, useInputs, useRecipeDefaults} from '@site/src/lib/recipe-viewer/usePreferences';
import {CategoriesContext} from '@site/src/lib/recipe-viewer/categories';
import {buildRecipeGraph, lineage, type PlanOptions} from '@site/src/lib/recipe-viewer/recipeGraph';
import type {Item} from '@site/src/lib/recipe-viewer/items';
import {Calculation} from './Calculation';
import {Inspector} from './Inspector';
import {StackNode} from './StackNode';
import styles from './styles.module.css';

const nodeTypes = {stack: StackNode};

/** The plan of an item. Mount it anew (`key`) for another item, so that positions and zoom start over. */
export function RecipeGraph({item, items, theme}: {item: Item; items: ReadonlyMap<string, Item>; theme: 'light' | 'dark'}): ReactNode {
  const {inputs, setInput} = useInputs();
  const {defaults} = useGroupDefaults();
  const {defaults: recipeDefaults, setDefault: setRecipeDefault} = useRecipeDefaults();
  const categories = use(CategoriesContext);
  const [initial] = useState(() => buildRecipeGraph(item, items, {categories, defaults, recipeDefaults, inputs}));
  const [nodes, setNodes, onNodesChange] = useNodesState(initial.nodes);
  const [edges, setEdges, onEdgesChange] = useEdgesState(initial.edges);

  const [view, setView] = useState<'chart' | 'calculation'>('chart');
  const [amount, setAmount] = useState<number>();
  const [choices, setChoices] = useState<NonNullable<PlanOptions['choices']>>(new Map());
  const [recipes, setRecipes] = useState<NonNullable<PlanOptions['recipes']>>(new Map());
  /** The last recipe refused because it would close a loop */
  const [rejected, setRejected] = useState<Recipe>();

  const selected = nodes.find((node) => node.selected);
  // With a selection, everything but its ingredients and products is dimmed.
  const related = selected && lineage(selected.id, edges);
  const dimmed = <T extends {style?: CSSProperties}>(element: T): T => ({...element, style: {...element.style, opacity: 0.2}});
  const select = (id: string | undefined) => setNodes((current) => current.map((node) => ({...node, selected: node.id === id})));
  const options = (extra: PlanOptions): PlanOptions => ({categories, defaults, recipeDefaults, choices, inputs, recipes, amount, ...extra});

  /** Shows a newly built plan and selects the node in it */
  const show = (graph: ReturnType<typeof buildRecipeGraph>, selectedId: string | undefined) => {
    setNodes(graph.nodes.map((node) => ({...node, selected: node.id === selectedId})));
    setEdges(graph.edges);
  };

  /** Builds the plan with the newly chosen item of the group; the selection moves to its node. */
  const choose = (groupKey: string, optionKey: string) => {
    const next = new Map(choices).set(groupKey, optionKey);
    const graph = buildRecipeGraph(item, items, options({choices: next}));
    // An item that would close a loop is not taken; then everything stays as it is.
    if (!graph.nodes.some((node) => node.id === optionKey)) return;
    setChoices(next);
    show(graph, optionKey);
  };

  const chooseRecipe = (product: string, recipe: Recipe) => {
    const next = new Map(recipes).set(product, recipe);
    const graph = buildRecipeGraph(item, items, options({recipes: next}));
    const applied = graph.nodes.find((node) => node.data.product === product && node.data.recipe === recipe);
    setRejected(applied ? undefined : recipe);
    if (!applied) return;
    setRecipes(next);
    show(graph, applied.id);
  };

  const toggleDefaultRecipe = (product: string, recipe: Recipe, isDefault: boolean) => {
    // Kept as a choice, so that the plan does not change the recipe when the default is removed.
    setRecipes(new Map(recipes).set(product, recipe));
    setRecipeDefault(product, isDefault ? recipe.key : undefined);
  };

  const toggleInput = (key: string, isInput: boolean) =>
    show(buildRecipeGraph(item, items, options({inputs: setInput(key, isInput)})), key);

  const changeAmount = (next: number) => {
    setAmount(next);
    show(buildRecipeGraph(item, items, options({amount: next})), selected?.id);
  };

  return (
    <>
      <div className={styles.main}>
        {/* The graph stays mounted, so that zoom and view survive a change of tab. */}
        <div className={styles.fill} inert={view !== 'chart'}>
          <ReactFlow
            nodes={related ? nodes.map((node) => (related.has(node.id) ? node : dimmed(node))) : nodes}
            edges={related ? edges.map((edge) => (related.has(edge.source) && related.has(edge.target) ? edge : dimmed(edge))) : edges}
            onNodesChange={onNodesChange}
            onEdgesChange={onEdgesChange}
            nodeTypes={nodeTypes}
            nodesConnectable={false}
            deleteKeyCode={null}
            selectionKeyCode={null}
            multiSelectionKeyCode={null}
            forceColorMode={theme}
            fitView
            fitViewOptions={{maxZoom: 1, padding: '10%'}}
            minZoom={0.05}
            proOptions={{hideAttribution: true}}>
            <Background />
            <Controls showInteractive={false} />
          </ReactFlow>
        </div>
        {view === 'calculation' ? (
          <div className={styles.calculationView}>
            <Calculation nodes={nodes} edges={edges} onSelect={select} />
          </div>
        ) : null}
        <div role="tablist" aria-label="View" className={clsx(styles.tabs, styles.viewTabs)}>
          {(['chart', 'calculation'] as const).map((tab) => (
            <button key={tab} type="button" role="tab" aria-selected={view === tab} aria-pressed={view === tab} className={styles.button} onClick={() => setView(tab)}>
              {tab === 'chart' ? 'Chart' : 'Calculation'}
            </button>
          ))}
        </div>
      </div>
      <Inspector
        node={selected}
        link={selected && selected.id !== item.key ? items.get(selected.id)?.link : undefined}
        nodes={nodes}
        edges={edges}
        onSelect={select}
        onChoose={choose}
        onChooseRecipe={chooseRecipe}
        recipeDefaults={recipeDefaults}
        onToggleDefaultRecipe={toggleDefaultRecipe}
        rejected={rejected}
        onChangeAmount={changeAmount}
        onToggleInput={toggleInput}
      />
    </>
  );
}
