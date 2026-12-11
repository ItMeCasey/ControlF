# Highlight styles & audio

## 6 Outline Styles
Configure `style` under `[highlight]` in `config/controlf.toml`:

| Style | Description |
|---|---|
| `SOLID` | Crisp, constant wireframe outline in your configured RGBA `color`. |
| `PULSING` | Smoothly pulses opacity and line thickness over time. |
| `RAINBOW_RUN` | Animated HSV spectrum that flows around the edges of each matched block. |
| `DISTANCE_GRADIENT` | Interpolates from `color` (nearest) to `secondaryColor` (farthest). |
| `CORNER_BRACKETS` | Minimalist 3D corner ticks on the 8 corners of matched blocks. |
| `FILL_AND_OUTLINE` | Wireframe outline paired with a translucent box tint. |

## Spatial 3D Ding Audio
When matches are found, Control+F plays a directional bell chime (`SoundEvents.NOTE_BLOCK_BELL`) emanating directly from the nearest matched block(s) so you can locate chests by ear as well as sight.
