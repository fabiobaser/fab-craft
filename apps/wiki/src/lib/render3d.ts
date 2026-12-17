import type * as THREE from 'three';
import type {BlockModel, ModelElement, ModelFace} from './blockModel';

/**
 * Renders block models as inventory icons in the browser, the way Minecraft draws blocks in a slot: turned by the
 * model's display.gui (30°, 225°), seen straight on, with Minecraft's fixed shade per face direction. One WebGL
 * renderer draws all icons one after the other; each icon becomes a PNG data URL that is cached for the page's life.
 */

const SIZE = 128;
/** Minecraft's brightness of a face by the direction it points to */
const SHADE: Record<string, number> = {up: 1, down: 0.5, north: 0.8, south: 0.8, east: 0.6, west: 0.6};
/** The order of the faces of three.js' BoxGeometry */
const BOX_FACES = ['east', 'west', 'up', 'down', 'south', 'north'];

let three: Promise<typeof import('three')> | undefined;
let renderer: THREE.WebGLRenderer | undefined;
const textures = new Map<string, Promise<THREE.Texture>>();
const icons = new Map<string, Promise<string>>();
let queue: Promise<unknown> = Promise.resolve();

/** The icon of the model at this URL, as a data URL. */
export function renderModelIcon(modelUrl: string): Promise<string> {
  let icon = icons.get(modelUrl);
  if (!icon) {
    icon = (queue = queue.catch(() => undefined).then(() => render(modelUrl))) as Promise<string>;
    icons.set(modelUrl, icon);
  }
  return icon;
}

async function render(modelUrl: string): Promise<string> {
  three ??= import('three');
  const T = await three;
  const model = (await fetch(modelUrl).then((r) => r.json())) as BlockModel;

  renderer ??= new T.WebGLRenderer({antialias: true, alpha: true, preserveDrawingBuffer: true});
  renderer.setSize(SIZE, SIZE, false);
  renderer.setClearColor(0x000000, 0);
  renderer.outputColorSpace = T.SRGBColorSpace;

  const scene = new T.Scene();
  const root = new T.Group();
  for (const element of model.elements) root.add(await elementMesh(T, element));

  // Block coordinates 0..16 with the centre of the block at the origin, then the inventory transform.
  root.position.set(-8, -8, -8);
  const gui = new T.Group();
  gui.add(root);
  // Minecraft draws the inventory with the y axis down, which mirrors the turn about y and z: with 225° a block
  // shows its north face on the left, as in the game.
  const [rx, ry, rz] = (model.gui?.rotation ?? [30, 225, 0]).map((d) => T.MathUtils.degToRad(d));
  gui.rotation.set(rx, -ry, -rz, 'XYZ');
  const [sx, sy, sz] = model.gui?.scale ?? [0.625, 0.625, 0.625];
  gui.scale.set(sx, sy, sz);
  const [tx, ty, tz] = model.gui?.translation ?? [0, 0, 0];
  gui.position.set(tx, ty, tz);
  scene.add(gui);

  // A slot is 16 pixels; models that reach beyond it get a larger view, like an oversized model in the game.
  gui.updateMatrixWorld(true);
  const box = new T.Box3().setFromObject(gui);
  const half = Math.max(8, Math.abs(box.min.x), Math.abs(box.max.x), Math.abs(box.min.y), Math.abs(box.max.y));
  const camera = new T.OrthographicCamera(-half, half, half, -half, -100, 100);
  camera.position.set(0, 0, 50);
  camera.lookAt(0, 0, 0);

  renderer.render(scene, camera);
  const url = renderer.domElement.toDataURL('image/png');
  scene.traverse((object) => {
    if (object instanceof T.Mesh) {
      object.geometry.dispose();
      for (const material of [object.material].flat()) material.dispose();
    }
  });
  return url;
}

async function elementMesh(T: typeof import('three'), element: ModelElement): Promise<THREE.Object3D> {
  const size = [0, 1, 2].map((i) => Math.max(element.to[i] - element.from[i], 0.001));
  const geometry = new T.BoxGeometry(size[0], size[1], size[2]);
  const uv = geometry.getAttribute('uv') as THREE.BufferAttribute;
  const materials: THREE.Material[] = [];
  for (const [i, name] of BOX_FACES.entries()) {
    const face = element.faces[name];
    if (!face) {
      materials.push(new T.MeshBasicMaterial({visible: false}));
      continue;
    }
    const map = await texture(T, face.texture);
    const [u1, v1, u2, v2] = face.uv ?? defaultUv(element, name);
    for (let v = i * 4; v < i * 4 + 4; v++) {
      // BoxGeometry gives each face the corners (0,1) (1,1) (0,0) (1,0), with v = 1 at the top of the face.
      let [fx, fy] = [uv.getX(v), 1 - uv.getY(v)];
      [fx, fy] = rotateCorner(fx, fy, face.rotation ?? 0);
      uv.setXY(v, (u1 + fx * (u2 - u1)) / 16, frameV(map, (v1 + fy * (v2 - v1)) / 16));
    }
    const shade = SHADE[name];
    materials.push(
      new T.MeshBasicMaterial({map, color: new T.Color(shade, shade, shade), transparent: true, alphaTest: 0.1, side: T.FrontSide}),
    );
  }
  uv.needsUpdate = true;
  const mesh = new T.Mesh(geometry, materials);
  mesh.position.set(
    (element.from[0] + element.to[0]) / 2,
    (element.from[1] + element.to[1]) / 2,
    (element.from[2] + element.to[2]) / 2,
  );
  const rotation = element.rotation;
  if (!rotation || !rotation.angle) return mesh;
  // Turn about the element's origin.
  const pivot = new T.Group();
  pivot.position.set(...rotation.origin);
  mesh.position.sub(pivot.position);
  pivot.add(mesh);
  pivot.rotation[rotation.axis] = T.MathUtils.degToRad(rotation.angle);
  const outer = new T.Group();
  outer.add(pivot);
  return outer;
}

/** The UV Minecraft gives a face without one: the element's own position on the 16 × 16 texture. */
function defaultUv(element: ModelElement, face: string): [number, number, number, number] {
  const [x1, y1, z1] = element.from;
  const [x2, y2, z2] = element.to;
  switch (face) {
    case 'up':
    case 'down':
      return [x1, z1, x2, z2];
    case 'north':
    case 'south':
      return [x1, 16 - y2, x2, 16 - y1];
    default:
      return [z1, 16 - y2, z2, 16 - y1];
  }
}

function rotateCorner(fx: number, fy: number, degrees: number): [number, number] {
  switch (((degrees % 360) + 360) % 360) {
    case 90:
      return [fy, 1 - fx];
    case 180:
      return [1 - fx, 1 - fy];
    case 270:
      return [1 - fy, fx];
    default:
      return [fx, fy];
  }
}

/** Animated textures are a column of square frames; the icon shows the first one. */
function frameV(map: THREE.Texture, v: number): number {
  const image = map.image as {width: number; height: number} | undefined;
  const frames = image && image.height > image.width ? image.height / image.width : 1;
  return 1 - v / frames;
}

function texture(T: typeof import('three'), url: string): Promise<THREE.Texture> {
  let result = textures.get(url);
  if (!result) {
    result = new T.TextureLoader().loadAsync(url).then((map) => {
      map.magFilter = T.NearestFilter;
      map.minFilter = T.NearestFilter;
      map.generateMipmaps = false;
      map.colorSpace = T.SRGBColorSpace;
      return map;
    });
    textures.set(url, result);
  }
  return result;
}
