/** A Minecraft block model with its parents resolved, as plugins/models.ts writes it for the browser. */

export type ModelFace = {
  /** u1, v1, u2, v2 in 0 to 16 */
  uv?: [number, number, number, number];
  /** Texture URL (a #variable in the source files) */
  texture: string;
  rotation?: number;
};

export type ModelElement = {
  from: [number, number, number];
  to: [number, number, number];
  rotation?: {origin: [number, number, number]; axis: 'x' | 'y' | 'z'; angle: number; rescale?: boolean};
  faces: Record<string, ModelFace>;
};

export type BlockModel = {
  elements: ModelElement[];
  /** display.gui of the model: how it is turned and scaled in the inventory */
  gui?: {rotation?: number[]; translation?: number[]; scale?: number[]};
};
