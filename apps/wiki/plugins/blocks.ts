import fs from 'node:fs';
import path from 'node:path';
import type {BlockModel, ModelElement, ModelFace} from '../src/lib/blockModel';
import {modelReader, resolveBlockModel} from './models';

export type ModDirs = {
  /** mods/<folder> */
  dir: string;
  /** mod_id from gradle.properties */
  modId: string;
};

/** A block state as GuideME writes it: fabcrops:crop_sticks{crossed:true} */
export type BlockState = {id: string; properties: Record<string, string>};

/** One model of a block in a scene, turned like a block state variant (x and y in 90° steps). */
export type PlacedModel = {model: BlockModel; x?: number; y?: number};

/**
 * Everything the wiki knows about blocks: models and textures of the mods and of Minecraft, block states, the plants
 * of Fab Crops and the formed models of the Multiblocked2 machines. Textures it uses are copied to the static folder.
 */
export class BlockWorld {
  readonly assetDirs: string[];
  private readonly mbd2Dirs: {dir: string; modId: string}[];
  private readonly readModel: (id: string) => any;
  private readonly published = new Map<string, string>();
  private readonly crops = new Map<string, string>();

  constructor(
    mods: ModDirs[],
    vanilla: string | undefined,
    private readonly staticDir: string,
    private readonly baseUrl: string,
  ) {
    this.assetDirs = [...mods.map((m) => path.join(m.dir, 'src/main/resources/assets')), ...(vanilla ? [vanilla] : [])];
    this.mbd2Dirs = mods.map((m) => ({dir: path.join(m.dir, 'src/main/mbd2'), modId: m.modId}));
    this.readModel = modelReader(this.assetDirs);
    for (const mod of mods) this.readCrops(path.join(mod.dir, 'src/main/resources/data'));
  }

  /** Removes what an earlier run published. */
  clean() {
    for (const dir of ['models', 'img/textures', 'scenes']) {
      fs.rmSync(path.join(this.staticDir, dir), {recursive: true, force: true});
    }
    this.published.clear();
  }

  findTexture = (id: string): string | undefined => {
    const [ns, p] = splitId(id);
    for (const assets of this.assetDirs) {
      const file = path.join(assets, ns, 'textures', `${p}.png`);
      if (fs.existsSync(file)) return file;
    }
    // Multiblock textures stay in the machine's folder until the Gradle build moves them.
    const multiblock = p.match(/^block\/multiblock\/([^/]+)\/(.+)$/);
    if (multiblock) {
      for (const {dir} of this.mbd2Dirs) {
        const file = path.join(dir, multiblock[1], `${multiblock[2]}.png`);
        if (fs.existsSync(file)) return file;
      }
    }
    return undefined;
  };

  publish = (id: string, file: string): string => {
    let url = this.published.get(id);
    if (!url) {
      const [ns, p] = splitId(id);
      const target = path.join(this.staticDir, 'img/textures', ns, `${p}.png`);
      fs.mkdirSync(path.dirname(target), {recursive: true});
      fs.copyFileSync(file, target);
      url = `${this.baseUrl}img/textures/${ns}/${p}.png`;
      this.published.set(id, url);
    }
    return url;
  };

  /** Publishes PNG bytes (a texture embedded in a Blockbench file) under a name. */
  publishBytes(name: string, bytes: Buffer): string {
    const target = path.join(this.staticDir, 'img/textures', `${name}.png`);
    fs.mkdirSync(path.dirname(target), {recursive: true});
    fs.writeFileSync(target, bytes);
    return `${this.baseUrl}img/textures/${name}.png`;
  }

  /** A model file (with its parents) as geometry, or undefined for flat items and missing textures. */
  model(json: any): BlockModel | undefined {
    return resolveBlockModel(json, this.readModel, this.findTexture, this.publish);
  }

  modelById(id: string): BlockModel | undefined {
    const json = this.readModel(id);
    return json ? this.model(json) : undefined;
  }

  /** The model of an item: its item model, or for a multiblock controller the controller model. */
  itemModel(id: string): BlockModel | undefined {
    const [ns, p] = splitId(id);
    const json = this.readModel(`${ns}:item/${p}`);
    if (json) return this.model(json);
    const controller = this.controllerFile(id);
    return controller ? this.model(JSON.parse(fs.readFileSync(controller, 'utf8'))) : undefined;
  }

  /** All items with a model in the mods' assets and all multiblock controllers. */
  modItemIds(modAssets: string[]): string[] {
    const ids: string[] = [];
    for (const assets of modAssets) {
      if (!fs.existsSync(assets)) continue;
      for (const ns of fs.readdirSync(assets)) {
        const dir = path.join(assets, ns, 'models/item');
        if (!fs.existsSync(dir)) continue;
        for (const file of fs.readdirSync(dir)) if (file.endsWith('.json')) ids.push(`${ns}:${file.slice(0, -5)}`);
      }
    }
    for (const {dir, modId} of this.mbd2Dirs) {
      if (!fs.existsSync(dir)) continue;
      for (const name of fs.readdirSync(dir)) {
        if (fs.existsSync(path.join(dir, name, `${name}_controller.json`))) ids.push(`${modId}:${name}`);
      }
    }
    return ids;
  }

