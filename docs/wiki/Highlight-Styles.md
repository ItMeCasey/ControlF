# Highlight Styles

Set `style` under `[highlight]` in `config/controlf.toml` to any of the following:

| Style | Description |
|---|---|
| `SOLID` | Crisp, constant wireframe outline in your configured RGBA `color`. |
| `PULSING` | Smoothly pulses opacity and line thickness over time. |
| `RAINBOW_RUN` | Animated HSV spectrum that flows around the edges of each matched block. |
| `DISTANCE_GRADIENT` | Interpolates from `color` (nearest) to `secondaryColor` (farthest). |
| `CORNER_BRACKETS` | Minimalist 3D corner ticks on the 8 corners of matched blocks. |
| `FILL_AND_OUTLINE` | Wireframe outline paired with a translucent box tint. |
