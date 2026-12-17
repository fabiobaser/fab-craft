import React, {useCallback, useEffect, useRef, useState, type ReactNode} from 'react';
import useBaseUrl from '@docusaurus/useBaseUrl';
import type * as THREE from 'three';
import type {Scene} from '@site/src/lib/scene';
import styles from './GameScene.module.css';

type Props = {
  /** Set by plugins/remark-game-scene.ts: the compiled scene scenes/<scene>.json */
  scene?: string;
  /** Size of the scene, as in GuideME: pixels per block grow with it */
  zoom?: number | string;
  interactive?: boolean;
  children?: ReactNode;
};

type View = {yaw: number; pitch: number; scale: number};

/**
 * A 3D scene of blocks like GuideME's <GameScene>, written in a page with the same child tags (<ImportStructure>,
 * <Block>, <BlockAnnotation>, <IsometricCamera>). The build compiles it; this draws it with three.js when it comes
 * into view. Drag to turn it, Ctrl + wheel or the buttons to zoom; annotated blocks show their text under the pointer.
 */
export default function GameScene({scene, zoom = 2}: Props): ReactNode {
  const url = useBaseUrl(`/scenes/${scene}.json`);
  const box = useRef<HTMLDivElement>(null);
  const canvasBox = useRef<HTMLDivElement>(null);
  const [visible, setVisible] = useState(false);
  const [error, setError] = useState<string>();
  const [tooltip, setTooltip] = useState<{x: number; y: number; text: string}>();
  const api = useRef<{reset: () => void; zoomBy: (f: number) => void}>(undefined);

  useEffect(() => {
    const element = box.current;
    if (!element) return;
    const observer = new IntersectionObserver((entries) => {
      if (entries.some((e) => e.isIntersecting)) {
        setVisible(true);
        observer.disconnect();
      }
    }, {rootMargin: '300px'});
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
      cleanup = await mount(T, modelGroup, data, canvasBox.current, Number(zoom), setTooltip, api);
      if (disposed) cleanup();
    })().catch((e: Error) => setError(e.message));
    return () => {
      disposed = true;
      cleanup?.();
    };
  }, [visible, scene, url, zoom]);

  const reset = useCallback(() => api.current?.reset(), []);

  return (
    <figure ref={box} className={styles.scene}>
      <div ref={canvasBox} className={styles.canvas} />
      {error ? <p className={styles.error}>The scene could not be loaded: {error}</p> : null}
      {tooltip ? (
        <div className={styles.tooltip} style={{left: tooltip.x, top: tooltip.y}}>
          {tooltip.text}
        </div>
      ) : null}
      <div className={styles.controls}>
        <button type="button" onClick={() => api.current?.zoomBy(1.25)} aria-label="Zoom in">
          +
        </button>
        <button type="button" onClick={() => api.current?.zoomBy(0.8)} aria-label="Zoom out">
          −
        </button>
        <button type="button" onClick={reset} aria-label="Reset view" title="Reset view">
          ⟲
        </button>
      </div>
      <figcaption className={styles.hint}>Drag to turn · Ctrl + scroll to zoom</figcaption>
    </figure>
  );
}

const SCALE_PER_ZOOM = 2.6;