  /** The flat texture of an item (layer0) or a side of its block, for icons without a 3D model. */
  flatTexture(id: string): string | undefined {
    const [ns, p] = splitId(id);
    let model = this.readModel(`${ns}:item/${p}`);
    const textures: Record<string, string> = {};
    for (let depth = 0; model && depth < 10; depth++) {
      for (const [key, value] of Object.entries<string>(model.textures ?? {})) textures[key] ??= value;
      if (!model.parent) break;
      model = this.readModel(model.parent);
    }
    for (const key of ['layer0', 'all', 'side', 'front', 'end', 'top', 'particle', ...Object.keys(textures)]) {
      let value = textures[key];
      for (let i = 0; value?.startsWith('#') && i < 10; i++) value = textures[value.slice(1)];
      if (!value || value.startsWith('#')) continue;
      const file = this.findTexture(value);
      if (file) return this.publish(value, file);
    }
    return undefined;
  }

  /** The models a block state shows, from the block state file (variants or multipart). */
  stateModels(state: BlockState): PlacedModel[] {
    const [ns, p] = splitId(state.id);
    let json: any;
    for (const assets of this.assetDirs) {
      const file = path.join(assets, ns, 'blockstates', `${p}.json`);
      if (fs.existsSync(file)) {
        json = JSON.parse(fs.readFileSync(file, 'utf8'));
        break;
      }
    }
    if (!json) {
      // Multiblock controllers have no block state file in the sources: their model is the controller model.
      const controller = this.controllerFile(state.id);
      const model = controller && this.model(JSON.parse(fs.readFileSync(controller, 'utf8')));
      return model ? [{model, y: FACING_Y[state.properties.facing] ?? 0}] : [];
    }
    const applies: any[] = [];
    if (json.variants) {
      const key = Object.keys(json.variants).find((k) => matchesVariant(k, state.properties));
      if (key !== undefined) applies.push(json.variants[key]);
    }
    for (const part of json.multipart ?? []) {
      if (!part.when || matchesWhen(part.when, state.properties)) applies.push(part.apply);
    }
    // A state without the properties a multipart needs: show its first part, as Minecraft's default state mostly does
    if (applies.length === 0 && json.multipart?.length) applies.push(json.multipart[0].apply);
    const result: PlacedModel[] = [];
    for (const apply of applies) {
      const variant = Array.isArray(apply) ? apply[0] : apply;
      const model = this.modelById(variant.model);
      if (model) result.push({model, x: variant.x, y: variant.y});
    }
    return result;
  }

  /** The block state of a Fab Crops crop's plant at a progress from 0 to 1, as Crop.plantState sets its age. */
  ripePlant(cropId: string, progress = 1): BlockState | undefined {
    const plant = this.crops.get(cropId);
    if (!plant) return undefined;
    // The ages the block state file knows
    const [ns, p] = splitId(plant);
    for (const assets of this.assetDirs) {
      const file = path.join(assets, ns, 'blockstates', `${p}.json`);
      if (!fs.existsSync(file)) continue;
      const ages = Object.keys(JSON.parse(fs.readFileSync(file, 'utf8')).variants ?? {})
        .map((k) => Number(k.match(/age=(\d+)/)?.[1]))
        .filter((n) => !Number.isNaN(n));
      if (ages.length === 0) return {id: plant, properties: {}};
      const [first, last] = [Math.min(...ages), Math.max(...ages)];
      return {id: plant, properties: {age: String(first + Math.floor(Math.min(1, progress) * (last - first)))}};
    }
    return {id: plant, properties: {}};
  }

  /**
   * The model a formed multiblock shows instead of its controller: the GeckoLib model of the machine, from the
   * Blockbench file src/main/mbd2/<name>/<name>.bbmodel, in its rest pose.
   */
  formedModel(controllerId: string): BlockModel | undefined {
    const [, name] = splitId(controllerId);
    for (const {dir} of this.mbd2Dirs) {
      const file = path.join(dir, name, `${name}.bbmodel`);
      if (fs.existsSync(file)) return this.blockbenchModel(file, `bbmodel/${name}`);
    }
    return undefined;
  }

  private controllerFile(id: string): string | undefined {
    const [ns, name] = splitId(id);
    for (const {dir, modId} of this.mbd2Dirs) {
      const file = path.join(dir, name, `${name}_controller.json`);
      if (modId === ns && fs.existsSync(file)) return file;
    }
    return undefined;
  }

