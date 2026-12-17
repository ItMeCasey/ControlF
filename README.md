# Control+F

[![Discord](https://img.shields.io/badge/Discord-Join-5865F2?logo=discord&logoColor=white)](https://discord.gg/RkT9kcMdzT) [![Wiki](https://img.shields.io/badge/Wiki-Read-2ea44f)](https://itmecasey.com/wiki/controlf/)

Universal `Ctrl+F` inventory and mass-storage finder for **Fabric**, **NeoForge**, and **Forge** (Minecraft **1.21.1**, **26.1.2**, **26.2**, and **26.3**), packaged as combined loader JARs.

**Wiki:** https://itmecasey.com/wiki/controlf/

## Features
- **Hover Search (`Ctrl+F`)**: Hover over any item in an inventory or ghost item in **BEI**, **JEI**, **REI**, or **EMI** and press `Ctrl+F` to locate it nearby.
- **Search Modal**: Press `Ctrl+F` when not hovering an item to type a name, `@mod`, or `#tag` query with live item filtering.
- **3D Outward Search & Spatial Ding**: Scans outward in all 3 axes (`±X`, `±Y`, `±Z`) from your position and plays a spatial 3D bell ding from the nearest matched blocks.
- **6 Customizable Highlight Styles**: `SOLID`, `PULSING`, `RAINBOW_RUN`, `DISTANCE_GRADIENT`, `CORNER_BRACKETS`, and `FILL_AND_OUTLINE` via `config/controlf.toml`.
- **Mass Storage & 3rd-Party Compat**: Supports **Barely Storage**, **AE2**, **Refined Storage**, **Sophisticated Storage**, and standard loader item APIs (highlighting the closest connected terminal by default).
- **Client Session Cache**: Caches opened containers client-side so searches still work on unmodded servers.

## Building Combined JARs
```bash
./gradlew :core:test buildCombinedJars
```
Outputs are written to `build/libs/ControlF-<loader>-1.21.1-26.3-<version>.jar`.
