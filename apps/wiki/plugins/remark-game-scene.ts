import {sceneKey} from './scenes';

type Node = {
  type: string;
  name?: string;
  attributes?: {type: string; name?: string; value?: unknown}[];
  children?: Node[];
  position?: {start: {offset?: number}; end: {offset?: number}};
};

/**
 * Replaces each <GameScene>…</GameScene> of a page by <GameScene scene="<key>" …/>: the scene was compiled from the same
 * source by plugins/scenes.ts, and the component loads it as scenes/<key>.json.
 */
export default function remarkGameScene() {
  return (tree: Node, file: {value: unknown}) => {
    const visit = (node: Node) => {
      if ((node.type === 'mdxJsxFlowElement' || node.type === 'mdxJsxTextElement') && node.name === 'GameScene') {
        const text = String(file.value).slice(node.position?.start.offset, node.position?.end.offset);
        node.attributes = [
          ...(node.attributes ?? []).filter((a) => a.type === 'mdxJsxAttribute' && a.name !== 'scene'),
          {type: 'mdxJsxAttribute', name: 'scene', value: sceneKey(text)},
        ];
        node.children = [];
        return;
      }
      node.children?.forEach(visit);
    };
    visit(tree);
  };
}
