import fs from 'node:fs';
import path from 'node:path';
import type {BlockModel, ModelElement, ModelFace} from '../src/lib/blockModel';

/** Finds the PNG of a texture id such as fabcore:block/fire_bricks. */
export type TextureFinder = (id: string) => string | undefined;

/** Copies a texture to the static folder and returns its URL. */
export type TexturePublisher = (id: string, file: string) => string;

const FACES = ['down', 'up', 'north', 'south', 'west', 'east'] as const;

function cube(faces: Record<(typeof FACES)[number], string>): ModelElement[] {
  const result: Record<string, ModelFace> = {};
  for (const face of FACES) result[face] = {uv: [0, 0, 16, 16], texture: faces[face]};
  return [{from: [0, 0, 0], to: [16, 16, 16], faces: result}];
}

/**
 * The block models of Minecraft that mods use as parents, as geometry: a full cube whose faces use the texture
 * variables of each model. Minecraft's own files are not part of the mods, so they are described here.
 */
const VANILLA_PARENTS: Record<string, () => ModelElement[]> = {
  'block/cube_all': () => cube({down: '#all', up: '#all', north: '#all', south: '#all', west: '#all', east: '#all'}),
  'block/cube': () =>
    cube({down: '#down', up: '#up', north: '#north', south: '#south', west: '#west', east: '#east'}),
  'block/cube_column': () =>
    cube({down: '#end', up: '#end', north: '#side', south: '#side', west: '#side', east: '#side'}),
  'block/cube_bottom_top': () =>
    cube({down: '#bottom', up: '#top', north: '#side', south: '#side', west: '#side', east: '#side'}),
  'block/orientable': () =>
    cube({down: '#top', up: '#top', north: '#front', south: '#side', west: '#side', east: '#side'}),
  'block/orientable_with_bottom': () =>
    cube({down: '#bottom', up: '#top', north: '#front', south: '#side', west: '#side', east: '#side'}),
};

/** Parents that end the chain: blocks with no geometry of their own, and flat items. */
const VANILLA_BLOCK = new Set(['block/block', 'block/thin_block']);

function normalize(id: string): string {
  return id.startsWith('minecraft:') ? id.slice('minecraft:'.length) : id.includes(':') ? id : id;
}

/**
 * Resolves a model with its parents into elements and texture URLs, for the 3D icon in the browser. Returns undefined
 * for flat items (item/generated) and for models whose textures are not in the mods, such as Minecraft's own.
 */
export function resolveBlockModel(
  model: any,
  readModel: (id: string) => any,
  findTexture: TextureFinder,
  publish: TexturePublisher,
): BlockModel | undefined {
  const textures: Record<string, string> = {};
  let elements: ModelElement[] | undefined;
  let gui: BlockModel['gui'];
  let isBlock = false;
  for (let depth = 0; model && depth < 10; depth++) {
    for (const [key, value] of Object.entries<string>(model.textures ?? {})) textures[key] ??= value;
    elements ??= model.elements;
    gui ??= model.display?.gui;
    const parent: string | undefined = model.parent && normalize(model.parent);
    if (!parent) break;
    if (parent === 'item/generated' || parent === 'item/handheld' || parent === 'builtin/generated') return undefined;
    if (VANILLA_PARENTS[parent]) {
      elements ??= VANILLA_PARENTS[parent]();
      isBlock = true;
      break;
    }
    if (VANILLA_BLOCK.has(parent)) {
      isBlock = true;
      break;
    }
    model = readModel(parent);
  }
  if (!elements || elements.length === 0) return undefined;

  const resolveVariable = (ref: string): string | undefined => {
    let value: string | undefined = ref;
    for (let i = 0; value?.startsWith('#') && i < 10; i++) value = textures[value.slice(1)];
    return value && !value.startsWith('#') ? value : undefined;
  };

  const urls: Record<string, string> = {};
  const outElements: ModelElement[] = [];
  for (const element of elements) {
    const faces: Record<string, ModelFace> = {};
    for (const [name, face] of Object.entries<ModelFace & {tintindex?: number}>(element.faces ?? {})) {
      const id = resolveVariable(face.texture);
      if (!id) return undefined;
      if (!urls[id]) {
        const file = findTexture(id);
        if (!file) return undefined;
        urls[id] = publish(id, file);
      }
      faces[name] = {uv: face.uv, texture: urls[id], rotation: face.rotation, tint: face.tintindex !== undefined || undefined};
    }
    outElements.push({from: element.from, to: element.to, rotation: element.rotation, shade: element.shade, faces});
  }
  return {elements: outElements, gui: gui ?? (isBlock || elements ? DEFAULT_BLOCK_GUI : undefined)};
}

/** The inventory view of block/block in Minecraft. */
export const DEFAULT_BLOCK_GUI = {rotation: [30, 225, 0], translation: [0, 0, 0], scale: [0.625, 0.625, 0.625]};

/** Reads a model file by id from the mods' assets; undefined for Minecraft's own models. */
export function modelReader(assetDirs: string[]) {
  return (id: string): any => {
    const i = id.indexOf(':');
    const [ns, p] = i < 0 ? ['minecraft', id] : [id.slice(0, i), id.slice(i + 1)];
    for (const assets of assetDirs) {
      const file = path.join(assets, ns, 'models', `${p}.json`);
      if (fs.existsSync(file)) return JSON.parse(fs.readFileSync(file, 'utf8'));
    }
    return undefined;
  };
}
