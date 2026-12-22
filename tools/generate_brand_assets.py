#!/usr/bin/env python3
"""Render DriveGuard's website brand assets from the same shield-eye geometry
used by res/drawable/ic_launcher_foreground.xml and website/favicon.svg.

Outputs:
  website/assets/icon-512.png
  website/assets/icon-192.png
  website/assets/apple-touch-icon.png
  website/assets/favicon-32.png
  website/assets/favicon-16.png
  website/favicon.ico

Requires Pillow. (website/favicon.svg is hand-written and needs no build.)
"""
from __future__ import annotations

import os
from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "website", "assets")

# Dark-first palette, mirroring app/src/main/java/com/driveguard/app/ui/theme/Color.kt.
CANVAS = (15, 20, 27)        # #0F141B
RAISED = (31, 40, 51)        # #1F2833
TEAL = (127, 183, 190)       # #7FB7BE

SS = 4  # supersampling factor


def cubic(p0, p1, p2, p3, steps=64):
    pts = []
    for i in range(steps + 1):
        t = i / steps
        u = 1 - t
        x = u**3 * p0[0] + 3 * u**2 * t * p1[0] + 3 * u * t**2 * p2[0] + t**3 * p3[0]
        y = u**3 * p0[1] + 3 * u**2 * t * p1[1] + 3 * u * t**2 * p2[1] + t**3 * p3[1]
        pts.append((x, y))
    return pts


def shield_path():
    pts = [(54, 25), (77, 33.5), (77, 55)]
    pts += cubic((77, 55), (77, 68.5), (68.5, 78), (54, 83))
    pts += cubic((54, 83), (39.5, 78), (31, 68.5), (31, 55))
    pts += [(31, 33.5)]
    return pts


def eye_path():
    pts = cubic((41.5, 55), (45.5, 48.8), (62.5, 48.8), (66.5, 55))
    pts += cubic((66.5, 55), (62.5, 61.2), (45.5, 61.2), (41.5, 55))[1:]
    return pts


def draw_glyph(draw: ImageDraw.ImageDraw, origin, size, scale, color=TEAL, pupil=CANVAS):
    """Draw the 108-unit glyph scaled into a `size` px box at `origin`."""
    k = size / 108.0 * scale
    ox, oy = origin

    def tx(p):
        return (ox + size / 2 + (p[0] - 54) * k, oy + size / 2 + (p[1] - 54) * k)

    def stroke(pts, width):
        draw.line(pts + [pts[0]], fill=color, width=width, joint="curve")
        r = width / 2
        for p in pts:
            draw.ellipse([p[0] - r, p[1] - r, p[0] + r, p[1] + r], fill=color)

    stroke([tx(p) for p in shield_path()], max(2, int(round(5.2 * k))))
    stroke([tx(p) for p in eye_path()], max(2, int(round(4.2 * k))))
    r = 4.8 * k
    px, py = tx((54, 55))
    draw.ellipse([px - r, py - r, px + r, py + r], fill=pupil)


def rounded_tile(size, radius_ratio=0.225, fill=CANVAS):
    big = size * SS
    img = Image.new("RGBA", (big, big), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.rounded_rectangle(
        [0, 0, big - 1, big - 1],
        radius=int(big * radius_ratio),
        fill=fill,
    )
    return img


def icon(size=512, radius_ratio=0.225, scale=0.68):
    img = rounded_tile(size, radius_ratio=radius_ratio)
    d = ImageDraw.Draw(img)
    draw_glyph(d, (0, 0), size * SS, scale=scale)
    return img.resize((size, size), Image.LANCZOS)


def main():
    os.makedirs(OUT, exist_ok=True)
    # Launcher-style rounded tile for the website icons.
    icon(512).save(os.path.join(OUT, "icon-512.png"))
    icon(192).save(os.path.join(OUT, "icon-192.png"))
    # Apple touch icons are square (iOS applies its own mask).
    icon(180, radius_ratio=0.0, scale=0.68).convert("RGB").save(
        os.path.join(OUT, "apple-touch-icon.png")
    )
    icon(32, radius_ratio=0.225, scale=0.74).save(os.path.join(OUT, "favicon-32.png"))
    icon(16, radius_ratio=0.225, scale=0.78).save(os.path.join(OUT, "favicon-16.png"))
    ico = icon(48, radius_ratio=0.225, scale=0.74)
    ico.save(os.path.join(ROOT, "website", "favicon.ico"), sizes=[(16, 16), (32, 32), (48, 48)])
    print("wrote website brand assets to", OUT)


if __name__ == "__main__":
    main()
