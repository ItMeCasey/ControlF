# Mass Storage & Mod Compatibility

## Recipe Viewers (Ghost Items)
Hovering over any item in these overlays and pressing `Ctrl+F` searches for that exact item:
- **Barely Enough Items (BEI)**
- **Just Enough Items (JEI)**
- **Roughly Enough Items (REI)**
- **Roughly / Easily Modded Items (EMI)**

## Modded Inventories & Mass Storage
- **Vanilla & Modded Containers**: Chests, Barrels, Shulker Boxes (including nested items), **Sophisticated Storage**, **Functional Storage**, and any block exposing Fabric `ItemStorage.SIDED`, Forge `ForgeCapabilities.ITEM_HANDLER`, or NeoForge `ItemHandler` / `ResourceHandler`.
- **Barely Storage**: Inspects `StorageNetwork` / `RackBlockEntity` drives and highlights the **closest connected Terminal** (configurable via `massStorageMode`).
- **Applied Energistics 2 (AE2)**: Queries `IGrid` `IStorageService` and highlights the **closest connected ME Terminal**.
- **Refined Storage**: Queries `StorageNetworkComponent` and highlights the connected network storage / grid.
