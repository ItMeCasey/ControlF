![Control+F](branding/banners/banner.png)

# Control+F

Universal `Ctrl+F` inventory and mass-storage finder for **Fabric**, **Forge**, and **NeoForge** (Minecraft **1.21.1**, **26.1.2**, **26.2**, and **26.3**) packaged as combined universal jars.

## Features

- **Instant Hover Search**: Press `Ctrl+F` while hovering over any item in your inventory or a ghost item in **BEI**, **JEI**, **REI**, or **EMI** to immediately highlight nearby containers holding that item.
- **Search Modal**: Press `Ctrl+F` with nothing hovered to open a searchable item modal (`name`, `@mod`, `#tag`).
- **3D Outward Scan**: Searches outward in all 3 axes (`±X`, `±Y`, `±Z`) from the player within a configurable radius (`config/controlf.toml`).
- **6 Highlight Styles**: `SOLID`, `PULSING`, `RAINBOW_RUN`, `DISTANCE_GRADIENT`, `CORNER_BRACKETS`, and `FILL_AND_OUTLINE`.
- **Spatial 3D Ding Audio**: Matched blocks emit a directional ding sound from their block position.
- **Mass Storage & 3rd-Party Storage**: Supports **Barely Storage**, **AE2**, **Refined Storage** (highlighting the closest connected terminal by default), **Sophisticated Storage**, **Functional Storage**, and standard loader item APIs.
- **Client Session Cache**: Automatically caches opened containers so `Ctrl+F` still works on unmodded servers.

## Building

```bash
./gradlew buildCombinedJars
```
