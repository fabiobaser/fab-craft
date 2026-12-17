import {useEffect, useState} from 'react';

/**
 * The 3D icon of a block model, rendered in the browser after the page has loaded; undefined until then and on the
 * server, so pages first show the flat texture.
 */
export function useModelIcon(modelUrl: string | undefined): string | undefined {
  const [icon, setIcon] = useState<string>();
  useEffect(() => {
    if (!modelUrl) return;
    let active = true;
    import('./render3d')
      .then(({renderModelIcon}) => renderModelIcon(modelUrl))
      .then((url) => active && setIcon(url))
      .catch((error) => console.warn(`3D icon of ${modelUrl}:`, error));
    return () => {
      active = false;
    };
  }, [modelUrl]);
  return icon;
}
