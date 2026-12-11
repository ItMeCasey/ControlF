"""Generate CurseForge & GitHub branding assets for Control+F."""

from pathlib import Path
from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parent.parent
ICON_DIR = ROOT / "icon"
BANNER_DIR = ROOT / "banners"

BG = (18, 20, 26, 255)
PANEL = (26, 30, 39, 255)
ACCENT = (0, 255, 170, 255)
ACCENT_DIM = (0, 170, 118, 255)
ACCENT_GLOW = (0, 255, 170, 48)
ORANGE = (255, 110, 48, 255)
TEXT = (244, 247, 250, 255)
MUTED = (165, 174, 188, 255)
GRID = (28, 32, 42, 255)
BORDER = (48, 56, 70, 255)


def load_font(size: int, bold: bool = False):
    candidates = [
        "C:/Windows/Fonts/segoeuib.ttf" if bold else "C:/Windows/Fonts/segoeui.ttf",
        "C:/Windows/Fonts/arialbd.ttf" if bold else "C:/Windows/Fonts/arial.ttf",
    ]
    for path in candidates:
        if Path(path).exists():
            return ImageFont.truetype(path, size)
    return ImageFont.load_default()


def draw_iso_cube(draw: ImageDraw.ImageDraw, cx: int, cy: int, size: int, color, width: int = 6):
    dx = int(size * 0.866)
    dy = int(size * 0.5)
    top = (cx, cy - size)
    tr = (cx + dx, cy - dy)
    br = (cx + dx, cy + dy)
    bot = (cx, cy + size)
    bl = (cx - dx, cy + dy)
    tl = (cx - dx, cy - dy)
    center = (cx, cy)

    # Outer hexagon
    draw.line([top, tr, br, bot, bl, tl, top], fill=color, width=width, joint="curve")
    # Inner Y edges
    draw.line([tl, center, tr], fill=color, width=width)
    draw.line([center, bot], fill=color, width=width)


def make_icon():
    ICON_DIR.mkdir(parents=True, exist_ok=True)
    img = Image.new("RGBA", (512, 512), BG)
    draw = ImageDraw.Draw(img)

    # Subtle grid
    for i in range(0, 512, 32):
        draw.line([(i, 0), (i, 512)], fill=GRID, width=1)
        draw.line([(0, i), (512, i)], fill=GRID, width=1)

    # Corner brackets
    m, b = 46, 56
    for (x, y, sx, sy) in [(m, m, 1, 1), (512 - m, m, -1, 1), (m, 512 - m, 1, -1), (512 - m, 512 - m, -1, -1)]:
        draw.line([(x, y), (x + sx * b, y)], fill=ACCENT_DIM, width=10)
        draw.line([(x, y), (x, y + sy * b)], fill=ACCENT_DIM, width=10)

    # Glowing isometric chest cube
    draw_iso_cube(draw, 256, 224, 118, ACCENT, width=12)

    # Keycap pill at bottom: Ctrl + F
    pill = (92, 366, 420, 446)
    draw.rounded_rectangle(pill, radius=16, fill=PANEL, outline=ACCENT, width=4)
    font = load_font(46, bold=True)
    draw.text((256, 406), "CTRL + F", font=font, fill=TEXT, anchor="mm")

    img.save(ICON_DIR / "icon_512.png")


def make_banner():
    BANNER_DIR.mkdir(parents=True, exist_ok=True)
    w, h = 1600, 400
    img = Image.new("RGBA", (w, h), BG)
    draw = ImageDraw.Draw(img)

    for i in range(0, w, 40):
        draw.line([(i, 0), (i, h)], fill=GRID, width=1)
    for j in range(0, h, 40):
        draw.line([(0, j), (w, j)], fill=GRID, width=1)

    draw_iso_cube(draw, 230, 200, 110, ACCENT, width=10)

    title_font = load_font(96, bold=True)
    sub_font = load_font(34, bold=False)
    tag_font = load_font(26, bold=True)

    draw.text((400, 96), "Control+F", font=title_font, fill=TEXT)
    draw.text((404, 212), "Universal Inventory & Mass-Storage Finder", font=sub_font, fill=MUTED)

    badges = ["Fabric  •  Forge  •  NeoForge", "MC 1.21.1 – 26.3 Combined Jars", "BEI / JEI / REI / EMI"]
    bx = 404
    for badge in badges:
        tb = draw.textbbox((0, 0), badge, font=tag_font)
        bw = (tb[2] - tb[0]) + 34
        draw.rounded_rectangle((bx, 276, bx + bw, 322), radius=10, fill=PANEL, outline=ACCENT_DIM, width=2)
        draw.text((bx + 17, 284), badge, font=tag_font, fill=ACCENT)
        bx += bw + 18

    img.save(BANNER_DIR / "banner.png")


