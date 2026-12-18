import crypto from 'node:crypto';
import fs from 'node:fs';
import path from 'node:path';
import type {BlockModel} from '../src/lib/blockModel';
import type {Scene, ScenePart} from '../src/lib/scene';
import {parseBlockState, type BlockState, type BlockWorld, type PlacedModel} from './blocks';
import {parseSnbt} from './snbt';

/** The id of a <GameScene> block: a hash of its source. The remark plugin computes the same from the page. */
export function sceneKey(source: string): string {
  return crypto.createHash('sha1').update(source.replace(/\r\n/g, '\n')).digest('hex').slice(0, 16);
}

const SCENE = /<GameScene\b[\s\S]*?<\/GameScene>/g;

/**
 * Finds every <GameScene> in the pages, compiles it and writes it to scenes/<key>.json in the static folder. Returns the
 * ids of the blocks in them, which need a name and an icon.
 */
export function compileScenes(docsDir: string, world: BlockWorld, staticDir: string): Set<string> {
  const outDir = path.join(staticDir, 'scenes');
  fs.mkdirSync(outDir, {recursive: true});
  const ids = new Set<string>();
  for (const file of walk(docsDir)) {
    const text = fs.readFileSync(file, 'utf8').replace(/\r\n/g, '\n');
    for (const match of text.matchAll(SCENE)) {
      const scene = compileScene(match[0], path.dirname(file), world, path.relative(docsDir, file));
      fs.writeFileSync(path.join(outDir, `${sceneKey(match[0])}.json`), JSON.stringify(scene));
      for (const block of scene.blocks) ids.add(block.id);
    }
  }
  return ids;
}

function walk(dir: string): string[] {
  if (!fs.existsSync(dir)) return [];
  return fs.readdirSync(dir, {withFileTypes: true}).flatMap((entry) => {
    const full = path.join(dir, entry.name);
    if (entry.isDirectory()) return walk(full);
    return /\.mdx?$/.test(entry.name) ? [full] : [];
  });
}

type Tag = {name: string; attributes: Record<string, string>; text: string};

/** The child tags of a scene: <ImportStructure/>, <Block/>, <BlockAnnotation>…</BlockAnnotation>, <IsometricCamera/>. */
function childTags(source: string): Tag[] {
  const inner = source.replace(/^<GameScene\b[^>]*>/, '').replace(/<\/GameScene>$/, '');
  const tags: Tag[] = [];
  const pattern = /<([A-Za-z]+)\b([^>]*?)(?:\/>|>([\s\S]*?)<\/\1>)/g;
  for (const match of inner.matchAll(pattern)) {
    const attributes: Record<string, string> = {};
    for (const attr of match[2].matchAll(/([A-Za-z_:][\w:.-]*)\s*=\s*(?:"([^"]*)"|'([^']*)'|\{([^}]*)\})/g)) {
      attributes[attr[1]] = attr[2] ?? attr[3] ?? attr[4];
    }
    tags.push({name: match[1], attributes, text: (match[3] ?? '').replace(/\s+/g, ' ').trim()});
  }
  return tags;
}

type SceneBlock = {pos: [number, number, number]; state: BlockState; nbt?: any};

function compileScene(source: string, dir: string, world: BlockWorld, page: string): Scene {
  const blocks = new Map<string, SceneBlock>();
  const annotations: Scene['annotations'] = [];
  const camera: Scene['camera'] = {};
  const num = (v: string | undefined) => (v === undefined ? 0 : Number(v));

  for (const tag of childTags(source)) {
    if (tag.name === 'ImportStructure') {
      const file = path.resolve(dir, tag.attributes.src);
      if (!fs.existsSync(file)) throw new Error(`${page}: structure ${tag.attributes.src} not found`);
      for (const block of readStructure(fs.readFileSync(file, 'utf8'))) blocks.set(block.pos.join(','), block);
    } else if (tag.name === 'Block') {
      const pos: [number, number, number] = [num(tag.attributes.x), num(tag.attributes.y), num(tag.attributes.z)];
      const state = parseBlockState(tag.attributes.id);
      for (const pair of (tag.attributes.state ?? '').split(',').filter(Boolean)) {
        const [k, v] = pair.split('=');
        state.properties[k.trim()] = v.trim();
      }
      blocks.set(pos.join(','), {pos, state});
    } else if (tag.name === 'BlockAnnotation') {
      annotations.push({pos: [num(tag.attributes.x), num(tag.attributes.y), num(tag.attributes.z)], text: tag.text});
    } else if (tag.name === 'IsometricCamera') {
      camera.yaw = num(tag.attributes.yaw);
      camera.pitch = num(tag.attributes.pitch);
    }
  }

  const models: BlockModel[] = [];
  const modelIndex = new Map<string, number>();
  const indexOf = (model: BlockModel) => {
    const key = JSON.stringify(model);
    let i = modelIndex.get(key);
    if (i === undefined) {
      i = models.length;
      models.push(model);
      modelIndex.set(key, i);
    }
    return i;
  };
  const missing = new Set<string>();
  const sceneBlocks: Scene['blocks'] = [];
  for (const block of blocks.values()) {
    if (block.state.id === 'minecraft:air' || block.state.id === 'minecraft:structure_void') continue;
    const placed = blockModels(block, world, blocks);
    if (placed.length === 0) missing.add(block.state.id);
    const parts: ScenePart[] = placed.map((p) => ({model: indexOf(p.model), x: p.x || undefined, y: p.y || undefined}));
    sceneBlocks.push({pos: block.pos, id: block.state.id, parts});
  }
  if (missing.size) console.warn(`[mod-data] ${page}: no model for ${[...missing].join(', ')}`);
  return {models, blocks: sceneBlocks, annotations, camera};
}