  private readCrops(dataDir: string) {
    if (!fs.existsSync(dataDir)) return;
    for (const ns of fs.readdirSync(dataDir)) {
      const dir = path.join(dataDir, ns, 'fabcrops/crop');
      if (!fs.existsSync(dir)) continue;
      for (const file of fs.readdirSync(dir)) {
        if (!file.endsWith('.json')) continue;
        const crop = JSON.parse(fs.readFileSync(path.join(dir, file), 'utf8'));
        if (crop.plant) this.crops.set(`${ns}:${file.slice(0, -5)}`, crop.plant);
      }
    }
  }

  /**
   * A Blockbench project as block model elements. Blockbench coordinates have the block's centre at x = z = 0, so
   * they move by 8; UVs are in pixels of the texture and become 0 to 16. Element and bone rotations are kept.
   */
  private blockbenchModel(file: string, textureName: string): BlockModel {
    const project = JSON.parse(fs.readFileSync(file, 'utf8'));
    const textures: string[] = project.textures.map((texture: any, i: number) => {
      const data = String(texture.source ?? '').replace(/^data:image\/png;base64,/, '');
      return this.publishBytes(`${textureName}_${i}`, Buffer.from(data, 'base64'));
    });
    const sizes = project.textures.map((t: any) => [
      t.uv_width ?? project.resolution?.width ?? 16,
      t.uv_height ?? project.resolution?.height ?? 16,
    ]);
    const shift = (v: number[]): [number, number, number] => [v[0] + 8, v[1], v[2] + 8];

    // The bones each element is in, innermost first
    const bones = new Map<string, {origin: [number, number, number]; angles: [number, number, number]}[]>();
    const walk = (node: any, chain: {origin: [number, number, number]; angles: [number, number, number]}[]) => {
      if (typeof node === 'string') {
        bones.set(node, chain);
        return;
      }
      const rotation = node.rotation as number[] | undefined;
      const own = rotation?.some((r) => r) ? [{origin: shift(node.origin ?? [0, 0, 0]), angles: rotation as [number, number, number]}] : [];
      for (const child of node.children ?? []) walk(child, [...own, ...chain]);
    };
    for (const node of project.outliner ?? []) walk(node, []);

    const elements: ModelElement[] = [];
    for (const element of project.elements ?? []) {
      if (element.type && element.type !== 'cube') continue;
      if (element.visibility === false) continue;
      const faces: Record<string, ModelFace> = {};
      for (const [name, face] of Object.entries<any>(element.faces ?? {})) {
        if (face.texture === null || face.texture === undefined) continue;
        const [w, h] = sizes[face.texture] ?? [16, 16];
        const uv = face.uv as number[];
        faces[name] = {
          uv: [(uv[0] * 16) / w, (uv[1] * 16) / h, (uv[2] * 16) / w, (uv[3] * 16) / h],
          texture: textures[face.texture],
          rotation: face.rotation,
        };
      }
      const inflate = element.inflate ?? 0;
      const own = element.rotation?.some((r: number) => r)
        ? [{origin: shift(element.origin ?? [0, 0, 0]), angles: element.rotation as [number, number, number]}]
        : [];
      elements.push({
        from: shift(element.from.map((v: number) => v - inflate)),
        to: shift(element.to.map((v: number) => v + inflate)),
        transforms: [...own, ...(bones.get(element.uuid) ?? [])],
        faces,
      });
    }
    return {elements};
  }
}

const FACING_Y: Record<string, number> = {north: 0, east: 90, south: 180, west: 270};

function matchesVariant(key: string, properties: Record<string, string>): boolean {
  if (key === '' || key === 'normal') return true;
  return key.split(',').every((pair) => {
    const [k, v] = pair.split('=');
    return properties[k] === undefined || properties[k] === v;
  });
}

function matchesWhen(when: any, properties: Record<string, string>): boolean {
  if (when.OR) return when.OR.some((w: any) => matchesWhen(w, properties));
  if (when.AND) return when.AND.every((w: any) => matchesWhen(w, properties));
  // A property the state does not set has its default, which for flags is false and for sides none
  return Object.entries<any>(when).every(([k, v]) => {
    const values = String(v).split('|');
    return properties[k] === undefined ? values.includes('false') || values.includes('none') : values.includes(properties[k]);
  });
}

export function splitId(id: string): [string, string] {
  const i = id.indexOf(':');
  return i < 0 ? ['minecraft', id] : [id.slice(0, i), id.slice(i + 1)];
}

/** Reads fabcrops:crop_sticks{crossed:true} or minecraft:farmland[moisture=7]. */
export function parseBlockState(text: string, defaultNamespace = 'minecraft'): BlockState {
  const match = text.trim().match(/^([^{[]+)(?:[{[](.*)[}\]])?$/);
  const rawId = match?.[1].trim() ?? text;
  const id = rawId.includes(':') ? rawId : `${defaultNamespace}:${rawId}`;
  const properties: Record<string, string> = {};
  for (const pair of (match?.[2] ?? '').split(',')) {
    const [k, v] = pair.split(/[:=]/).map((s) => s?.trim().replace(/^"|"$/g, ''));
    if (k && v !== undefined) properties[k] = v;
  }
  return {id, properties};
}
