# ItMeCasey Minecraft Mod Setup Guide (For Future Agents)

This document outlines the standard architecture, versioning, branding, GitHub repository setup, CI/CD, and CurseForge release checklist used across **ItMeCasey** Minecraft mods (e.g. `Control+F`, `BEI`, `BarelyStorage`, `SmootherFont`).

---

## 1. Multi-Version & Multi-Loader Project Structure

Target loaders and versions (current standard):
- **Loaders**: `Fabric`, `Forge`, `NeoForge`
- **Minecraft versions**: `1.21.1` (Java 21), `26.1.2`, `26.2`, `26.3` (Java 25)
- **Combined Jars**: 1 universal JAR per loader covering `1.21.1`–`26.3` (built via root `buildCombinedJars` task into `build/libs/`).

### Directory Layout
```text
<ModRoot>/
├── core/                         # Pure Java (Java 21): config, math, data models, JUnit 5 tests
├── shared/
│   ├── common/                   # Shared MC code (uses VersionBridge & PlatformBridge SPIs)
│   ├── fabric/                   # Shared Fabric entrypoint & Transfer API
│   ├── fabric_1_21_1/            # Fabric 1.21.1 hooks (KeyBindingHelper, WorldRenderEvents, playC2S)
│   ├── fabric_26_x/              # Fabric 26.x hooks (KeyMappingHelper, LevelRenderEvents, serverboundPlay)
│   ├── forge/                    # Shared Forge entrypoint & ForgeCapabilities
│   ├── forge_1_21_1/             # Forge 1.21.1 client/render hooks
│   ├── forge_26_x/               # Forge 26.x client/render hooks
│   ├── neoforge/                 # Shared NeoForge entrypoint & payload/capability handlers
│   ├── v1_21_1/                  # MC 1.21.1 bridge (ResourceLocation, GuiGraphics, keyPressed(int,int,int))
│   └── v26_x/                    # MC 26.x bridge (Identifier, GuiGraphicsExtractor, keyPressed(KeyEvent))
├── versions/
│   ├── fabric-1_21_1/            # net.fabricmc.fabric-loom-remap (mappings + remapJar)
│   ├── fabric-26_1_2/ ... 26_3/  # net.fabricmc.fabric-loom (unobfuscated)
│   ├── forge-1_21_1/  ... 26_3/  # net.minecraftforge.gradle
│   └── neoforge-1_21_1/ ... 26_3/# net.neoforged.moddev
├── branding/                     # Pixel-art icons, Chrome-rendered banners, LISTING.md
├── curseforge/                   # DESCRIPTION.md (Markdown for CurseForge)
├── .github/                      # ISSUE_TEMPLATE/ + workflows/ (build.yml, release.yml)
├── build.gradle.kts              # Subproject Java toolchains + buildCombined*Jar tasks
├── settings.gradle.kts
├── gradle.properties             # Single source of truth for mod_version & dependency versions
├── LICENSE                       # MIT License
└── README.md
```

### Key Version Differences (1.21.1 vs 26.x)
Isolate these behind `VersionBridge` / `VersionBootstrap` / `<loader>_1_21_1` vs `<loader>_26_x`:
- **Java**: `1.21.1` uses **Java 21**; `26.x` uses **Java 25**.
- **IDs**: `ResourceLocation` (1.21.1) → `Identifier` (26.x).
- **GUI**: `GuiGraphics` (1.21.1) → `GuiGraphicsExtractor` + `extractRenderState(...)` (26.x).
- **Input**: `keyPressed(int, int, int)` / `mouseClicked(double, double, int)` (1.21.1) → `keyPressed(KeyEvent)` / `mouseClicked(MouseButtonEvent, boolean)` (26.x).
- **KeyMapping**: String category (1.21.1) → `KeyMapping.Category.register(Identifier)` (26.x).
- **Fabric API**: `KeyBindingHelper` / `WorldRenderEvents` / `PayloadTypeRegistry.playC2S()` (1.21.1) → `KeyMappingHelper` / `LevelRenderEvents` / `PayloadTypeRegistry.serverboundPlay()` (26.x).

---

## 2. Versioning Convention

- **Mod Version Format**: `YYYY.MM.N` (e.g. `2026.12.1`) or semantic `1.0.0` stored in `gradle.properties` (`mod_version=...`).
- **Metadata Expansion**: `processResources` expands `${version}` into:
  - `shared/fabric/src/main/resources/fabric.mod.json`
  - `shared/forge/src/main/resources/META-INF/mods.toml`
  - `shared/neoforge/src/main/resources/META-INF/neoforge.mods.toml`
- **Release Tags**: Git tags match `mod_version` (e.g. `git tag 2026.12.1 && git push origin 2026.12.1`) to trigger the release workflow.

---

## 3. Branding & Visual Identity

All mods share a cohesive dark-slate + cyan pixel-art aesthetic:
- **Palette**:
  - Background: `#0f0e1a` → `#1a1830` with subtle 32px grid
  - Primary Accent: `#2ec4d6` (gradient `#b4f6ff` → `#1b7f95`)
  - Borders/Bevels: `#2e2a46` / `#3a3360`
  - Text: `#f4f2ff` (primary), `#a9a4c8` (muted)
- **Icon (`branding/source/make_icon.py`)**:
  - Drawn on a **32×32 pixel grid** inside a stepped-rounded `#181626` frame (`#3A3658` top bevel, `#2E2A46` bottom bevel).
  - Exported with `Image.NEAREST` to `32`, `128`, `256`, `512` (CurseForge logo), `1024`, and `icon.svg`.