/** The models of a block, with what its block entity draws (a Fab Crops plant), and connected casings. */
function blockModels(block: SceneBlock, world: BlockWorld, blocks: Map<string, SceneBlock>): PlacedModel[] {
  const connected = world.connectedCasingTextures(block.state);
  if (connected) return [{model: connectedCasing(block, connected, blocks)}];
  const placed = world.stateModels(block.state);
  const crop = block.nbt?.plant?.crop;
  if (crop) {
    const plant = world.ripePlant(crop, Number(block.nbt.plant.progress ?? 1));
    if (plant) placed.push(...world.stateModels(plant));
  }
  return placed;
}

/** The blocks of a GuideME structure file (SNBT), with their block entity data. */
function readStructure(text: string): SceneBlock[] {
  const structure = parseSnbt(text);
  const palette: string[] = structure.palette ?? [];
  return (structure.data ?? structure.blocks ?? []).map((entry: any) => {
    const raw = typeof entry.state === 'number' ? palette[entry.state] : entry.state;
    return {pos: entry.pos as [number, number, number], state: parseBlockState(raw), nbt: entry.nbt};
  });
}

type Vec = [number, number, number];
const DIRECTIONS: Record<string, Vec> = {
  down: [0, -1, 0],
  up: [0, 1, 0],
  north: [0, 0, -1],
  south: [0, 0, 1],
  west: [-1, 0, 0],
  east: [1, 0, 0],
};
/** The direction to the right and downwards on a face's texture, as vanilla maps a cube's faces */
const RIGHT: Record<string, string> = {north: 'west', south: 'east', up: 'east', down: 'east', west: 'south', east: 'north'};
const DOWN: Record<string, string> = {up: 'south', down: 'north', north: 'down', south: 'down', west: 'down', east: 'down'};

/**
 * A formed connected casing as Fab Core's ConnectedCasingModel draws it: each face in four quarters, each quarter
 * from one of the textures 0, h, v, i, c, chosen by whether the neighbours on that corner's two sides and the diagonal
 * one are the same casing, also formed.
 */
function connectedCasing(block: SceneBlock, textures: string[], blocks: Map<string, SceneBlock>): BlockModel {
  const connects = (offset: Vec) => {
    const other = blocks.get(block.pos.map((v, i) => v + offset[i]).join(','));
    return other?.state.id === block.state.id && other.state.properties.formed === 'true';
  };
  const add = (a: Vec, b: Vec): Vec => [a[0] + b[0], a[1] + b[1], a[2] + b[2]];
  const neg = (a: Vec): Vec => [-a[0], -a[1], -a[2]];
  const elements: BlockModel['elements'] = [];
  for (const face of Object.keys(DIRECTIONS)) {
    const right = DIRECTIONS[RIGHT[face]];
    const down = DIRECTIONS[DOWN[face]];
    for (let quarter = 0; quarter < 4; quarter++) {
      const side = quarter & 1 ? right : neg(right);
      const upDown = quarter & 2 ? down : neg(down);
      const h = connects(side);
      const v = connects(upDown);
      const d = connects(add(side, upDown));
      const variant = h && v ? (d ? 4 : 3) : h ? 1 : v ? 2 : 0;
      const u0 = (quarter & 1) * 8;
      const v0 = (quarter & 2) * 4;
      const [u1, v1] = [u0 + 8, v0 + 8];
      let [x0, x1, y0, y1, z0, z1] = [0, 16, 0, 16, 0, 16];
      if (face === 'north') [x0, x1, y0, y1] = [16 - u1, 16 - u0, 16 - v1, 16 - v0];
      else if (face === 'south') [x0, x1, y0, y1] = [u0, u1, 16 - v1, 16 - v0];
      else if (face === 'west') [z0, z1, y0, y1] = [u0, u1, 16 - v1, 16 - v0];
      else if (face === 'east') [z0, z1, y0, y1] = [16 - u1, 16 - u0, 16 - v1, 16 - v0];
      else if (face === 'up') [x0, x1, z0, z1] = [u0, u1, v0, v1];
      else [x0, x1, z0, z1] = [u0, u1, 16 - v1, 16 - v0];
      // Flat elements on the cube's face, so that the faces of one quarter do not cover each other
      if (face === 'north') z1 = 0;
      if (face === 'south') z0 = 16;
      if (face === 'west') x1 = 0;
      if (face === 'east') x0 = 16;
      if (face === 'down') y1 = 0;
      if (face === 'up') y0 = 16;
      elements.push({from: [x0, y0, z0], to: [x1, y1, z1], faces: {[face]: {uv: [u0, v0, u1, v1], texture: textures[variant]}}});
    }
  }
  return {elements};
}
