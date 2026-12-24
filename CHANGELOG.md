# Changelog

## 2026.12.7

- Fixed: on Forge 26.1.2, 26.2 and 26.3, the mod removed Minecraft's own outline around the block you look at.
- Fixed: on Forge 26.1.2, 26.2 and 26.3, the outlines around found containers disappeared while you looked at a creature.
- Fixed: on NeoForge and Fabric 1.21.1, 26.1.2, 26.2 and 26.3, a dedicated server crashed while loading the mod.
- Fixed: on Forge, a search on a dedicated server now also finds items in containers you have not opened.
- Fixed: on Forge 1.21.1, the outlines around found containers were drawn in the wrong place when you looked around.
- Replaced a call that NeoForge has deprecated for registering the key category.
- Forge 26.2 servers need Forge 65.1.10 or newer; Forge 65.1.7 itself crashes on a dedicated server.

## 2026.12.6

- Fixed: on Forge 1.21.1, 26.1.2, 26.2 and 26.3, a dedicated server crashed while loading the mod.

## 2026.12.5

- Fixed: on Forge 26.2/26.3, `key.controlf.search` is now registered with `KeyConflictContext.UNIVERSAL` and `KeyModifier.CONTROL` so it displays and binds as `CTRL + F` in the Controls screen.

## 2026.12.4

- Fixed: on Minecraft 26.3 (SDL3), pressing `Ctrl+F` did nothing because `ControlFConstants` used hardcoded GLFW keycodes and modifiers (`KEY_F=70`, `KEY_LCONTROL=341`, `KEY_RCONTROL=345`, `MOD_CONTROL=2`) instead of SDL3 values (`9`, `224`, `228`, `192`).
- Fixed: `VersionBridge262`, `ForgeHooks` (`forge_26_2`), `FabricHooks` (`fabric_26_x`), `ControlFNeoForge`, and `SearchModalScreen262` now resolve `F` and `Control` via `InputConstants.getKey(...)` and use `KeyEvent`'s `hasControlDown()`, `isConfirmation()`, and `isEscape()` helpers so both 26.2 (GLFW) and 26.3 (SDL3) work across all loaders.

## 2026.12.3

- Fixed: the combined jars did not work on most Minecraft versions. There is now one jar for each mod loader and Minecraft version.
- Fixed: on Forge, the mod's textures, models and other files were not loaded.
- Fixed: on Minecraft 26.3, left-clicking an item in the search window did nothing. Minecraft 26.3 numbers the mouse buttons 1 (left), 2 (middle) and 3 (right).

## 2026.12.2
- **Block Bounding Box Outlines**: Outlines and `FILL_AND_OUTLINE` fills now hug each block's actual `VoxelShape` bounding box (chests, barrels, slabs, terminals, etc.) instead of a full 1×1×1 cube.
- **Z-Fighting Fix**: Fixed `FILL_AND_OUTLINE` z-fighting and diagonal strip artifacts on 1.21.1 (`LevelRenderer.addChainedFilledBoxVertices` + `depthMask(false)` + `polygonOffset`), and added `FILL_AND_OUTLINE` cuboid fill on 26.2+.
- **Documented TOML Config**: Added detailed comments for every entry in `config/controlf.toml`, including all available text values for `massStorageMode`, `style`, and hex colors.

## 2026.12.1
- Initial release of **Control+F** (`com.itmecasey.controlf`) with combined loader JARs for **Fabric**, **NeoForge**, and **Forge** supporting Minecraft **1.21.1**, **26.1.2**, **26.2**, and **26.3**.
- **Hover Search (`Ctrl+F`)**: Hover over any item in your inventory, a container, or a ghost item in **BEI**, **JEI**, **REI**, or **EMI** and press `Ctrl+F` to search nearby inventories.
- **Search Modal**: Press `Ctrl+F` with nothing hovered to open the searchable modal supporting item names, `@mod`, and `#tag` queries.
- **3D Outward Scan & Spatial Audio**: Expands outward in all 3 axes (`±X`, `±Y`, `±Z`) from your position within a configurable TOML radius (`config/controlf.toml`) and plays a spatialized 3D bell "ding" from the nearest matched blocks.
- **6 Highlight Styles**: `SOLID`, `PULSING`, `RAINBOW_RUN`, `DISTANCE_GRADIENT`, `CORNER_BRACKETS`, and `FILL_AND_OUTLINE`, with through-walls rendering, tracer lines, and auto-clear on open.
- **Mass Storage & Modded Inventories**: Supports **Barely Storage**, **Applied Energistics 2 (AE2)**, **Refined Storage**, **Sophisticated Storage**, **Functional Storage**, and standard loader item APIs (highlighting the closest connected terminal by default).
- **Client Session Cache**: Automatically caches opened containers client-side so `Ctrl+F` works even on vanilla/unmodded servers.
