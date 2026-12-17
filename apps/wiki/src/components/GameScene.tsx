import React, {useEffect, useRef, useState, type ReactNode} from 'react';
import useBaseUrl from '@docusaurus/useBaseUrl';
import type * as THREE from 'three';
import type {Scene} from '@site/src/lib/scene';
import Item from './Item';
import styles from './GameScene.module.css';

type Props = {
  /** Set by plugins/remark-game-scene.ts: the compiled scene scenes/<scene>.json */
  scene?: string;
  /** Size of the scene, as in GuideME: pixels per block grow with it */
  zoom?: number | string;
  interactive?: boolean;
  children?: ReactNode;
};

type Projection = 'orthographic' | 'perspective';

const DEFAULT_PROJECTION: Projection = 'perspective';

type Hover = {x: number; y: number; id: string; text?: string};

type SceneApi = {
  reset: () => void;
  zoomBy: (factor: number) => void;
  setProjection: (projection: Projection) => void;
  /** Shows only the blocks at this height, or all with undefined */
  setLayer: (y: number | undefined) => void;
};

/**
 * A 3D scene of blocks like GuideME's <GameScene>, written in a page with the same child tags (<ImportStructure>,
 * <Block>, <BlockAnnotation>, <IsometricCamera>). The build compiles it; this draws it with three.js when it comes
 * into view. Drag to turn it, Ctrl + wheel or the buttons to zoom. The block under the pointer shows its name and
 * icon, and its annotation if it has one. Scenes with several layers can show one layer at a time.
 */
export default function GameScene({scene, zoom = 2}: Props): ReactNode {
  const url = useBaseUrl(`/scenes/${scene}.json`);
  const box = useRef<HTMLElement>(null);
  const canvasBox = useRef<HTMLDivElement>(null);
  const [visible, setVisible] = useState(false);
  const [error, setError] = useState<string>();
  const [hover, setHover] = useState<Hover>();
  const [layers, setLayers] = useState<number[]>([]);
  const [layer, setLayer] = useState(0);
  const [projection, setProjection] = useState<Projection>(DEFAULT_PROJECTION);
  const api = useRef<SceneApi>(undefined);

  useEffect(() => {
    const element = box.current;
    if (!element) return;
    const observer = new IntersectionObserver(
      (entries) => {
        if (entries.some((e) => e.isIntersecting)) {
          setVisible(true);
          observer.disconnect();
        }
      },
      {rootMargin: '300px'},
    );
    observer.observe(element);
    return () => observer.disconnect();
  }, []);

  useEffect(() => {
    if (!visible || !scene || !canvasBox.current) return;
    let disposed = false;
    let cleanup: (() => void) | undefined;
    (async () => {
      const [{loadThree, modelGroup}, data] = await Promise.all([
        import('@site/src/lib/render3d'),
        fetch(url).then((r) => {
          if (!r.ok) throw new Error(`${r.status}`);
          return r.json() as Promise<Scene>;
        }),
      ]);
      const T = await loadThree();
      if (disposed || !canvasBox.current) return;
      cleanup = await mount(T, modelGroup, data, canvasBox.current, Number(zoom), setHover, api);
      setLayers(Array.from(new Set(data.blocks.map((b) => b.pos[1]))).sort((a, b) => a - b));
      if (disposed) cleanup();
    })().catch((e: Error) => setError(e.message));
    return () => {
      disposed = true;
      cleanup?.();
    };
  }, [visible, scene, url, zoom]);

  const changeLayer = (index: number) => {
    setLayer(index);
    api.current?.setLayer(index === 0 ? undefined : layers[index - 1]);
  };
  const changeProjection = () => {
    const next = projection === 'orthographic' ? 'perspective' : 'orthographic';
    setProjection(next);
    api.current?.setProjection(next);
  };
  const reset = () => {
    api.current?.reset();
    setProjection(DEFAULT_PROJECTION);
    setLayer(0);
  };

  return (
    <figure ref={box} className={styles.scene}>
      <div ref={canvasBox} className={styles.canvas} />
      {error ? <p className={styles.error}>The scene could not be loaded: {error}</p> : null}
      {hover ? (
        <div className={styles.tooltip} style={{left: hover.x, top: hover.y}}>
          <Item id={hover.id} />
          {hover.text ? <div className={styles.tooltipText}>{hover.text}</div> : null}
        </div>
      ) : null}
      <div className={styles.controls}>
        <button type="button" onClick={() => api.current?.zoomBy(1.25)} aria-label="Zoom in" title="Zoom in">
          +
        </button>
        <button type="button" onClick={() => api.current?.zoomBy(0.8)} aria-label="Zoom out" title="Zoom out">
          −
        </button>
        <button
          type="button"
          className={styles.wide}
          onClick={changeProjection}
          title={projection === 'orthographic' ? 'Switch to perspective view' : 'Switch to orthographic view'}>
          {projection === 'orthographic' ? 'Ortho' : 'Persp'}
        </button>
        <button type="button" onClick={reset} aria-label="Reset view" title="Reset view">
          ⟲
        </button>
      </div>
      {layers.length > 1 ? (
        <div className={styles.layers}>
          <button type="button" onClick={() => changeLayer(Math.max(0, layer - 1))} disabled={layer === 0} aria-label="Layer below">
            ▼
          </button>
          <input
            type="range"
            min={0}
            max={layers.length}
            value={layer}
            onChange={(e) => changeLayer(Number(e.target.value))}
            aria-label="Layer"
          />
          <button
            type="button"
            onClick={() => changeLayer(Math.min(layers.length, layer + 1))}
            disabled={layer === layers.length}
            aria-label="Layer above">
            ▲
          </button>
          <span className={styles.layerLabel}>{layer === 0 ? 'All layers' : `Layer ${layer} of ${layers.length}`}</span>
        </div>
      ) : null}
      <figcaption className={styles.hint}>Drag to turn · Ctrl + scroll to zoom</figcaption>
    </figure>
  );
}

