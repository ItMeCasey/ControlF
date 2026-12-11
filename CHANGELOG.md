# Changelog

## 2026.12.1
- Initial release of **Control+F** (`com.itmecasey.controlf`) with combined loader JARs for **Fabric**, **NeoForge**, and **Forge** supporting Minecraft **1.21.1**, **26.1.2**, **26.2**, and **26.3**.
- **Hover Search (`Ctrl+F`)**: Hover over any item in your inventory, a container, or a ghost item in **BEI**, **JEI**, **REI**, or **EMI** and press `Ctrl+F` to search nearby inventories.
- **Search Modal**: Press `Ctrl+F` with nothing hovered to open the searchable modal supporting item names, `@mod`, and `#tag` queries.
- **3D Outward Scan & Spatial Audio**: Expands outward in all 3 axes (`±X`, `±Y`, `±Z`) from your position within a configurable TOML radius (`config/controlf.toml`) and plays a spatialized 3D bell "ding" from the nearest matched blocks.
- **6 Highlight Styles**: `SOLID`, `PULSING`, `RAINBOW_RUN`, `DISTANCE_GRADIENT`, `CORNER_BRACKETS`, and `FILL_AND_OUTLINE`, with through-walls rendering, tracer lines, and auto-clear on open.
- **Mass Storage & Modded Inventories**: Supports **Barely Storage**, **Applied Energistics 2 (AE2)**, **Refined Storage**, **Sophisticated Storage**, **Functional Storage**, and standard loader item APIs (highlighting the closest connected terminal by default).
- **Client Session Cache**: Automatically caches opened containers client-side so `Ctrl+F` works even on vanilla/unmodded servers.
