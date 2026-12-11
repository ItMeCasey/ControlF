"""Generates a 1920x1080 example sheet (branding/banners/outlines.png) showing all 6 Control+F
highlight styles rendered on the exact same 3D isometric Minecraft wooden chest at the same angle.

Run from the repository root: python branding/source/make_outlines_sheet.py
"""
import colorsys
import math
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont

OUT = Path(__file__).resolve().parent.parent / "banners" / "outlines.png"

BG0 = (15, 14, 26, 255)
PANEL = (20, 18, 34, 255)
BORDER = (46, 42, 70, 255)
CY = (46, 196, 214, 255)
CY_BRIGHT = (0, 255, 170, 255)
ORANGE = (255, 85, 0, 255)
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


def project(x: float, y: float, z: float, cx: float, cy: float, scale: float):
    """Isometric 3/4 projection: +X right-down, +Z left-down, +Y up."""
    # Rotate yaw = 45 deg, pitch = 30 deg
    cos_a = math.cos(math.radians(35))
    sin_a = math.sin(math.radians(35))
    px = (x - z) * cos_a
    py = (x + z) * sin_a * 0.52 - y * 0.86
    return (cx + px * scale, cy + py * scale)


def draw_quad(draw: ImageDraw.ImageDraw, pts, fill, outline=None):
    draw.polygon(pts, fill=fill, outline=outline)


def draw_wooden_chest(img: Image.Image, cx: float, cy: float, scale: float):
    """Draws an authentic 3D Minecraft oak chest (14/16 block size, centered in 1x1x1 block)."""
    draw = ImageDraw.Draw(img, "RGBA")

    # Subtle stone/plank floor tile under the chest
    floor = [
        project(-0.55, -0.5, -0.55, cx, cy, scale),
        project(0.55, -0.5, -0.55, cx, cy, scale),
        project(0.55, -0.5, 0.55, cx, cy, scale),
        project(-0.55, -0.5, 0.55, cx, cy, scale),
    ]
    draw_quad(draw, floor, (38, 36, 54, 180), outline=(58, 54, 80, 200))

    # Chest bounds: 14/16 = 0.875 wide/deep, 14/16 tall, sitting on y = -0.5
    w = 0.4375
    y0 = -0.5
    y_seam = -0.5 + 0.5625  # 9/16 up
    y1 = -0.5 + 0.875        # 14/16 up

    # Oak chest colors
    top_col = (182, 130, 68, 255)
    top_trim = (128, 86, 38, 255)
    front_col = (158, 108, 52, 255)   # +Z face (facing front-left)
    side_col = (128, 86, 40, 255)     # +X face (facing front-right)
    seam_col = (48, 32, 16, 255)

    # Top face (y = y1)
    p_top = [
        project(-w, y1, -w, cx, cy, scale),
        project(w, y1, -w, cx, cy, scale),
        project(w, y1, w, cx, cy, scale),
        project(-w, y1, w, cx, cy, scale),
    ]
    draw_quad(draw, p_top, top_col, outline=top_trim)

    # Plank lines on top
    for t in (-0.22, 0.0, 0.22):
        draw.line([project(-w + 0.04, y1, t, cx, cy, scale), project(w - 0.04, y1, t, cx, cy, scale)],
                  fill=(146, 100, 48, 160), width=2)

    # Front face (+Z: z = +w)
    p_front = [
        project(-w, y0, w, cx, cy, scale),
        project(w, y0, w, cx, cy, scale),
        project(w, y1, w, cx, cy, scale),
        project(-w, y1, w, cx, cy, scale),
    ]
    draw_quad(draw, p_front, front_col, outline=seam_col)

    # Side face (+X: x = +w)
    p_side = [
        project(w, y0, w, cx, cy, scale),
        project(w, y0, -w, cx, cy, scale),
        project(w, y1, -w, cx, cy, scale),
        project(w, y1, w, cx, cy, scale),
    ]
    draw_quad(draw, p_side, side_col, outline=seam_col)

    # Lid seam around front and right side
    draw.line([project(-w, y_seam, w, cx, cy, scale), project(w, y_seam, w, cx, cy, scale)], fill=seam_col, width=4)
    draw.line([project(w, y_seam, w, cx, cy, scale), project(w, y_seam, -w, cx, cy, scale)], fill=seam_col, width=4)

    # Vertical plank accents on front & side
    for t in (-0.22, 0.22):
        draw.line([project(t, y0 + 0.04, w, cx, cy, scale), project(t, y1 - 0.04, w, cx, cy, scale)],
                  fill=(124, 82, 36, 150), width=2)
        draw.line([project(w, y0 + 0.04, t, cx, cy, scale), project(w, y1 - 0.04, t, cx, cy, scale)],
                  fill=(98, 64, 28, 150), width=2)

    # Silver/Iron chest latch on +Z face
    lw = 0.065
    lh0 = y_seam - 0.10
    lh1 = y_seam + 0.14
    lz = w + 0.03
    latch_front = [
        project(-lw, lh0, lz, cx, cy, scale),
        project(lw, lh0, lz, cx, cy, scale),
        project(lw, lh1, lz, cx, cy, scale),
        project(-lw, lh1, lz, cx, cy, scale),
    ]
    latch_top = [
        project(-lw, lh1, w, cx, cy, scale),
        project(lw, lh1, w, cx, cy, scale),
        project(lw, lh1, lz, cx, cy, scale),
        project(-lw, lh1, lz, cx, cy, scale),
    ]
    latch_side = [
        project(lw, lh0, lz, cx, cy, scale),
        project(lw, lh0, w, cx, cy, scale),
        project(lw, lh1, w, cx, cy, scale),
        project(lw, lh1, lz, cx, cy, scale),
    ]
    draw_quad(draw, latch_top, (226, 232, 240, 255), outline=(60, 65, 75, 255))
    draw_quad(draw, latch_side, (148, 156, 170, 255), outline=(60, 65, 75, 255))
    draw_quad(draw, latch_front, (198, 206, 218, 255), outline=(60, 65, 75, 255))


