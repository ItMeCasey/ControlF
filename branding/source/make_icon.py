"""Draws the Control+F icon as 32x32 pixel art (a glowing outlined chest + magnifying glass)
in the same frame and palette style as BEI/BarelyStorage.

Run from the repository root: python branding/source/make_icon.py
Writes branding/icon/icon_<size>.png and branding/icon/icon.svg.
"""
import math
from pathlib import Path

from PIL import Image

N = 32
OUT = Path(__file__).resolve().parent.parent / "icon"

BG = (24, 22, 38)
BG_EDGE = (46, 42, 70)
BG_TOP = (58, 54, 88)

px = [[None] * N for _ in range(N)]


def put(x, y, c):
    if 0 <= x < N and 0 <= y < N:
        px[y][x] = c


# Background tile with stepped rounded corners.
R = 4
for y in range(N):
    for x in range(N):
        cx = min(max(x, R - 0.5), N - R - 0.5)
        cy = min(max(y, R - 0.5), N - R - 0.5)
        if math.hypot(x - cx, y - cy) <= R:
            px[y][x] = BG
for y in range(N):
    for x in range(N):
        if px[y][x] is None:
            continue
        edge = any(
            not (0 <= x + dx < N and 0 <= y + dy < N) or px[y + dy][x + dx] is None
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))
        )
        if edge:
            px[y][x] = BG_TOP if y < N // 2 else BG_EDGE


def stamp(rows, pal, x0, y0):
    for j, row in enumerate(rows):
        for i, ch in enumerate(row):
            if ch in pal:
                put(x0 + i, y0 + j, pal[ch])


# 32x32 pixel-art chest with glowing cyan outline + gold latch + magnifying glass
CHEST = [
    "..CCCCCCCCCCCCCCCCCC..",
    ".CddddddddddddddddddC.",
    "CdWWWWWWWWWWWWWWWWWWdC",
    "CdWbbbbbbbbbbbbbbbbWdC",
    "CdWbbbbbbbbbbbbbbbbWdC",
    "CdWbbbbbbbGGbbbbbbbWdC",
    "CdWdddddddGGdddddddWdC",
    "CdWbbbbbbbYYbbbbbbbWdC",
    "CdWbbbbbbbbbbbbbbbbWdC",
    "CdWbbbbbbbbbbbbbbbbWdC",
    "CdWbbbbbbbbbbbbbbbbWdC",
    "CdWbbbbbbbbbbbbbbbbWdC",
    "CdWbbbbbbbbbbbbbbbbWdC",
    "CdWddddddddddddddddWdC",
    ".CddddddddddddddddddC.",
    "..CCCCCCCCCCCCCCCCCC..",
]

PAL_CHEST = {
    "C": (46, 196, 214),    # glowing cyan outline
    "d": (16, 14, 24),      # dark pixel border
    "W": (184, 130, 72),    # warm wood highlight
    "b": (146, 98, 50),     # wood body
    "G": (244, 198, 72),    # gold latch
    "Y": (200, 148, 40),    # latch shadow
}

# Magnifying glass overlapping bottom-right
LENS = [
    "...OOOOO...",
    "..Olllllo..",
    ".OlggggglO.",
    ".OlgWWgglO.",
    ".OlggggglO.",
    "..Olllllo..",
    "...OOOOOH..",
    "........HH.",
    ".........HH",
]

PAL_LENS = {
    "O": (16, 14, 24),
    "l": (180, 246, 255),
    "g": (46, 196, 214),
    "W": (244, 242, 255),
    "H": (244, 198, 72),
    "o": (27, 127, 149),
}

stamp(CHEST, PAL_CHEST, 4, 5)
stamp(LENS, PAL_LENS, 17, 17)

# Corner highlight ticks
for (x, y) in [(3, 3), (4, 3), (3, 4), (28, 3), (27, 3), (28, 4), (3, 28), (4, 28), (3, 27)]:
    put(x, y, (180, 246, 255))

OUT.mkdir(parents=True, exist_ok=True)
base = Image.new("RGBA", (N, N), (0, 0, 0, 0))
for y in range(N):
    for x in range(N):
        if px[y][x] is not None:
            base.putpixel((x, y), (*px[y][x], 255))

for size in (32, 128, 256, 512, 1024):
    resized = base.resize((size, size), Image.NEAREST)
    resized.save(OUT / f"icon_{size}.png")

# SVG crisp pixel export
rects = []
for y in range(N):
    for x in range(N):
        c = px[y][x]
        if c is not None:
            rects.append(f'<rect x="{x}" y="{y}" width="1" height="1" fill="rgb({c[0]},{c[1]},{c[2]})"/>')
svg = f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {N} {N}" shape-rendering="crispEdges">\n' + "\n".join(rects) + "\n</svg>\n"
(OUT / "icon.svg").write_text(svg, encoding="utf-8")
print("wrote pixel-art icons to", OUT)
