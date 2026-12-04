#!/usr/bin/env python3
"""Render DriveGuard's Play Store graphics from the same shield-eye geometry
used by res/drawable/ic_launcher_foreground.xml.

Outputs (1024x500 feature graphic, 512x512 icon, 432x432 adaptive preview):
  playstore/graphics/icon-512.png
  playstore/graphics/adaptive-icon-preview.png
  playstore/graphics/feature-graphic-1024x500.png

Requires Pillow and the Inter TTFs in tools/fonts (Inter is OFL licensed).
"""
from __future__ import annotations

import math
import os
from PIL import Image, ImageDraw, ImageFilter, ImageFont

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "playstore", "graphics")
FONT_DIR = os.path.join(ROOT, "tools", "fonts")

# GitHub-dark palette, mirroring app/src/main/java/com/driveguard/app/ui/theme/Color.kt.
INK = (13, 17, 23)
INK_RAISED = (21, 27, 35)
BORDER = (61, 68, 77)
BLUE = (68, 147, 248)
# The tile bevel is deliberately a shade darker than the card border.
TILE_EDGE = (48, 54, 61)
GREEN = (63, 185, 80)
TEXT = (240, 246, 252)
MUTED = (145, 154, 161)
PILL_TEXT = (201, 209, 217)

SS = 4  # supersampling factor


def cubic(p0, p1, p2, p3, steps=48):
    pts = []
    for i in range(steps + 1):
        t = i / steps
        u = 1 - t
        x = u**3 * p0[0] + 3 * u**2 * t * p1[0] + 3 * u * t**2 * p2[0] + t**3 * p3[0]
        y = u**3 * p0[1] + 3 * u**2 * t * p1[1] + 3 * u * t**2 * p2[1] + t**3 * p3[1]
        pts.append((x, y))
    return pts


def shield_path():
    pts = [(54, 26), (76, 34), (76, 55)]
    pts += cubic((76, 55), (76, 68), (68, 77), (54, 82))
    pts += cubic((54, 82), (40, 77), (32, 68), (32, 55))
    pts += [(32, 34)]
    return pts


def eye_path():
    pts = cubic((42.5, 55), (46, 49.8), (62, 49.8), (65.5, 55))
    pts += cubic((65.5, 55), (62, 60.2), (46, 60.2), (42.5, 55))[1:]
    return pts


def draw_glyph(draw: ImageDraw.ImageDraw, origin, size, scale, blue=BLUE, green=INK):
    """Draw the 108-unit glyph scaled into a `size` px box at `origin`."""
    k = size / 108.0 * scale
    ox, oy = origin
    cx, cy = 54, 54

    def tx(p):
        return (ox + size / 2 + (p[0] - cx) * k, oy + size / 2 + (p[1] - cy) * k)

    def stroke(pts, width):
        draw.line(pts + [pts[0]], fill=blue, width=width, joint="curve")
        r = width / 2
        for p in pts:
            draw.ellipse([p[0] - r, p[1] - r, p[0] + r, p[1] + r], fill=blue)

    stroke([tx(p) for p in shield_path()], max(2, int(4.6 * k)))
    stroke([tx(p) for p in eye_path()], max(2, int(3.8 * k)))
    r = 3.4 * k
    px, py = tx((54, 55))
    draw.ellipse([px - r, py - r, px + r, py + r], fill=green)


