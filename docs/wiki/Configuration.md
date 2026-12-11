# Configuration (`config/controlf.toml`)

Control+F uses a standard TOML configuration file generated at `config/controlf.toml`:

```toml
[search]
searchRadius = 24
serverMaxRadius = 48
searchNestedShulkers = true
massStorageMode = "CLOSEST_TERMINAL"
enableClientCache = true
maxCacheEntries = 512

[highlight]
style = "PULSING"
color = "#00FFAAFF"
secondaryColor = "#FF5500FF"
lineThickness = 2.5
renderThroughWalls = true
durationSeconds = 15
clearOnContainerOpen = true
showTracerLines = false
showCountLabels = true
pulseSpeed = 1.0
rainbowSpeed = 1.0

[sound]
playDingSound = true
dingVolume = 0.85
dingMaxBlocks = 3
```
