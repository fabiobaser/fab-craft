# Casings: connected when formed

Built (see "Multiblocks" in [DESIGN.md](../../DESIGN.md)). While a machine is formed, the frame between neighbouring casings goes and runs only around the outside of the casing area; each block keeps its motif.

| File | Shows |
|---|---|
| [connected.png](connected.png) | The four casings as an L-shaped formed wall at 5 ×, put together from the textures `<casing>_ctm_<variant>.png` the way `ConnectedCasingModel` does it |
| [ingame.png](ingame.png) | Two Jaw Crushers sharing a wall in the development client, with a loose casing beside them |

The textures are drawn by `casings()` in `.claude/skills/new-multiblock/scripts/examples/stage4_7_materials.py`.
