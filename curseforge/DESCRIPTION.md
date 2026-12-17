[![Discord](https://img.shields.io/badge/Discord-Join-5865F2?logo=discord&logoColor=white)](https://discord.gg/RkT9kcMdzT) [![Wiki](https://img.shields.io/badge/Wiki-Read-2ea44f)](https://itmecasey.com/wiki/controlf/)

**Universal `Ctrl+F` inventory & mass-storage finder for Minecraft.**

Hover over any item in your inventory, a chest, or a ghost item in **BEI**, **JEI**, **REI**, or **EMI** and press **`Ctrl+F`** to instantly locate every nearby container holding it — or press **`Ctrl+F`** with nothing hovered to open a searchable modal. Each mod loader ships as a **single combined `.jar`** supporting **1.21.1, 26.1.2, 26.2, and 26.3**.

**Wiki & Docs:** [itmecasey.com/wiki/controlf](https://itmecasey.com/wiki/controlf/)

### Key Features
- **Hover-to-Find (`Ctrl+F`)**: Works on real inventory slots and ghost items in **Barely Enough Items (BEI)**, **JEI**, **REI**, and **EMI**.
- **Search Modal**: Press `Ctrl+F` without hovering an item to type item names, `@modid` filters, or `#tag` queries with live item previews.
- **3D Outward Search**: Expands outward in all 3 axes (up, down, left, right) from where you are standing within a configurable radius (`config/controlf.toml`).
- **Spatialized 3D "Ding" Audio**: Plays a directional bell chime from the nearest matched container(s) so you can locate them by sight and sound.
- **6 Highlight Styles**: Choose between **Solid**, **Pulsing**, **Rainbow Run**, **Distance Gradient**, **Corner Brackets**, and **Fill & Outline**, with through-walls rendering and auto-clear on open.
- **Mass Storage & 3rd-Party Containers**: Supports **Barely Storage**, **Applied Energistics 2 (AE2)**, **Refined Storage**, **Sophisticated Storage**, **Functional Storage**, and standard loader item APIs. By default, mass-storage matches highlight the **closest connected terminal**.
- **Client Session Cache**: Automatically caches opened containers during your session so `Ctrl+F` still works on vanilla/unmodded servers.

### Downloads & Combined JARs

| Loader | Supported Minecraft Versions | File |
|---|---|---|
| **Fabric** | 1.21.1, 26.1.2, 26.2, 26.3 | `ControlF-fabric-1.21.1-26.3-<version>.jar` |
| **NeoForge** | 1.21.1, 26.1.2, 26.2, 26.3 | `ControlF-neoforge-1.21.1-26.3-<version>.jar` |
| **Forge** | 1.21.1, 26.1.2, 26.2, 26.3 | `ControlF-forge-1.21.1-26.3-<version>.jar` |

**Can I use it in my modpack?** Yes, Control+F is MIT licensed.