async function mount(
  T: typeof import('three'),
  modelGroup: (T: typeof import('three'), model: Scene['models'][number]) => Promise<THREE.Group>,
  data: Scene,
  container: HTMLDivElement,
  zoom: number,
  setTooltip: (t: {x: number; y: number; text: string} | undefined) => void,
  api: React.MutableRefObject<{reset: () => void; zoomBy: (f: number) => void} | undefined>,
): Promise<() => void> {
  const renderer = new T.WebGLRenderer({antialias: true, alpha: true});
  renderer.setPixelRatio(Math.min(window.devicePixelRatio, 2));
  renderer.outputColorSpace = T.SRGBColorSpace;
  renderer.setClearColor(0x000000, 0);
  container.appendChild(renderer.domElement);

  // Blocks: one group per block at its position, 16 units per block
  const world = new T.Group();
  const models = await Promise.all(data.models.map((m) => modelGroup(T, m)));
  const pickable: THREE.Object3D[] = [];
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
    blockGroup.userData.pos = block.pos;
    blockGroup.traverse((o) => (o.userData.block = blockGroup));
    pickable.push(blockGroup);
    world.add(blockGroup);
  }

  // Annotated blocks get an outline
  const outlineMaterial = new T.LineBasicMaterial({color: 0xffffff, transparent: true, opacity: 0.55, depthTest: false});
  const outlines: {pos: number[]; text: string; line: THREE.LineSegments}[] = [];
  for (const annotation of data.annotations) {
    const geometry = new T.EdgesGeometry(new T.BoxGeometry(16.4, 16.4, 16.4));
    const line = new T.LineSegments(geometry, outlineMaterial.clone());
    line.position.set(annotation.pos[0] * 16 + 8, annotation.pos[1] * 16 + 8, annotation.pos[2] * 16 + 8);
    line.renderOrder = 10;
    world.add(line);
    outlines.push({pos: annotation.pos, text: annotation.text, line});
  }

  // Centre the scene on the origin
  const bounds = new T.Box3().setFromObject(world);
  const center = bounds.getCenter(new T.Vector3());
  world.position.sub(center);
  const root = new T.Group();
  root.add(world);
  const scene = new T.Scene();
  scene.add(root);

  const initial: View = {yaw: data.camera.yaw ?? 225, pitch: data.camera.pitch ?? 30, scale: 1};
  const view: View = {...initial};
  const camera = new T.OrthographicCamera(-1, 1, 1, -1, -2000, 2000);
  camera.position.set(0, 0, 1000);

  /** Extent of the scene seen from the start view, in units, to size the canvas */
  const extent = (() => {
    root.rotation.set(T.MathUtils.degToRad(initial.pitch), T.MathUtils.degToRad(-initial.yaw), 0, 'XYZ');
    root.updateMatrixWorld(true);
    const b = new T.Box3().setFromObject(world);
    return {w: b.max.x - b.min.x, h: b.max.y - b.min.y, radius: bounds.getSize(new T.Vector3()).length() / 2};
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
    camera.left = -width / 2 / pixelsPerUnit;
    camera.right = width / 2 / pixelsPerUnit;
    camera.top = height / 2 / pixelsPerUnit;
    camera.bottom = -height / 2 / pixelsPerUnit;
    camera.updateProjectionMatrix();
    renderer.render(scene, camera);
  }

  // Turning and zooming
  const canvas = renderer.domElement;
  let drag: {x: number; y: number; yaw: number; pitch: number} | undefined;
  const raycaster = new T.Raycaster();
  const onDown = (e: PointerEvent) => {
    drag = {x: e.clientX, y: e.clientY, yaw: view.yaw, pitch: view.pitch};
    canvas.setPointerCapture(e.pointerId);
    setTooltip(undefined);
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
  const onLeave = () => setTooltip(undefined);

  /** The annotation of the block under the pointer */
  function hover(e: PointerEvent) {
    if (outlines.length === 0) return;
    const rect = canvas.getBoundingClientRect();
    const pointer = new T.Vector2(((e.clientX - rect.left) / rect.width) * 2 - 1, -((e.clientY - rect.top) / rect.height) * 2 + 1);
    raycaster.setFromCamera(pointer, camera);
    const hit = raycaster.intersectObjects(pickable, true).find((h) => (h.object as THREE.Mesh).material);
    const pos: number[] | undefined = hit?.object.userData.block?.userData.pos;
    const annotation = pos && outlines.find((a) => a.pos.every((v, i) => v === pos[i]));
    for (const a of outlines) (a.line.material as THREE.LineBasicMaterial).opacity = a === annotation ? 1 : 0.55;
    setTooltip(annotation ? {x: e.clientX - rect.left + 14, y: e.clientY - rect.top + 14, text: annotation.text} : undefined);
    render();
  }

  canvas.addEventListener('pointerdown', onDown);
  canvas.addEventListener('pointermove', onMove);
  canvas.addEventListener('pointerup', onUp);
  canvas.addEventListener('pointerleave', onLeave);
  canvas.addEventListener('wheel', onWheel, {passive: false});
  const resize = new ResizeObserver(layout);
  resize.observe(container);
  api.current = {
    reset: () => {
      Object.assign(view, initial);
      render();
    },
    zoomBy: (f) => {
      view.scale = Math.max(0.3, Math.min(6, view.scale * f));
      render();
    },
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
