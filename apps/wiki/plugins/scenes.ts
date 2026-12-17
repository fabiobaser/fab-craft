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
    const placed = blockModels(block, world);
    if (placed.length === 0) missing.add(block.state.id);
    const parts: ScenePart[] = placed.map((p) => ({model: indexOf(p.model), x: p.x || undefined, y: p.y || undefined}));
    sceneBlocks.push({pos: block.pos, id: block.state.id, parts});
  }
  if (missing.size) console.warn(`[mod-data] ${page}: no model for ${[...missing].join(', ')}`);
  return {models, blocks: sceneBlocks, annotations, camera};
}

/** The models of a block, with what its block entity draws: a Fab Crops plant, or a formed machine. */
function blockModels(block: SceneBlock, world: BlockWorld): PlacedModel[] {
  const facingY = {north: 0, east: 90, south: 180, west: 270}[block.state.properties.facing ?? 'north'] ?? 0;
  if (block.nbt?.managed?.isFormed) {
    const formed = world.formedModel(block.state.id);
    if (formed) return [{model: formed, y: facingY}];
  }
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
