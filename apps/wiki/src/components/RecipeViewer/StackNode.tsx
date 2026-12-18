import React, {type ReactNode} from 'react';
import clsx from 'clsx';
import {Handle, Position, type NodeProps} from '@xyflow/react';
import type {StackNode as StackNodeType} from '@site/src/lib/recipe-viewer/recipeGraph';
import {StackIcon} from './parts';
import styles from './styles.module.css';

/** A node of the plan: an item with its amount, or a recipe with its runs */
export function StackNode({data}: NodeProps<StackNodeType>): ReactNode {
  const isSource = data.role === 'input';
  const marked = data.role === 'intermediate' || data.role === 'output';
  const otherRecipes = (data.alternatives?.length ?? 1) - 1;
  const groups = (marked && data.groups) || [];
  return (
    <div title={data.id} className={clsx(styles.node, styles[`node_${data.role}`], data.usedAsInput && styles.nodeDashed)}>
      {data.groups?.length ? (
        <span className={styles.groupBadge} aria-label="Item group">
          ≡
        </span>
      ) : null}
      {!isSource ? <Handle type="target" position={Position.Left} /> : null}
      {data.role !== 'recipe' || data.icon ? <StackIcon icon={data.icon} /> : null}
      <div style={{minWidth: 0}}>
        <div className={clsx(styles.truncate, styles.nodeLabel)}>{data.label}</div>
        <div className={clsx(styles.truncate, styles.small, styles.muted)}>{data.shortDetail ?? data.detail}</div>
        {otherRecipes > 0 ? (
          <div className={clsx(styles.truncate, styles.nodeHint)}>
            +{otherRecipes} alternative {otherRecipes === 1 ? 'recipe' : 'recipes'}
          </div>
        ) : null}
        {groups.length > 0 ? (
          <div className={clsx(styles.truncate, styles.nodeHint)}>
            {groups.length > 1
              ? `In ${groups.length} groups`
              : groups[0].tag
                ? `Any #${groups[0].tag}`
                : `or ${groups[0].options.length - 1} other items`}
          </div>
        ) : null}
      </div>
      {data.role !== 'output' && data.role !== 'excess' ? <Handle type="source" position={Position.Right} /> : null}
    </div>
  );
}