- **Banners (`branding/source/banners.html` + `render_banners.py`)**:
  - Uses the shared 5×7 pixel-art font (`drawPixelTitle`) and headless Chrome (`C:\Program Files\Google\Chrome\Application\chrome.exe`) to render:
    - `banner.png` (1600×400 @2x — top CurseForge/README banner)
    - `social.png` (1280×640 — GitHub social preview & gallery)
    - `features.png` (1920×1080 — gallery overview)
    - `h_*.png` (1600×92 @2x — Markdown section dividers)
- **In-Game Gallery Screenshots**:
  - Never fake in-game screenshots. Add a dev-only tour gated behind a system property (e.g. `-D<modid>.captureOutlines=true`) that creates a flat creative world via `runClient`, hides HUD (`options.hideGui = true`), waits a few ticks for frames to settle, captures with `Screenshot.grab(...)`, and composites via `banners.html` + `render_banners.py`.

---

## 4. Public GitHub Repository & Issue Templates

1. **`.gitignore`**: Always ignore `.gradle/`, `build/`, `bin/`, `**/bin/`, `versions/*/build/`, `core/build/`, `run/`, `dist/`, `.idea/`, `.vscode/`.
2. **Standard Files**: `LICENSE` (MIT) and `README.md` (referencing `branding/banners/banner.png`).
3. **Issue Templates (`.github/ISSUE_TEMPLATE/`)**:
   - `config.yml` (`blank_issues_enabled: false`, link to CurseForge)
   - `1_bug_report.yml` (MC version dropdown, Loader dropdown, install mode, logs/media)
   - `2_crash_report.yml` (`mclo.gs` / gist link, crash context, side)
   - `3_*_compat_request.yml` (optional compatibility request form)
   - `4_feature_request.yml`
4. **Create & Push Public Repo**:
   ```powershell
   git init -b main
   git add .
   git commit -m "Initial <ModName> setup"
   gh repo create ItMeCasey/<RepoName> --public --source=. --remote=origin --push --description "<Short summary>"
   ```

---

## 5. CI/CD & CurseForge Automation

### GitHub Actions (`.github/workflows/`)
- **`build.yml`**: Runs on `push` to `main` and `pull_request`. Uses `actions/setup-java@v4` (Temurin 21 for 1.21.1, 25 for 26.x) + `gradle/actions/setup-gradle@v4` to compile changed targets and upload artifacts.
- **`release.yml`**: Triggered on version tag push (e.g. `20*`) or manual `workflow_dispatch`:
  1. Builds all loaders/versions (or `buildCombinedJars`).
  2. Creates a GitHub Release with attached `.jar` files.
  3. Uploads each JAR to CurseForge using `CURSEFORGE_PROJECT` ID and `${{ secrets.CURSEFORGE_TOKEN }}`.

### One-Time CurseForge Secret Setup
Run via GitHub CLI using your local environment variable:
```powershell
gh secret set CURSEFORGE_TOKEN --repo ItMeCasey/<RepoName> --body $env:CURSEFORGE_TOKEN
```

---

## 6. CurseForge Project Listing Kit

1. Create **`branding/LISTING.md`** recording:
   - Project ID, Name, Slug, Logo (`branding/icon/icon_512.png`), Class (`Mods`), Categories, Loaders, Game Versions, Environment, License (`MIT`), Source/Issues URL, Summary card text, and Gallery order.
2. Create **`curseforge/DESCRIPTION.md`**:
   - Written in **Markdown** (paste into CurseForge with description type = Markdown).
   - Reference banner/header images via raw GitHub URLs so they resolve automatically once `branding/` is pushed:
     `https://raw.githubusercontent.com/ItMeCasey/<RepoName>/main/branding/banners/<file>.png`

---

## 7. Wiki Deployment (`https://itmecasey.com/wiki/<modid>/`)

All mod wikis are hosted in the public **`ItMeCasey/itmecasey.com`** repository under `wiki/<modid>/` using the shared `wiki/engine/` renderer.

1. **Author the wiki inside the mod repo** at `wiki/<modid>/` (and/or push directly to `ItMeCasey/itmecasey.com`):
   - `index.html` — Thin loader shell pointing to `../engine/` (copy from an existing mod under `ItMeCasey/itmecasey.com/wiki/`).
   - `mod.json` — Mod metadata (`name`, `tagline`, `icon`, `home`, `minecraft`, `loaders`, `license`, `links`, and `nav` sections/pages).
   - `pages/*.md` — Markdown guide pages matching the `slug` entries in `mod.json`.
   - `images/*` — `icon.png` (from `branding/icon/icon_128.png`) plus any screenshots/diagrams.
2. **Deploy to `ItMeCasey/itmecasey.com`**:
   - Copy `wiki/<modid>/` into `ItMeCasey/itmecasey.com/wiki/<modid>/`.
   - Register the mod in `ItMeCasey/itmecasey.com/wiki/mods.json`.
   - Commit and push to `ItMeCasey/itmecasey.com` (`main`) so `https://itmecasey.com/wiki/<modid>/` goes live.
3. **Link the wiki**:
   - Add `https://itmecasey.com/wiki/<modid>/` to `README.md`, `curseforge/DESCRIPTION.md`, `branding/LISTING.md`, and `displayURL` in `mods.toml` / `neoforge.mods.toml`.
