#!/usr/bin/env python3
"""Generate kawaii chibi pixel-art Rackie sprites for My Little Server.

Pure-Python PNG generator (zero external deps): draws 64x64 base art,
upscales x4 to 256px PNGs in app/src/main/res/drawable-nodpi/.
"""

import os
import struct
import zlib

OUT_DIR = "app/src/main/res/drawable-nodpi"
BASE = 64
SCALE = 4

SKINS = {
    "beige_box": {
        "body": "#F3E5C8",
        "highlight": "#FFF9EB",
        "shade": "#DECAA2",
        "outline": "#5C4938",
        "screen": "#2D3142",
        "accent": "#F48FB1",
        "led": "#6EE7B7",
    },
    "chrome_tower": {
        "body": "#DCE3EC",
        "highlight": "#F8FAFC",
        "shade": "#B6C2D1",
        "outline": "#3B4454",
        "screen": "#1E293B",
        "accent": "#60A5FA",
        "led": "#34D399",
    },
    "crt_terminal": {
        "body": "#2A3B2E",
        "highlight": "#3F5745",
        "shade": "#1B281E",
        "outline": "#0D150F",
        "screen": "#0A140C",
        "accent": "#4ADE80",
        "led": "#A3E635",
    },
    "neon_rack": {
        "body": "#38D9E8",
        "highlight": "#A5F3FC",
        "shade": "#0EA5B7",
        "outline": "#16324F",
        "screen": "#1A1438",
        "accent": "#FF5CA8",
        "led": "#FDE047",
    },
}

MOODS = ["happy", "chill", "worried", "sweating", "dead"]
STAGE_SIZE = {1: (24, 24), 2: (32, 34), 3: (40, 44), 4: (46, 50)}


def parse_color(c):
    if isinstance(c, tuple):
        return c if len(c) == 4 else (c[0], c[1], c[2], 255)
    c = c.lstrip("#")
    return (int(c[0:2], 16), int(c[2:4], 16), int(c[4:6], 16), 255)


