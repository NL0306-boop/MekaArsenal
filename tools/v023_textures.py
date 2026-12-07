#!/usr/bin/env python3
"""v0.22.1 texture rework.

1. Weapon/attachment model sheets: every UV region mapped by a model JSON is
   audited and transparent pixels ("holes" that rendered invisible) are filled
   with face-shaded Mekanism-style paneling; fully transparent regions get a
   complete panel design.
2. Turret block textures: full redesign in Mekanism steel style with per-type
   glowing accents (layout matches the shared UV bands of the turret models).
3. Entity sheets (turret head, turret drone): all cube UV regions repainted
   with detailed paneling.
"""
import json
import os
import random

from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ASSETS = os.path.join(ROOT, "src/main/resources/assets/mekaarsenal")

STEEL = (88, 98, 108)
STEEL_L = (128, 140, 150)
STEEL_D = (58, 66, 74)
DARK = (26, 32, 38)
BOLT = (168, 178, 186)

ACCENTS = {
    "item/railgun_model": (224, 179, 255),
    "item/plasma_rifle_model": (103, 232, 249),
    "item/gauss_shotgun_model": (255, 179, 71),
    "item/chemical_sprayer_model": (140, 255, 106),
    "item/grenade_launcher_model": (157, 191, 90),
    "item/minigun/minigun_model": (210, 80, 80),
    "block/laser_turret": (255, 92, 122),
    "block/chemical_turret": (76, 226, 126),
    "block/resonance_turret": (200, 104, 255),
    "block/flak_turret": (255, 179, 0),
    "block/aa_cannon_turret": (127, 212, 255),
}

FACE_BRIGHT = {"up": 1.18, "down": 0.68, "north": 1.0, "south": 0.94,
               "east": 0.88, "west": 0.92}


def tex_path(ref):
    return os.path.join(ASSETS, "textures", ref.split("mekaarsenal:")[1] + ".png")


def shade(c, k):
    return (max(0, min(255, int(c[0] * k))), max(0, min(255, int(c[1] * k))),
            max(0, min(255, int(c[2] * k)), ), 255)


def scan_mapped_regions():
    """texture rel-path -> list of (x0, y0, x1, y1, face, model)."""
    regions = {}
    for modeldir in ("models/item", "models/block"):
        d = os.path.join(ASSETS, modeldir)
        for f in sorted(os.listdir(d)):
            if not f.endswith(".json"):
                continue
            m = json.load(open(os.path.join(d, f)))
            els = m.get("elements")
            if not els:
                continue
            texs = m.get("textures", {})
            ts = m.get("texture_size")
            for e in els:
                for face, fd in e.get("faces", {}).items():
                    t = fd.get("texture")
                    uv = fd.get("uv")
                    if t is None or uv is None:
                        continue
                    ref = texs.get(t.lstrip("#"))
                    if ref is None or not ref.startswith("mekaarsenal:"):
                        continue
                    w, h = Image.open(tex_path(ref)).size
                    sp = ts if ts else [16, 16]
                    sx, sy = w / sp[0], h / sp[1]
                    regions.setdefault(ref.split(":")[1], []).append(
                        (uv[0] * sx, uv[1] * sy, uv[2] * sx, uv[3] * sy, face, f))
    return regions


def panel_pixel(face, x, y, w, h, accent, rng):
    base = {True: shade(STEEL_L, FACE_BRIGHT.get(face, 1.0)),
            False: shade(STEEL, FACE_BRIGHT.get(face, 1.0))}[rng.random() < 0.18]
    n = rng.randint(-7, 7)
    c = (max(0, min(255, base[0] + n)), max(0, min(255, base[1] + n)),
         max(0, min(255, base[2] + n)), 255)
    if accent and (x == 0 or x == w - 1 or y == h - 1) and rng.random() < 0.30:
        c = shade(accent, 0.55 + 0.3 * rng.random()) + (255,)
        c = c[:3] + (255,)
    return c