const SCALE_PER_ZOOM = 2.6;
const FOV = 35;

async function mount(
  T: typeof import('three'),
  modelGroup: (T: typeof import('three'), model: Scene['models'][number]) => Promise<THREE.Group>,
  data: Scene,
  container: HTMLDivElement,
  zoom: number,
  setHover: (hover: Hover | undefined) => void,
  api: React.MutableRefObject<SceneApi | undefined>,
): Promise<() => void> {
  const renderer = new T.WebGLRenderer({antialias: true, alpha: true});
  renderer.setPixelRatio(Math.min(window.devicePixelRatio, 2));
  renderer.outputColorSpace = T.SRGBColorSpace;
  renderer.setClearColor(0x000000, 0);
  container.appendChild(renderer.domElement);

  // Blocks: one group per block at its position, 16 units per block
  const world = new T.Group();
  const models = await Promise.all(data.models.map((m) => modelGroup(T, m)));
  const blockGroups: THREE.Group[] = [];
  for (const block of data.blocks) {
    const blockGroup = new T.Group();
    blockGroup.position.set(block.pos[0] * 16, block.pos[1] * 16, block.pos[2] * 16);
    for (const part of block.parts) {
      // Turn like a block state variant: about the centre of the block, y clockwise from above
      const pivot = new T.Group();
      pivot.position.set(8, 8, 8);
      pivot.rotation.set(T.MathUtils.degToRad(-(part.x ?? 0)), T.MathUtils.degToRad(-(part.y ?? 0)), 0, 'YXZ');
      const model = models[part.model].clone();
      model.position.set(-8, -8, -8);
      pivot.add(model);
      blockGroup.add(pivot);
    }
    blockGroup.userData = {pos: block.pos, id: block.id};
    blockGroup.traverse((o) => (o.userData.block = blockGroup));
    blockGroups.push(blockGroup);
    world.add(blockGroup);
  }

  // Annotated blocks get an outline; the block under the pointer another
  const outline = (opacity: number) => {
    const line = new T.LineSegments(
      new T.EdgesGeometry(new T.BoxGeometry(16.4, 16.4, 16.4)),
      new T.LineBasicMaterial({color: 0xffffff, transparent: true, opacity, depthTest: false}),
    );
    line.renderOrder = 10;
    return line;
  };
  const annotations = data.annotations.map((annotation) => {
    const line = outline(0.55);
    line.position.set(annotation.pos[0] * 16 + 8, annotation.pos[1] * 16 + 8, annotation.pos[2] * 16 + 8);
    world.add(line);
    return {...annotation, line};
  });
  const hoverLine = outline(0.9);
  hoverLine.visible = false;
  world.add(hoverLine);

  // Centre the scene on the origin
  const bounds = new T.Box3().setFromObject(world);
  const center = bounds.getCenter(new T.Vector3());
  const radius = bounds.getSize(new T.Vector3()).length() / 2;
  world.position.sub(center);
  const root = new T.Group();
  root.add(world);
  const scene = new T.Scene();
  scene.add(root);

  const initial = {yaw: data.camera.yaw ?? 225, pitch: data.camera.pitch ?? 30, scale: 1};
  const view = {...initial};
  let projection: Projection = DEFAULT_PROJECTION;
  const ortho = new T.OrthographicCamera(-1, 1, 1, -1, -4000, 4000);
  ortho.position.set(0, 0, 2000);
  const perspective = new T.PerspectiveCamera(FOV, 1, 1, 10000);
  const camera = () => (projection === 'orthographic' ? ortho : perspective);

  /** Extent of the scene seen from the start view, in units, to size the canvas */
  const extent = (() => {
    root.rotation.set(T.MathUtils.degToRad(initial.pitch), T.MathUtils.degToRad(-initial.yaw), 0, 'XYZ');
    root.updateMatrixWorld(true);
    const b = new T.Box3().setFromObject(world);
    return {w: b.max.x - b.min.x, h: b.max.y - b.min.y};
  })();

  let width = 0;
  let height = 0;
  const layout = () => {
    width = container.clientWidth;
    const pixelsPerUnit = Math.min(zoom * SCALE_PER_ZOOM, (width - 32) / extent.w);
    height = Math.round(Math.min(560, Math.max(220, extent.h * pixelsPerUnit + 48)));
    renderer.setSize(width, height);
    render();
  };

  function render() {
    root.rotation.set(T.MathUtils.degToRad(view.pitch), T.MathUtils.degToRad(-view.yaw), 0, 'XYZ');
    const pixelsPerUnit = Math.min(zoom * SCALE_PER_ZOOM, (width - 32) / extent.w, (height - 48) / extent.h) * view.scale;
    // Both cameras show the same height of the scene at its centre
    const visibleHeight = height / pixelsPerUnit;
    if (projection === 'orthographic') {
      ortho.left = -width / 2 / pixelsPerUnit;
      ortho.right = width / 2 / pixelsPerUnit;
      ortho.top = visibleHeight / 2;
      ortho.bottom = -visibleHeight / 2;
      ortho.updateProjectionMatrix();
    } else {
      const distance = visibleHeight / 2 / Math.tan(T.MathUtils.degToRad(FOV / 2));
      perspective.position.set(0, 0, distance);
      perspective.aspect = width / height;
      perspective.near = Math.max(1, distance - radius * 2);
      perspective.far = distance + radius * 2;
      perspective.updateProjectionMatrix();
    }
    renderer.render(scene, camera());
  }

  // Turning and zooming
  const canvas = renderer.domElement;
  let drag: {x: number; y: number; yaw: number; pitch: number} | undefined;
  const raycaster = new T.Raycaster();
  const onDown = (e: PointerEvent) => {
    drag = {x: e.clientX, y: e.clientY, yaw: view.yaw, pitch: view.pitch};
    canvas.setPointerCapture(e.pointerId);
    clearHover();
  };
  const onMove = (e: PointerEvent) => {
    if (drag) {
      view.yaw = drag.yaw - (e.clientX - drag.x) * 0.5;
      view.pitch = Math.max(-89, Math.min(89, drag.pitch + (e.clientY - drag.y) * 0.5));
      render();
      return;
    }
    hover(e);
  };
  const onUp = (e: PointerEvent) => {
    drag = undefined;
    if (canvas.hasPointerCapture(e.pointerId)) canvas.releasePointerCapture(e.pointerId);
  };
  const onWheel = (e: WheelEvent) => {
    if (!e.ctrlKey && !e.metaKey) return;
    e.preventDefault();
    view.scale = Math.max(0.3, Math.min(6, view.scale * Math.exp(-e.deltaY * 0.002)));
    render();
  };

  let hovered: THREE.Group | undefined;
  function clearHover() {
    if (!hovered) return;
    hovered = undefined;
    hoverLine.visible = false;
    setHover(undefined);
    render();
  }

  /** The block under the pointer: its outline, name and annotation */
  function hover(e: PointerEvent) {
    const rect = canvas.getBoundingClientRect();
    const pointer = new T.Vector2(((e.clientX - rect.left) / rect.width) * 2 - 1, -((e.clientY - rect.top) / rect.height) * 2 + 1);
    raycaster.setFromCamera(pointer, camera());
    const hit = raycaster.intersectObjects(blockGroups.filter((g) => g.visible), true).find((h) => {
      const material = (h.object as THREE.Mesh).material;
      const face = Array.isArray(material) ? material[h.face?.materialIndex ?? 0] : material;
      return face?.visible !== false;
    });
    const block: THREE.Group | undefined = hit?.object.userData.block;
    if (!block) {
      clearHover();
      return;
    }
    const pos: number[] = block.userData.pos;
    const annotation = annotations.find((a) => a.pos.every((v, i) => v === pos[i]));
    setHover({x: e.clientX - rect.left + 14, y: e.clientY - rect.top + 14, id: block.userData.id, text: annotation?.text});
    if (block === hovered) return;
    hovered = block;
    // A formed machine is one block with a large model: no block outline for it
    const size = new T.Box3().setFromObject(block).getSize(new T.Vector3());
    hoverLine.visible = size.x <= 17 && size.y <= 17 && size.z <= 17;
    hoverLine.position.set(pos[0] * 16 + 8, pos[1] * 16 + 8, pos[2] * 16 + 8);
    render();
  }

  canvas.addEventListener('pointerdown', onDown);
  canvas.addEventListener('pointermove', onMove);
  canvas.addEventListener('pointerup', onUp);
  canvas.addEventListener('pointerleave', clearHover);
  canvas.addEventListener('wheel', onWheel, {passive: false});
  const resize = new ResizeObserver(layout);
  resize.observe(container);
  const showLayer = (y: number | undefined) => {
    for (const group of blockGroups) group.visible = y === undefined || group.userData.pos[1] === y;
    for (const a of annotations) a.line.visible = y === undefined || a.pos[1] === y;
    hovered = undefined;
    hoverLine.visible = false;
    setHover(undefined);
    render();
  };
  api.current = {
    reset: () => {
      Object.assign(view, initial);
      projection = DEFAULT_PROJECTION;
      showLayer(undefined);
    },
    zoomBy: (factor) => {
      view.scale = Math.max(0.3, Math.min(6, view.scale * factor));
      render();
    },
    setProjection: (next) => {
      projection = next;
      render();
    },
    setLayer: showLayer,
  };
  layout();

  return () => {
    resize.disconnect();
    api.current = undefined;
    scene.traverse((o) => {
      if (o instanceof T.Mesh || o instanceof T.LineSegments) {
        o.geometry.dispose();
        for (const m of [o.material].flat()) m.dispose();
      }
    });
    renderer.dispose();
    renderer.forceContextLoss();
    canvas.remove();
  };
}
