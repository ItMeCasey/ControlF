"""Stitches the 6 real in-game chest outline screenshots from
versions/neoforge-1_21_1/run/screenshots/outline_*.png into a 1920x1080
Control+F branding sheet at branding/banners/outlines.png.

Run from the repository root: python branding/source/make_outlines_sheet.py
"""
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parent.parent.parent
SHOT_DIR = ROOT / "versions" / "neoforge-1_21_1" / "run" / "screenshots"
OUT = ROOT / "branding" / "banners" / "outlines.png"

BG0 = (15, 14, 26, 255)
PANEL = (20, 18, 34, 255)
BORDER = (46, 42, 70, 255)
GRID = (23, 22, 37, 255)
CY = (46, 196, 214, 255)
TEXT = (244, 242, 255, 255)
MUTED = (169, 164, 200, 255)


def load_font(size: int, bold: bool = False):
    candidates = [
        "C:/Windows/Fonts/bahnschrift.ttf",
        "C:/Windows/Fonts/segoeuib.ttf" if bold else "C:/Windows/Fonts/segoeui.ttf",
        "C:/Windows/Fonts/arialbd.ttf" if bold else "C:/Windows/Fonts/arial.ttf",
    ]
    for path in candidates:
        if Path(path).exists():
            return ImageFont.truetype(path, size)
    return ImageFont.load_default()


def main():
    W, H = 1920, 1080
    img = Image.new("RGBA", (W, H), BG0)
    draw = ImageDraw.Draw(img, "RGBA")

    for x in range(0, W, 32):
        draw.line([(x, 0), (x, H)], fill=GRID, width=1)
    for y in range(0, H, 32):
        draw.line([(0, y), (W, y)], fill=GRID, width=1)

    title_font = load_font(54, bold=True)
    sub_font = load_font(26, bold=False)
    label_font = load_font(28, bold=True)
    desc_font = load_font(20, bold=False)

    draw.text((90, 44), "Control+F — In-Game Outline Highlight Styles", font=title_font, fill=TEXT)
    draw.text((92, 110), "Real in-game screenshots on a wooden chest at the same camera angle (config/controlf.toml)",
              font=sub_font, fill=MUTED)
    draw.line([(90, 154), (W - 90, 154)], fill=CY, width=3)

    styles = [
        ("SOLID", "Clean crisp wireframe in your primary RGBA color."),
        ("PULSING", "Smooth sine-wave alpha & line-width pulse."),
        ("RAINBOW_RUN", "Animated HSV spectrum flowing along every edge."),
        ("DISTANCE_GRADIENT", "Interpolates near (cyan-green) to far (orange)."),
        ("CORNER_BRACKETS", "Minimalist 3D corner ticks for dense storage rooms."),
        ("FILL_AND_OUTLINE", "Translucent face tint paired with a crisp wireframe."),
    ]

    cols = 3
    cw, ch = 550, 412
    gap_x, gap_y = 45, 32
    start_x, start_y = 90, 184

    # Crop box centered on the oak chest in 1280x720 screenshots
    crop_box = (390, 185, 1010, 535)  # 620x350 -> aspect ~1.77
    shot_w, shot_h = 526, 296

    for i, (name, desc) in enumerate(styles):
        col = i % cols
        row = i // cols
        x0 = start_x + col * (cw + gap_x)
        y0 = start_y + row * (ch + gap_y)

        draw.rounded_rectangle((x0, y0, x0 + cw, y0 + ch), radius=14, fill=PANEL, outline=BORDER, width=3)

        shot_path = SHOT_DIR / f"outline_{name.lower()}.png"
        with Image.open(shot_path) as raw:
            cropped = raw.convert("RGBA").crop(crop_box).resize((shot_w, shot_h), Image.LANCZOS)

        sx = x0 + (cw - shot_w) // 2
        sy = y0 + 12
        img.paste(cropped, (sx, sy))
        draw = ImageDraw.Draw(img, "RGBA")
        draw.rectangle((sx, sy, sx + shot_w - 1, sy + shot_h - 1), outline=BORDER, width=2)

        draw.text((x0 + 20, y0 + ch - 82), name, font=label_font, fill=CY)
        draw.text((x0 + 20, y0 + ch - 46), desc, font=desc_font, fill=MUTED)

    OUT.parent.mkdir(parents=True, exist_ok=True)
    img.save(OUT, optimize=True)
    print("wrote", OUT)


if __name__ == "__main__":
    main()