def make_social():
    w, h = 1280, 640
    img = Image.new("RGBA", (w, h), BG)
    draw = ImageDraw.Draw(img)

    for i in range(0, w, 40):
        draw.line([(i, 0), (i, h)], fill=GRID, width=1)
    for j in range(0, h, 40):
        draw.line([(0, j), (w, j)], fill=GRID, width=1)

    draw_iso_cube(draw, 250, 320, 145, ACCENT, width=12)

    title_font = load_font(104, bold=True)
    sub_font = load_font(36, bold=False)
    draw.text((470, 190), "Control+F", font=title_font, fill=TEXT)
    draw.text((474, 320), "Press Ctrl+F anywhere to highlight", font=sub_font, fill=MUTED)
    draw.text((474, 368), "chests, terminals & modded storage.", font=sub_font, fill=MUTED)

    draw.rounded_rectangle((474, 444, 1130, 502), radius=12, fill=PANEL, outline=ACCENT, width=3)
    pill_font = load_font(28, bold=True)
    draw.text((500, 456), "Fabric • Forge • NeoForge  |  1.21.1 – 26.3", font=pill_font, fill=ACCENT)

    img.save(BANNER_DIR / "social.png")


def make_features():
    w, h = 1920, 1080
    img = Image.new("RGBA", (w, h), BG)
    draw = ImageDraw.Draw(img)

    title_font = load_font(76, bold=True)
    card_title = load_font(38, bold=True)
    card_body = load_font(28, bold=False)

    draw.text((110, 72), "Control+F — Key Features", font=title_font, fill=TEXT)
    draw.line([(110, 174), (1810, 174)], fill=ACCENT, width=4)

    cards = [
        ("Hover or Modal Search", "Hit Ctrl+F over any slot or BEI / JEI / REI / EMI ghost item, or open the search modal."),
        ("3D Outward Scan", "Expands outward in X, Y, and Z from your feet within a configurable TOML radius."),
        ("6 Highlight Styles", "Solid, Pulsing, Rainbow Run, Distance Gradient, Corner Brackets, and Fill + Outline."),
        ("Spatial 3D Ding Audio", "Matched blocks emit a directional ding sound so you hear where your items are."),
        ("Mass Storage Support", "Barely Storage, AE2, and Refined Storage highlight the closest connected terminal."),
        ("Client Session Cache", "Automatically caches opened chests so Ctrl+F works even on unmodded servers."),
    ]

    cols = 2
    cw, ch = 820, 230
    gap_x, gap_y = 60, 42
    start_x, start_y = 110, 224

    for idx, (ct, cb) in enumerate(cards):
        col = idx % cols
        row = idx // cols
        x0 = start_x + col * (cw + gap_x)
        y0 = start_y + row * (ch + gap_y)
        draw.rounded_rectangle((x0, y0, x0 + cw, y0 + ch), radius=18, fill=PANEL, outline=BORDER, width=3)
        draw.line([(x0 + 24, y0 + 24), (x0 + 24, y0 + ch - 24)], fill=ACCENT, width=6)
        draw.text((x0 + 54, y0 + 36), ct, font=card_title, fill=ACCENT)
        # Simple word wrap
        words = cb.split()
        lines, line = [], ""
        for word in words:
            test = (line + " " + word).strip()
            if draw.textbbox((0, 0), test, font=card_body)[2] > cw - 90:
                lines.append(line)
                line = word
            else:
                line = test
        if line:
            lines.append(line)
        for li, ln in enumerate(lines[:3]):
            draw.text((x0 + 54, y0 + 96 + li * 38), ln, font=card_body, fill=MUTED)

    img.save(BANNER_DIR / "features.png")


def make_section_header(filename: str, label: str):
    w, h = 1200, 96
    img = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    draw.rounded_rectangle((0, 12, w - 1, h - 12), radius=12, fill=PANEL, outline=BORDER, width=2)
    draw.rectangle((14, 24, 22, h - 24), fill=ACCENT)
    font = load_font(34, bold=True)
    draw.text((42, 26), label, font=font, fill=TEXT)
    img.save(BANNER_DIR / filename)


if __name__ == "__main__":
    make_icon()
    make_banner()
    make_social()
    make_features()
    make_section_header("h_features.png", "Features")
    make_section_header("h_keys.png", "Controls")
    make_section_header("h_storage.png", "Supported Storage & Versions")
    make_section_header("h_faq.png", "FAQ")
    print("Generated all branding assets in", ROOT)