def draw_outline_style(img: Image.Image, style: str, cx: float, cy: float, scale: float):
    """Overlays one of the 6 exact Control+F 3D outline styles on the 1x1x1 block bounds."""
    overlay = Image.new("RGBA", img.size, (0, 0, 0, 0))
    draw = ImageDraw.Draw(overlay, "RGBA")

    # 1x1x1 block bounding box centered at chest
    x0, x1 = -0.5, 0.5
    y0, y1 = -0.5, 0.5
    z0, z1 = -0.5, 0.5

    # If FILL_AND_OUTLINE, tint the 3 visible faces first
    if style == "FILL_AND_OUTLINE":
        fill_col = (0, 255, 170, 52)
        top = [project(x0, y1, z0, cx, cy, scale), project(x1, y1, z0, cx, cy, scale),
               project(x1, y1, z1, cx, cy, scale), project(x0, y1, z1, cx, cy, scale)]
        front = [project(x0, y0, z1, cx, cy, scale), project(x1, y0, z1, cx, cy, scale),
                 project(x1, y1, z1, cx, cy, scale), project(x0, y1, z1, cx, cy, scale)]
        side = [project(x1, y0, z1, cx, cy, scale), project(x1, y0, z0, cx, cy, scale),
                project(x1, y1, z0, cx, cy, scale), project(x1, y1, z1, cx, cy, scale)]
        draw.polygon(top, fill=fill_col)
        draw.polygon(front, fill=fill_col)
        draw.polygon(side, fill=fill_col)

    if style == "CORNER_BRACKETS":
        L = 0.28
        col = CY_BRIGHT
        for xi, x in enumerate((x0, x1)):
            dx = L if xi == 0 else -L
            for yi, y in enumerate((y0, y1)):
                dy = L if yi == 0 else -L
                for zi, z in enumerate((z0, z1)):
                    dz = L if zi == 0 else -L
                    p0 = project(x, y, z, cx, cy, scale)
                    draw.line([p0, project(x + dx, y, z, cx, cy, scale)], fill=col, width=5)
                    draw.line([p0, project(x, y + dy, z, cx, cy, scale)], fill=col, width=5)
                    draw.line([p0, project(x, y, z + dz, cx, cy, scale)], fill=col, width=5)
        img.alpha_composite(overlay)
        return

    # 12 edges (back edges first, front edges last)
    edges = [
        ((x0, y0, z0), (x1, y0, z0)),
        ((x0, y0, z0), (x0, y0, z1)),
        ((x0, y0, z0), (x0, y1, z0)),
        ((x1, y0, z0), (x1, y0, z1)),
        ((x1, y0, z0), (x1, y1, z0)),
        ((x0, y0, z1), (x0, y1, z1)),
        ((x0, y1, z0), (x1, y1, z0)),
        ((x0, y1, z0), (x0, y1, z1)),
        ((x0, y0, z1), (x1, y0, z1)),
        ((x1, y0, z1), (x1, y1, z1)),
        ((x1, y1, z0), (x1, y1, z1)),
        ((x0, y1, z1), (x1, y1, z1)),
    ]

    for idx, (a, b) in enumerate(edges):
        p1 = project(*a, cx, cy, scale)
        p2 = project(*b, cx, cy, scale)

        if style == "RAINBOW_RUN":
            hue = (idx / 12.0 + 0.15) % 1.0
            r, g, bl = [int(c * 255) for c in colorsys.hsv_to_rgb(hue, 0.90, 1.0)]
            col = (r, g, bl, 255)
            width = 5
        elif style == "DISTANCE_GRADIENT":
            # Interpolate from near (+X,+Z) green-cyan to far (-X,-Z) orange
            mid_z = (a[2] + b[2]) * 0.5
            mid_x = (a[0] + b[0]) * 0.5
            t = max(0.0, min(1.0, (1.0 - (mid_x + mid_z + 1.0) * 0.5)))
            r = int(0 + (255 - 0) * t)
            g = int(255 + (85 - 255) * t)
            bl = int(170 + (0 - 170) * t)
            col = (r, g, bl, 255)
            width = 5
        elif style == "PULSING":
            # Soft outer glow + bright inner pulse line
            draw.line([p1, p2], fill=(0, 255, 170, 90), width=11)
            col = (180, 255, 225, 255)
            width = 5
        else:
            col = CY_BRIGHT
            width = 5

        draw.line([p1, p2], fill=col, width=width)

    img.alpha_composite(overlay)