class Canvas:
    def __init__(self, w, h, bg=(0, 0, 0, 0)):
        self.w = w
        self.h = h
        bg_rgba = parse_color(bg)
        self.px = [[bg_rgba for _ in range(w)] for _ in range(h)]

    def point(self, x, y, color):
        if 0 <= x < self.w and 0 <= y < self.h:
            rgba = parse_color(color)
            if rgba[3] == 255:
                self.px[y][x] = rgba
            elif rgba[3] > 0:
                sr, sg, sb, sa = rgba
                dr, dg, db, da = self.px[y][x]
                a = sa / 255.0
                self.px[y][x] = (
                    int(sr * a + dr * (1 - a)),
                    int(sg * a + dg * (1 - a)),
                    int(sb * a + db * (1 - a)),
                    min(255, da + sa),
                )

    def line(self, x0, y0, x1, y1, color):
        dx = abs(x1 - x0)
        dy = -abs(y1 - y0)
        sx = 1 if x0 < x1 else -1
        sy = 1 if y0 < y1 else -1
        err = dx + dy
        while True:
            self.point(x0, y0, color)
            if x0 == x1 and y0 == y1:
                break
            e2 = 2 * err
            if e2 >= dy:
                err += dy
                x0 += sx
            if e2 <= dx:
                err += dx
                y0 += sy

    def rect(self, x0, y0, x1, y1, fill=None, outline=None):
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1):
                is_edge = x in (x0, x1) or y in (y0, y1)
                if is_edge and outline is not None:
                    self.point(x, y, outline)
                elif fill is not None:
                    self.point(x, y, fill)

    def rounded_rect(self, x0, y0, x1, y1, r=2, fill=None, outline=None):
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1):
                in_corner = (
                    (x < x0 + r and y < y0 + r and (x0 + r - x) ** 2 + (y0 + r - y) ** 2 > r ** 2)
                    or (x > x1 - r and y < y0 + r and (x - (x1 - r)) ** 2 + (y0 + r - y) ** 2 > r ** 2)
                    or (x < x0 + r and y > y1 - r and (x0 + r - x) ** 2 + (y - (y1 - r)) ** 2 > r ** 2)
                    or (x > x1 - r and y > y1 - r and (x - (x1 - r)) ** 2 + (y - (y1 - r)) ** 2 > r ** 2)
                )
                if in_corner:
                    continue
                is_edge = x in (x0, x1) or y in (y0, y1)
                if is_edge and outline is not None:
                    self.point(x, y, outline)
                elif fill is not None:
                    self.point(x, y, fill)

    def ellipse(self, x0, y0, x1, y1, fill=None, outline=None):
        cx = (x0 + x1) / 2.0
        cy = (y0 + y1) / 2.0
        rx = max(0.5, (x1 - x0) / 2.0)
        ry = max(0.5, (y1 - y0) / 2.0)
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1):
                d = ((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2
                if d <= 1.0:
                    if outline is not None and d >= 0.65:
                        self.point(x, y, outline)
                    elif fill is not None:
                        self.point(x, y, fill)

    def save_scaled_png(self, path, scale=1):
        out_w, out_h = self.w * scale, self.h * scale
        raw = bytearray()
        for y in range(self.h):
            row = bytearray([0])
            for x in range(self.w):
                r, g, b, a = self.px[y][x]
                row.extend((r, g, b, a) * scale)
            for _ in range(scale):
                raw.extend(row)

        def chunk(tag, data):
            return struct.pack(">I", len(data)) + tag + data + struct.pack(">I", zlib.crc32(tag + data) & 0xFFFFFFFF)

        ihdr = struct.pack(">IIBBBBB", out_w, out_h, 8, 6, 0, 0, 0)
        idat = zlib.compress(bytes(raw), level=6)
        with open(path, "wb") as f:
            f.write(b"\x89PNG\r\n\x1a\n")
            f.write(chunk(b"IHDR", ihdr))
            f.write(chunk(b"IDAT", idat))
            f.write(chunk(b"IEND", b""))


def draw_pixel_heart(c, cx, cy, color):
    for dx, dy in [
        (-2, -1), (-1, -2), (1, -2), (2, -1),
        (-2, 0), (-1, 0), (0, 0), (1, 0), (2, 0),
        (-1, 1), (0, 1), (1, 1), (0, 2),
    ]:
        c.point(cx + dx, cy + dy, color)


def draw_rackie(stage, mood, skin):
    pal = SKINS[skin]
    c = Canvas(BASE, BASE)

    w, h = STAGE_SIZE[stage]
    x0 = (BASE - w) // 2
    y0 = BASE - h - 8
    x1 = x0 + w - 1
    y1 = y0 + h - 1

    # Soft ground shadow
    c.ellipse(x0 + 2, y1, x1 - 2, y1 + 4, fill=(90, 75, 65, 55))

    # Stubby cute feet (wider rack stabilizers at higher stages)
    foot_w = 5 if stage <= 2 else 7
    c.rounded_rect(x0 + 3, y1 - 1, x0 + 3 + foot_w, y1 + 2, r=1, fill=pal["outline"])
    c.rounded_rect(x1 - 3 - foot_w, y1 - 1, x1 - 3, y1 + 2, r=1, fill=pal["outline"])

    # Stage accessories on top
    cx = BASE // 2
    if stage == 1:
        c.line(cx, y0 - 4, cx, y0, pal["outline"])
        c.ellipse(cx - 3, y0 - 7, cx, y0 - 4, fill="#6EE7B7", outline=pal["outline"])
        c.ellipse(cx, y0 - 7, cx + 3, y0 - 4, fill="#6EE7B7", outline=pal["outline"])
    elif stage == 2:
        c.line(cx + 6, y0 - 5, cx + 6, y0, pal["outline"])
        c.ellipse(cx + 4, y0 - 8, cx + 8, y0 - 4, fill=pal["accent"], outline=pal["outline"])
    elif stage == 3:
        for dx in (-9, 9):
            c.line(cx + dx, y0 - 6, cx + dx, y0, pal["outline"])
            c.ellipse(cx + dx - 2, y0 - 9, cx + dx + 2, y0 - 5, fill=pal["accent"], outline=pal["outline"])
    elif stage == 4:
        # Top rack lightbar + golden crown
        c.rect(x0 + 6, y0 - 2, x1 - 6, y0, fill=pal["accent"], outline=pal["outline"])
        c.rect(cx - 7, y0 - 6, cx + 7, y0 - 2, fill="#FBBF24", outline=pal["outline"])
        c.rect(cx - 1, y0 - 9, cx + 1, y0 - 6, fill="#FBBF24", outline=pal["outline"])

    # Main rounded chibi chassis
    c.rounded_rect(x0, y0, x1, y1, r=3 if stage >= 3 else 4, fill=pal["body"], outline=pal["outline"])
    c.line(x0 + 4, y0 + 1, x1 - 4, y0 + 1, pal["highlight"])
    c.line(x0 + 4, y1 - 1, x1 - 4, y1 - 1, pal["shade"])

    # Vertical rack rails for stages 3 & 4
    if stage >= 3:
        c.line(x0 + 3, y0 + 3, x0 + 3, y1 - 3, pal["shade"])
        c.line(x1 - 3, y0 + 3, x1 - 3, y1 - 3, pal["shade"])

    # Side cooling vents for stages 2+
    if stage >= 2:
        for vy in range(y0 + 7, y0 + 14, 2):
            c.line(x0 + 1, vy, x0 + 2, vy, pal["outline"])
            c.line(x1 - 2, vy, x1 - 1, vy, pal["outline"])

    # Recessed glowing LCD face bezel
    inset = 5 if stage >= 3 else 4
    sx0, sy0 = x0 + inset, y0 + 4
    sx1, sy1 = x1 - inset, y0 + 4 + min(18, max(12, h // 2 - 4))
    c.rounded_rect(sx0, sy0, sx1, sy1, r=2, fill=pal["screen"], outline=pal["outline"])

    # Stacked server drive bays & LEDs scaled by stage
    bay_y = sy1 + 2
    bay_index = 0
    while bay_y + 4 < y1 - 2:
        c.rounded_rect(x0 + inset, bay_y, x1 - inset, bay_y + 4, r=1, fill=pal["shade"], outline=pal["outline"])
        led_a = pal["led"] if bay_index % 2 == 0 else pal["accent"]
        led_b = pal["accent"] if bay_index % 2 == 0 else pal["led"]
        c.rect(x0 + inset + 2, bay_y + 1, x0 + inset + 3, bay_y + 2, fill=led_a)
        c.rect(x0 + inset + 5, bay_y + 1, x0 + inset + 6, bay_y + 2, fill=led_b)
        if stage >= 3 and (x1 - inset) - (x0 + inset) >= 22:
            # Extra drive slot bars on right side of blade
            for dx in range(10, (x1 - inset) - (x0 + inset) - 4, 3):
                c.line(x0 + inset + dx, bay_y + 1, x0 + inset + dx, bay_y + 3, pal["highlight"])
        bay_y += 6
        bay_index += 1

    draw_face(c, sx0, sy0, sx1, sy1, mood, pal)

    if mood == "happy":
        draw_pixel_heart(c, x1 + 3, y0 + 2, "#FF6B9D")

    return c


def draw_face(c, sx0, sy0, sx1, sy1, mood, pal):
    cx = (sx0 + sx1) // 2
    cy = (sy0 + sy1) // 2
    lx = cx - 5
    rx = cx + 3
    eye_col = "#A7F3D0" if pal["screen"] == "#0A140C" else "#FFFFFF"
    blush_col = "#FF7AA8"

    if mood != "dead":
        c.rect(lx - 2, cy + 2, lx, cy + 3, fill=blush_col)
        c.rect(rx + 2, cy + 2, rx + 4, cy + 3, fill=blush_col)

    if mood == "happy":
        c.line(lx - 1, cy, lx + 1, cy - 2, eye_col)
        c.line(lx + 1, cy - 2, lx + 3, cy, eye_col)
        c.line(rx - 1, cy, rx + 1, cy - 2, eye_col)
        c.line(rx + 1, cy - 2, rx + 3, cy, eye_col)
        c.line(cx - 2, cy + 2, cx, cy + 4, eye_col)
        c.line(cx, cy + 4, cx + 2, cy + 2, eye_col)
    elif mood == "chill":
        for ex in (lx, rx):
            c.rect(ex, cy - 2, ex + 2, cy + 1, fill=eye_col)
            c.point(ex, cy - 2, "#FFF9C4")
        for dx, dy in [(-2, 3), (-1, 4), (0, 3), (1, 4), (2, 3)]:
            c.point(cx + dx, cy + dy, eye_col)
    elif mood == "worried":
        for ex in (lx, rx):
            c.rect(ex, cy - 2, ex + 2, cy, fill=eye_col)
        c.line(cx - 2, cy + 4, cx, cy + 3, eye_col)
        c.line(cx, cy + 3, cx + 2, cy + 4, eye_col)
        c.ellipse(sx1 - 3, sy0 + 2, sx1 - 1, sy0 + 4, fill="#60A5FA")
    elif mood == "sweating":
        c.line(lx, cy - 2, lx + 2, cy - 1, eye_col)
        c.line(lx + 2, cy - 1, lx, cy, eye_col)
        c.line(rx + 2, cy - 2, rx, cy - 1, eye_col)
        c.line(rx, cy - 1, rx + 2, cy, eye_col)
        c.ellipse(cx - 1, cy + 2, cx + 1, cy + 4, outline=eye_col)
        c.ellipse(sx1 - 3, sy0 + 2, sx1 - 1, sy0 + 5, fill="#38BDF8")
    elif mood == "dead":
        for ex in (lx, rx):
            c.line(ex, cy - 2, ex + 2, cy, "#94A3B8")
            c.line(ex + 2, cy - 2, ex, cy, "#94A3B8")
        c.line(cx - 2, cy + 3, cx + 2, cy + 3, "#94A3B8")


def main():
    os.makedirs(OUT_DIR, exist_ok=True)
    count = 0
    for stage in STAGE_SIZE:
        for mood in MOODS:
            for skin in SKINS:
                name = f"rackie_s{stage}_{mood}_{skin}"
                draw_rackie(stage, mood, skin).save_scaled_png(f"{OUT_DIR}/{name}.png", scale=SCALE)
                count += 1

    hero = draw_rackie(2, "happy", "beige_box")
    hero.save_scaled_png("app/src/main/res/drawable/ic_launcher_foreground.png", scale=6)

    bg = Canvas(432, 432, bg=(253, 248, 240, 255))
    bg.save_scaled_png("app/src/main/res/drawable/ic_launcher_background.png", scale=1)

    print(f"wrote {count} sprites + launcher art")


if __name__ == "__main__":
    main()
