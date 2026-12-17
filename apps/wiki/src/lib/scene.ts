import type {BlockModel} from './blockModel';

/** A model of a block in a scene, turned like a block state variant (x and y in 90° steps). */
export type ScenePart = {model: number; x?: number; y?: number};

/** A 3D scene of blocks, as plugins/scenes.ts compiles it from a <GameScene> of a page. */
export type Scene = {
  /** The models the blocks use, each once */
  models: BlockModel[];
  blocks: {pos: [number, number, number]; parts: ScenePart[]}[];
  /** Text shown when the pointer is on a block */
  annotations: {pos: [number, number, number]; text: string}[];
  /** View direction in degrees; Minecraft's inventory view (225, 30) when not set */
  camera: {yaw?: number; pitch?: number};
};
