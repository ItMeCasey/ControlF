![Control+F](https://raw.githubusercontent.com/ItMeCasey/ControlF/main/branding/banners/banner.png)

**Press `Ctrl+F` anywhere to find items across nearby chests, modded storage, and mass-storage networks with 3D outlines and a spatial ding sound.**

Control+F is a universal item finder for **Fabric**, **Forge**, and **NeoForge** (Minecraft **1.21.1**, **26.1.2**, **26.2**, and **26.3**) shipped as **combined universal jars**. Hover over any item in your inventory or a recipe viewer ghost item and hit `Ctrl+F` to highlight where it's stored—or press `Ctrl+F` with nothing hovered to open the search modal.

![Features](https://raw.githubusercontent.com/ItMeCasey/ControlF/main/branding/banners/h_features.png)

- **Instant Hover Search:** Press `Ctrl+F` while hovering over any item in your inventory, chest, or ghost item in **BEI**, **JEI**, **REI**, or **EMI** to immediately locate nearby matches.
- **Search Modal:** Press `Ctrl+F` in-world or over empty space to open a clean search popup with live item filtering (`name`, `@mod`, `#tag`) and one-click item selection.
- **3D Outward Scan:** Expands outward in all directions (`±X`, `±Y`, `±Z`) from where you are standing within a configurable radius (`config/controlf.toml`), finding the closest containers first.
- **6 Highlight Styles:** Choose from `SOLID`, `PULSING`, `RAINBOW_RUN`, `DISTANCE_GRADIENT`, `CORNER_BRACKETS`, and `FILL_AND_OUTLINE`, with through-walls rendering, custom hex RGBA colors, line thickness, optional tracer lines, and auto-clear on container open.
- **Spatial 3D "Ding" Audio:** Matched containers emit a directional ding sound from their block position so you can hear which direction your items are in—even behind you or on another floor.
- **Client Session Cache:** Playing on a vanilla or unmodded server? Control+F automatically caches containers you open during your session so `Ctrl+F` still works client-side.

![Controls](https://raw.githubusercontent.com/ItMeCasey/ControlF/main/branding/banners/h_keys.png)

| Input | Action |
|---|---|
| `Ctrl+F` over an item / ghost item | Immediately search nearby inventories for that item |
| `Ctrl+F` with nothing hovered | Open the Search Modal (`name`, `@mod`, `#tag`) |
| `Enter` in Search Modal | Search for all items matching your text query |
| Click item in Search Modal | Search for that exact item |

![Storage Compatibility](https://raw.githubusercontent.com/ItMeCasey/ControlF/main/branding/banners/h_storage.png)

- **Vanilla Containers:** Chests, Double Chests, Barrels, Shulker Boxes (including nested Shulker inspection), Hoppers, Furnaces, Dispensers.
- **3rd-Party Storage Mods:** Sophisticated Storage, Functional Storage, Iron Chests, and any mod exposing Fabric Transfer API, Forge `IItemHandler`, or NeoForge `ItemHandler` / `ResourceHandler`.
- **Mass Storage Networks:** **Barely Storage**, **Applied Energistics 2 (AE2)**, and **Refined Storage**—by default, highlights the **closest connected terminal** to you (configurable to highlight storage racks/drives or both).

| Minecraft | Combined Jars |
|---|---|
| 1.21.1 – 26.3 | Fabric (`ControlF-fabric-1.21.1-26.3.jar`) |
| 1.21.1 – 26.3 | NeoForge (`ControlF-neoforge-1.21.1-26.3.jar`) |
| 1.21.1 – 26.3 | Forge (`ControlF-forge-1.21.1-26.3.jar`) |

![FAQ](https://raw.githubusercontent.com/ItMeCasey/ControlF/main/branding/banners/h_faq.png)

**Does it need to be on the server?**
Installing Control+F on the server is recommended so it can scan closed chests and mass-storage networks directly. If the server doesn't have Control+F, the client automatically falls back to its local session cache of containers you've opened.

**Can I customize the outline style and radius?**
Yes! Edit `config/controlf.toml` to adjust `searchRadius`, `style`, `color`, `secondaryColor`, `lineThickness`, `renderThroughWalls`, `durationSeconds`, `massStorageMode`, and `[sound]` options.

**Can I use it in my modpack?**
Yes, it is MIT licensed.

Source and issues on [GitHub](https://github.com/ItMeCasey/ControlF).