def fill_region(img, rect, accent):
    """Fill one mapped UV rect: repair holes, panel empty rects."""
    x0, y0, x1, y1, face, _ = rect
    w, h = img.size
    px = img.load()
    rx0, ry0 = max(0, int(round(x0))), max(0, int(round(y0)))
    rx1, ry1 = min(w - 1, int(x1)), min(h - 1, int(y1))
    if rx1 - rx0 < 0 or ry1 - ry0 < 0:
        return 0
    rng = random.Random(f"{img.size}:{rect}")
    op = sum(1 for yy in range(ry0, ry1 + 1) for xx in range(rx0, rx1 + 1)
             if px[xx, yy][3] > 200)
    total = (rx1 - rx0) * (ry1 - ry0)
    fully_empty = op == 0
    filled = 0
    for yy in range(ry0, ry1 + 1):
        for xx in range(rx0, rx1 + 1):
            if px[xx, yy][3] > 200:
                continue
            if fully_empty:
                lx, ly = xx - rx0, yy - ry0
                lw, lh = rx1 - rx0 + 1, ry1 - ry0 + 1
                if lx == 0 or ly == 0 or lx == lw - 1 or ly == lh - 1:
                    c = shade(STEEL_D, FACE_BRIGHT.get(face, 1.0))
                elif (lx + ly) % 5 == 0 and accent:
                    c = shade(accent, 0.45)
                else:
                    c = panel_pixel(face, lx, ly, lw, lh, accent, rng)
            else:
                c = shade(STEEL_D, FACE_BRIGHT.get(face, 1.0) * 0.96)
            px[xx, yy] = c
            filled += 1
    return filled


def repair_model_sheets():
    regions = scan_mapped_regions()
    total = 0
    for ref, rects in sorted(regions.items()):
        path = tex_path("mekaarsenal:" + ref)
        img = Image.open(path).convert("RGBA")
        accent = ACCENTS.get(ref)
        for rect in rects:
            total += fill_region(img, rect, accent)
        img.save(path)
        print(f"repaired {ref}: {total} px")
    print("model sheet repair done, holes filled:", total)


def turret_block(name, accent):
    """Full 16x16 redesign. Shared UV bands: rows 0-4 top, 4-8 base sides,
    8-12 body sides, 12-14 head, 14-16 cap/bottom."""
    img = Image.new("RGBA", (16, 16), DARK)
    d = ImageDraw.Draw(img)

    def band(y0, y1):
        d.rectangle([0, y0, 15, y1 - 1], fill=STEEL)
        d.rectangle([0, y0, 15, y0], fill=STEEL_L)
        d.rectangle([0, y1 - 1, 15, y1 - 1], fill=STEEL_D)

    d.rectangle([0, 0, 15, 3], fill=STEEL_D)
    d.rectangle([1, 1, 14, 2], fill=STEEL)
    d.rectangle([1, 1, 14, 1], fill=STEEL_L)
    for (x, y) in [(1, 1), (14, 1), (1, 2), (14, 2)]:
        d.point((x, y), fill=STEEL_L)
    d.rectangle([6, 1, 9, 2], fill=shade(accent, 1.0))
    d.rectangle([7, 1, 8, 2], fill=shade(accent, 1.35))
    for x in (3, 12):
        d.point((x, 1), fill=BOLT)
        d.point((x, 2), fill=BOLT)

    band(4, 8)
    for x in range(2, 14, 4):
        d.rectangle([x, 5, x + 1, 6], fill=DARK)
    d.rectangle([0, 4, 15, 4], fill=STEEL_L)

    band(8, 12)
    d.rectangle([1, 9, 14, 10], fill=STEEL_D)
    d.rectangle([4, 9, 11, 10], fill=DARK)
    d.rectangle([5, 9, 10, 10], fill=shade(accent, 0.85))
    d.rectangle([7, 9, 8, 10], fill=shade(accent, 1.3))
    for x in (2, 13):
        d.point((x, 9), fill=BOLT)
        d.point((x, 10), fill=BOLT)

    band(12, 14)
    for x in range(1, 15, 3):
        d.point((x, 13), fill=DARK)

    d.rectangle([0, 14, 15, 15], fill=DARK)
    d.rectangle([1, 14, 14, 14], fill=STEEL_D)

    img.save(os.path.join(ASSETS, "textures/block", f"{name}.png"))