def main():
    W, H = 1920, 1080
    img = Image.new("RGBA", (W, H), BG0)
    draw = ImageDraw.Draw(img, "RGBA")

    # Subtle background grid matching Control+F branding
    for x in range(0, W, 32):
        draw.line([(x, 0), (x, H)], fill=(23, 22, 37, 255), width=1)
    for y in range(0, H, 32):
        draw.line([(0, y), (W, y)], fill=(23, 22, 37, 255), width=1)

    title_font = load_font(54, bold=True)
    sub_font = load_font(26, bold=False)
    label_font = load_font(30, bold=True)
    desc_font = load_font(21, bold=False)

    draw.text((90, 48), "Control+F — Outline Highlight Styles", font=title_font, fill=TEXT)
    draw.text((92, 114), "All 6 configurable 3D block outlines shown on a standard wooden chest (config/controlf.toml)",
              font=sub_font, fill=MUTED)
    draw.line([(90, 160), (W - 90, 160)], fill=CY, width=3)

    styles = [
        ("SOLID", "Clean crisp wireframe in your primary RGBA color."),
        ("PULSING", "Smooth sine-wave alpha & line-width pulse."),
        ("RAINBOW_RUN", "Animated HSV spectrum flowing along every edge."),
        ("DISTANCE_GRADIENT", "Interpolates near (cyan-green) to far (orange)."),
        ("CORNER_BRACKETS", "Minimalist 3D corner ticks for dense storage rooms."),
        ("FILL_AND_OUTLINE", "Translucent face tint paired with a crisp wireframe."),
    ]

    cols, rows = 3, 2
    cw, ch = 550, 405
    gap_x, gap_y = 45, 34
    start_x, start_y = 90, 192

    for i, (name, desc) in enumerate(styles):
        col = i % cols
        row = i // cols
        x0 = start_x + col * (cw + gap_x)
        y0 = start_y + row * (ch + gap_y)

        draw.rounded_rectangle((x0, y0, x0 + cw, y0 + ch), radius=14, fill=PANEL, outline=BORDER, width=3)

        cx = x0 + cw * 0.5
        cy = y0 + 185
        scale = 175.0

        draw_wooden_chest(img, cx, cy, scale)
        draw_outline_style(img, name, cx, cy, scale)

        # Re-acquire draw after alpha_composite
        draw = ImageDraw.Draw(img, "RGBA")
        draw.text((x0 + 28, y0 + ch - 84), name, font=label_font, fill=CY)
        draw.text((x0 + 28, y0 + ch - 46), desc, font=desc_font, fill=MUTED)

    OUT.parent.mkdir(parents=True, exist_ok=True)
    img.save(OUT, optimize=True)
    print("wrote", OUT)


if __name__ == "__main__":
    main()