def rounded_tile(size, radius_ratio=0.225, fill=INK):
    big = size * SS
    img = Image.new("RGBA", (big, big), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.rounded_rectangle(
        [0, 0, big - 1, big - 1],
        radius=int(big * radius_ratio),
        fill=fill,
    )
    # Hairline at the top edge gives the tile a subtle GitHub-like bevel.
    d.rounded_rectangle(
        [1, 1, big - 2, big - 2],
        radius=int(big * radius_ratio),
        outline=TILE_EDGE,
        width=max(1, big // 512),
    )
    return img


def icon(size=512):
    img = rounded_tile(size)
    d = ImageDraw.Draw(img)
    draw_glyph(d, (0, 0), size * SS, scale=0.62)
    return img.resize((size, size), Image.LANCZOS)


def adaptive_preview(size=432):
    """What the adaptive icon looks like inside the launcher's round mask."""
    big = size * SS
    tile = Image.new("RGBA", (big, big), (0, 0, 0, 0))
    d = ImageDraw.Draw(tile)
    d.ellipse([0, 0, big - 1, big - 1], fill=INK)
    draw_glyph(d, (0, 0), big, scale=0.62)
    mask = Image.new("L", (big, big), 0)
    ImageDraw.Draw(mask).ellipse([0, 0, big - 1, big - 1], fill=255)
    out = Image.new("RGBA", (big, big), (0, 0, 0, 0))
    out.paste(tile, (0, 0), mask)
    return out.resize((size, size), Image.LANCZOS)


def feature_graphic():
    """1024x500 Play feature graphic, drawn at 2x and downsampled."""
    w, h = 1024, 500
    S = 2
    big = (w * S, h * S)
    px = lambda v: int(v * S)

    img = Image.new("RGB", big, INK)

    # Soft blue glow behind the mark.
    glow = Image.new("RGB", big, INK)
    gd = ImageDraw.Draw(glow)
    gd.ellipse([px(-60), px(60), px(520), px(620)], fill=(18, 42, 78))
    glow = glow.filter(ImageFilter.GaussianBlur(px(70)))
    img = Image.blend(img, glow, 0.9)

    d = ImageDraw.Draw(img)

    # Faint GitHub-style grid.
    for x in range(0, big[0], px(32)):
        d.line([(x, 0), (x, big[1])], fill=INK_RAISED, width=1)
    for y in range(0, big[1], px(32)):
        d.line([(0, y), (big[0], y)], fill=INK_RAISED, width=1)

    # Brand tile with the shield-eye mark.
    tile = rounded_tile(120, fill=INK_RAISED).resize((px(120), px(120)), Image.LANCZOS)
    glyph = Image.new("RGBA", (px(120) * SS, px(120) * SS), (0, 0, 0, 0))
    draw_glyph(ImageDraw.Draw(glyph), (0, 0), px(120) * SS, scale=0.66)
    tile.alpha_composite(glyph.resize((px(120), px(120)), Image.LANCZOS))
    img.paste(tile, (px(72), px(190)), tile)

    bold = ImageFont.truetype(os.path.join(FONT_DIR, "Inter-Bold.ttf"), px(62))
    regular = ImageFont.truetype(os.path.join(FONT_DIR, "Inter-Regular.ttf"), px(25))
    medium = ImageFont.truetype(os.path.join(FONT_DIR, "Inter-SemiBold.ttf"), px(17))

    d.text((px(224), px(160)), "DriveGuard", font=bold, fill=TEXT)
    d.text((px(228), px(240)), "On-device drowsiness alerts.", font=regular, fill=MUTED)
    d.text((px(228), px(274)), "Nothing leaves your phone.", font=regular, fill=MUTED)

    # Small status pills.
    pill_y = px(332)
    pill_h = px(36)
    d.rounded_rectangle(
        [px(228), pill_y, px(396), pill_y + pill_h],
        radius=pill_h // 2,
        fill=INK_RAISED,
        outline=BORDER,
        width=px(1),
    )
    d.ellipse(
        [px(244), pill_y + px(14), px(256), pill_y + px(26)],
        fill=GREEN,
    )
    d.text((px(266), pill_y + px(7)), "No account", font=medium, fill=PILL_TEXT)

    d.rounded_rectangle(
        [px(410), pill_y, px(514), pill_y + pill_h],
        radius=pill_h // 2,
        fill=INK_RAISED,
        outline=BORDER,
        width=px(1),
    )
    d.ellipse(
        [px(426), pill_y + px(14), px(438), pill_y + px(26)],
        fill=BLUE,
    )
    d.text((px(448), pill_y + px(7)), "Offline", font=medium, fill=PILL_TEXT)

    return img.resize((w, h), Image.LANCZOS)


def main():
    os.makedirs(OUT, exist_ok=True)
    icon(512).save(os.path.join(OUT, "icon-512.png"))
    adaptive_preview(432).save(os.path.join(OUT, "adaptive-icon-preview.png"))
    feature_graphic().save(os.path.join(OUT, "feature-graphic-1024x500.png"))
    print("wrote brand assets to", OUT)


if __name__ == "__main__":
    main()