HEAD_BOXES = [
    (0, 0, 8, 4, 8), (0, 12, 5, 1, 5), (0, 18, 1.4, 1.4, 5.2),
    (14, 18, 1.4, 1.4, 5.2), (20, 25, 1.5, 2.5, 3), (0, 26, 3.5, 2, 0.8),
    (10, 26, 0.6, 2.4, 3.6),
]

DRONE_BOXES = [
    (0, 0, 6, 4, 9), (0, 13, 4, 2, 7), (30, 13, 3, 1, 5), (0, 18, 1, 3, 2.5),
    (8, 18, 1, 3, 2.5), (22, 18, 3, 2, 1), (40, 0, 3, 2, 3.5),
    (54, 0, 1.5, 1.5, 3), (54, 5, 1, 1, 0.6), (30, 0, 1, 1, 4),
    (30, 6, 1, 1, 4), (0, 22, 9, 0.5, 1), (0, 26, 9, 0.5, 1),
    (20, 22, 1.5, 1, 1.5), (20, 26, 1.5, 1, 1.5),
]


def paint_box(img, u0, v0, w, h, dp, body, accent, rng):
    """Standard cube UV layout at texOffs (u0,v0), dims w/h/d in model px.
    Top face at (u0+d,v0), bottom at (u0+d+w,v0), side row at v0+d with
    columns [d][w][d][w]."""
    d = ImageDraw.Draw(img)
    uw, uh, ud = float(w), float(h), float(dp)

    def R(x0, y0, x1, y1, c):
        a, b = int(u0 + x0), int(v0 + y0)
        cc, dd = int(u0 + x1) - 1, int(v0 + y1) - 1
        if cc < a or dd < b:
            return
        d.rectangle([a, b, cc, dd], fill=c)

    R(ud, 0, ud + uw, ud, shade(body, 1.18))
    R(ud + uw, 0, 2 * ud + uw, ud, shade(body, 0.68))
    cols = ((0, ud, 0.90), (ud, ud + uw, 1.0), (ud + uw, 2 * ud + uw, 0.86),
            (2 * ud + uw, 2 * ud + 2 * uw, 0.94))
    for (cx0, cx1, k) in cols:
        R(cx0, ud, cx1, ud + uh, shade(body, k))
    x0i, y0i = int(u0), int(v0)
    x1i = int(u0 + 2 * ud + 2 * uw)
    y1i = int(v0 + ud + uh)
    d.rectangle([x0i, y0i, x1i - 1, y1i - 1], outline=(18, 22, 26, 255))
    if uw > 5 and uh > 3:
        for (bx, by) in [(x0i + 1, y0i + 1), (x1i - 2, y0i + 1)]:
            d.point((bx, by), fill=BOLT)
    if accent and uh >= 3 and uw >= 3:
        mid = y0i + int(ud) + int(uh) // 2
        d.rectangle([x0i + int(ud) + 1, mid, x0i + int(ud + uw) - 2, mid],
                    fill=shade(accent, 0.9))
    rng.random()


def entity_sheet(fname, boxes, body, accent):
    img = Image.new("RGBA", (32, 32), (0, 0, 0, 0)) if fname == "turret_head" \
        else Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    rng = random.Random(fname)
    for (u0, v0, w, h, dp) in boxes:
        paint_box(img, u0, v0, w, h, dp, body, accent, rng)
    img.save(os.path.join(ASSETS, "textures/entity", f"{fname}.png"))


def main():
    repair_model_sheets()
    for name, accent in ACCENTS.items():
        if name.startswith("block/"):
            turret_block(name.split("/")[1], accent)
    entity_sheet("turret_head", HEAD_BOXES, STEEL, (255, 255, 255))
    entity_sheet("turret_drone", DRONE_BOXES, STEEL, (103, 232, 249))
    print("v0.22.1 texture rework done")


if __name__ == "__main__":
    main()
