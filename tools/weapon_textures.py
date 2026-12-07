#!/usr/bin/env python3
"""Regenerates multi-part weapon model textures in the Mekanism palette.

Each 32x32 rifle sheet is a part library: body / frame / barrel / magazine /
energy cell / rail zones are drawn as clearly separated materials so the 3D
model reads as a multi-part weapon. Per-weapon accent color follows the beam
color (plasma cyan, railgun red, gauss orange, launcher lime).
"""
import math
import os
import random

from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ITEM = os.path.join(ROOT, "src/main/resources/assets/mekaarsenal/textures/item")
MINIGUN = os.path.join(ITEM, "minigun")

# Mekanism palette
DARK = (27, 36, 43)        # dark steel body
STEEL = (62, 76, 88)       # steel plating
STEEL_L = (90, 106, 118)   # light steel edge
SILVER = (199, 207, 214)   # refined silver
SILVER_D = (152, 164, 173) # silver shade
GRIP = (16, 21, 26)        # rubber grip
VENT = (12, 16, 20)        # vent slots / deep shadow


def hx(rgb):
    return (rgb[0], rgb[1], rgb[2], 255)


def shade(c, f):
    return (max(0, min(255, int(c[0] * f))), max(0, min(255, int(c[1] * f))),
            max(0, min(255, int(c[2] * f))), 255)


def px(d, x, y, c):
    d.point((x, y), fill=c)


def rect(d, x0, y0, x1, y1, c):
    d.rectangle([x0, y0, x1 - 1, y1 - 1], fill=c)


def noise(img, x0, y0, x1, y1, base, amount=6, seed=7):
    rnd = random.Random(seed)
    for y in range(y0, y1):
        for x in range(x0, x1):
            n = rnd.randint(-amount, amount)
            p = img.getpixel((x, y))
            img.putpixel((x, y), (
                max(0, min(255, p[0] + n)), max(0, min(255, p[1] + n)),
                max(0, min(255, p[2] + n)), p[3]))


def glow_column(d, x, y0, y1, accent):
    """Vertical emissive cell: white core, accent halo, dark housing."""
    rect(d, x, y0, x + 1, y1, shade(DARK, 0.8))
    px(d, x, y0, shade(accent, 0.55))
    px(d, x, y1 - 1, shade(accent, 0.55))


def body_zone(d, accent):
    """(0,0)-(8,8) main receiver: dark steel + silver frame + accent seam."""
    rect(d, 0, 0, 8, 8, DARK)
    rect(d, 0, 0, 8, 1, STEEL_L)
    rect(d, 0, 7, 8, 8, shade(DARK, 0.7))
    rect(d, 0, 0, 1, 8, STEEL)
    rect(d, 7, 0, 8, 8, shade(DARK, 0.8))
    rect(d, 1, 2, 7, 3, STEEL)
    px(d, 2, 5, accent)
    px(d, 3, 5, shade(accent, 0.7))
    px(d, 1, 1, SILVER_D)
    px(d, 6, 1, SILVER_D)


def receiver_zone(d, accent):
    """(8,4)-(12,8) receiver plate with glow slit."""
    rect(d, 8, 4, 12, 8, STEEL)
    rect(d, 8, 4, 12, 5, STEEL_L)
    rect(d, 8, 7, 12, 8, shade(STEEL, 0.7))
    rect(d, 9, 5, 10, 7, DARK)
    px(d, 9, 6, accent)
    px(d, 10, 5, SILVER_D)
    rect(d, 11, 4, 12, 8, shade(STEEL, 0.85))


def cell_zone(d, accent):
    """(4,8)-(7,11) emissive energy cell."""
    rect(d, 4, 8, 7, 11, shade(DARK, 0.85))
    rect(d, 5, 9, 6, 10, accent)
    px(d, 5, 9, (255, 255, 255, 255) if accent[0] > 200 else shade(accent, 1.5))


def accent_stripe(d, accent):
    """(7,8)-(11,9) accent stripe."""
    rect(d, 7, 8, 11, 9, shade(accent, 0.8))
    px(d, 8, 8, accent)


def grip_zone(d):
    """(0,8)-(4,12) rubber grip with diagonal texture."""
    rect(d, 0, 8, 4, 12, GRIP)
    for i in range(4):
        px(d, 1 + i, 9 + (i % 2), shade(GRIP, 2.2))
        px(d, 2 + i, 10 + (i % 2), shade(GRIP, 1.6))


def rail_zone(d, y0, dark=False):
    base = SILVER_D if dark else SILVER
    rect(d, 0, y0, 8, y0 + 1, base)
    px(d, 3, y0, shade(base, 0.6))
    px(d, 4, y0, shade(base, 0.6))


def barrel_zone(d, accent):
    """(8,12)-(16,16) barrel block with vents + muzzle."""
    rect(d, 8, 12, 16, 13, DARK)
    for x in range(9, 15, 2):
        px(d, x, 12, STEEL_L)
    rect(d, 8, 13, 16, 16, shade(STEEL, 0.9))
    rect(d, 8, 13, 16, 14, STEEL_L)
    for x in range(9, 15, 3):
        rect(d, x, 14, x + 1, 15, VENT)
    rect(d, 15, 13, 16, 16, SILVER_D)


def magazine_zone(d, accent):
    """(9,17)-(13,21) detachable magazine part."""
    rect(d, 9, 17, 13, 21, DARK)
    rect(d, 9, 17, 13, 18, STEEL)
    rect(d, 9, 20, 13, 21, SILVER_D)
    rect(d, 10, 18, 12, 20, shade(accent, 0.85))
    px(d, 10, 18, shade(accent, 1.6))
    px(d, 11, 19, VENT)


def small_plate(d, x0, y0, w, h, seed):
    rect(d, x0, y0, x0 + w, y0 + h, SILVER)
    rect(d, x0, y0 + h - 1, x0 + w, y0 + h, SILVER_D)
    px(d, x0 + w - 2, y0 + 1, shade(SILVER_D, 0.7))
    noise(_IMG, x0, y0, x0 + w, y0 + h, SILVER, 4, seed)


IMG = None


def sheet(accent):
    """32x32 multi-part sheet shared by plasma rifle / railgun / gauss shotgun."""
    global _IMG
    img = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    _IMG = img
    body_zone(d, accent)
    # (8,0)-(16,4) plain band
    for y in range(0, 4):
        f = 1.10 - 0.30 * y / 3.0
        rect(d, 8, y, 16, y + 1, shade(STEEL, f))
    noise(img, 8, 0, 16, 4, STEEL, 5, 11)
    rect(d, 8, 0, 16, 1, STEEL_L)
    receiver_zone(d, accent)
    small_plate(d, 11, 8, 2, 2, 21)
    cell_zone(d, accent)
    accent_stripe(d, accent)
    grip_zone(d)
    rail_zone(d, 12, dark=False)
    rail_zone(d, 13, dark=True)
    barrel_zone(d, accent)
    magazine_zone(d, accent)
    small_plate(d, 16, 0, 2, 2, 31)
    return img


def grenade_launcher_sheet(accent):
    """32x32, four 8x8 zones: drum / body / barrel / grip."""
    img = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    # zone 1 (0,0): drum — revolver cylinder, dark steel with 4 chambers
    rect(d, 0, 0, 8, 8, DARK)
    rect(d, 1, 1, 7, 7, STEEL)
    rect(d, 0, 0, 8, 1, STEEL_L)
    for cx, cy in ((2, 2), (5, 2), (2, 5), (5, 5)):
        rect(d, cx, cy, cx + 1, cy + 1, VENT)
    px(d, 3, 3, accent)
    # zone 2 (8,0): body — receiver with accent seam + silver frame
    rect(d, 8, 0, 16, 8, DARK)
    rect(d, 8, 0, 16, 1, STEEL_L)
    rect(d, 8, 2, 16, 3, STEEL)
    rect(d, 8, 5, 16, 6, shade(STEEL, 0.8))
    rect(d, 10, 3, 14, 5, shade(accent, 0.9))
    px(d, 10, 3, shade(accent, 1.5))
    rect(d, 8, 7, 16, 8, shade(DARK, 0.7))
    px(d, 9, 1, SILVER_D)
    px(d, 14, 1, SILVER_D)
    # zone 3 (16,0): barrel — heavy tube with muzzle ring
    for y in range(0, 8):
        f = 1.12 - 0.28 * y / 7.0
        rect(d, 16, y, 24, y + 1, shade(STEEL, f))
    rect(d, 16, 2, 24, 4, VENT)
    rect(d, 22, 0, 24, 8, SILVER_D)
    rect(d, 22, 2, 24, 4, shade(VENT, 1.2))
    # zone 4 (24,0): grip — rubber + silver baseplate
    rect(d, 24, 0, 32, 8, GRIP)
    for i in range(4):
        px(d, 25 + i, 2 + (i % 2), shade(GRIP, 2.4))
    rect(d, 24, 7, 32, 8, SILVER_D)
    noise(img, 24, 0, 32, 7, GRIP, 5, 41)
    return img


def minigun_sheet(accent):
    """64x64 multi-part sheet for minigun body + barrels."""
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    # (0,0) receiver main
    rect(d, 0, 0, 8, 8, DARK)
    rect(d, 0, 0, 8, 1, STEEL_L)
    rect(d, 1, 2, 7, 4, STEEL)
    rect(d, 2, 5, 6, 7, shade(accent, 0.9))
    px(d, 2, 5, shade(accent, 1.5))
    px(d, 1, 1, SILVER_D)
    px(d, 6, 6, SILVER_D)
    # (16,0) barrel housing front: steel + vents
    for y in range(0, 8):
        f = 1.10 - 0.26 * y / 7.0
        rect(d, 16, y, 24, y + 1, shade(STEEL, f))
    for y in (1, 4, 6):
        rect(d, 17, y, 22, y + 1, VENT)
    rect(d, 22, 0, 24, 8, SILVER_D)
    # (32,0) rear housing / handle
    rect(d, 32, 0, 40, 8, DARK)
    rect(d, 32, 0, 40, 1, STEEL_L)
    rect(d, 34, 2, 38, 6, GRIP)
    px(d, 35, 3, shade(GRIP, 2.2))
    rect(d, 32, 7, 40, 8, shade(DARK, 0.7))
    # (48,0,8,2) top rail
    rect(d, 48, 0, 56, 2, SILVER)
    px(d, 51, 0, SILVER_D)
    px(d, 52, 0, SILVER_D)
    # (48,0,4,16) barrel strip (vertical): steel cylinder with bands
    for y in range(0, 16):
        f = 1.12 - 0.34 * y / 15.0
        rect(d, 48, y, 52, y + 1, shade(STEEL, f))
    for y in (3, 7, 11, 14):
        rect(d, 48, y, 52, y + 1, shade(DARK, 0.9))
    # (0,16) left plate + (0,32) left plate glow
    rect(d, 0, 16, 4, 24, STEEL)
    rect(d, 0, 16, 4, 17, STEEL_L)
    rect(d, 0, 32, 4, 40, shade(DARK, 0.9))
    rect(d, 1, 34, 3, 38, shade(accent, 0.85))
    px(d, 1, 34, shade(accent, 1.5))
    # (16,16) top rail long
    rect(d, 16, 16, 24, 20, SILVER_D)
    rect(d, 16, 16, 24, 17, SILVER)
    for x in range(17, 23, 2):
        px(d, x, 18, shade(SILVER_D, 0.65))
    # (32,16) small plate
    rect(d, 32, 16, 36, 20, SILVER)
    rect(d, 32, 19, 36, 20, SILVER_D)
    # (32,32) ammo feed with accent stripes
    rect(d, 32, 32, 36, 40, DARK)
    for y in range(33, 39, 2):
        rect(d, 33, y, 35, y + 1, shade(accent, 0.8))
    # (48,16)/(48,32) details
    rect(d, 48, 16, 52, 20, STEEL)
    rect(d, 48, 19, 52, 20, shade(STEEL, 0.7))
    rect(d, 48, 32, 52, 36, SILVER_D)
    rect(d, 48, 32, 52, 33, SILVER)
    # (48,48) barrel end caps
    rect(d, 48, 48, 52, 52, DARK)
    rect(d, 48, 48, 52, 49, STEEL_L)
    rect(d, 49, 50, 51, 52, VENT)
    noise(img, 0, 0, 64, 64, STEEL, 3, 55)
    return img


def attachment_collimator():
    """32x32 reflex (red dot) sight: dark housing, glass window, red dot."""
    img = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    base = DARK
    # frame
    rect(d, 4, 8, 28, 24, base)
    rect(d, 4, 8, 28, 10, STEEL_L)
    rect(d, 4, 22, 28, 24, shade(base, 0.7))
    rect(d, 4, 8, 6, 24, STEEL)
    rect(d, 26, 8, 28, 24, STEEL)
    # inner window (cut out)
    rect(d, 8, 11, 24, 21, (8, 12, 16, 255))
    # glass tint
    for y in range(11, 21):
        for x in range(8, 24):
            if (x + y) % 7 == 0:
                img.putpixel((x, y), (120, 200, 220, 70))
    # red dot emitter (centered in window 8..23 / 11..20)
    dot = (255, 64, 64, 255)
    rect(d, 15, 15, 18, 18, dot)
    px(d, 14, 16, shade(dot, 0.6))
    px(d, 18, 16, shade(dot, 0.6))
    px(d, 16, 14, shade(dot, 0.6))
    px(d, 16, 18, shade(dot, 0.6))
    # mount rail bottom
    rect(d, 12, 24, 20, 27, SILVER_D)
    rect(d, 12, 24, 20, 25, SILVER)
    # small screws
    px(d, 6, 9, SILVER)
    px(d, 26, 9, SILVER)
    noise(img, 4, 8, 28, 10, STEEL, 4, 61)
    return img


def main():
    jobs = {
        "plasma_rifle_model.png": sheet((0, 229, 255)),
        "railgun_model.png": sheet((232, 80, 106)),
        "gauss_shotgun_model.png": sheet((255, 166, 62)),
        "grenade_launcher_model.png": grenade_launcher_sheet((132, 255, 92)),
        "attachment_collimator.png": attachment_collimator(),
    }
    for name, img in jobs.items():
        img.save(os.path.join(ITEM, name))
        print("wrote", name)
    mg = minigun_sheet((0, 229, 255))
    mg.save(os.path.join(MINIGUN, "minigun_model.png"))
    print("wrote minigun_model.png")

    # preview sheet (4x upscale) for visual verification
    prev = Image.new("RGBA", (4 * 32 * 4 + 30, 2 * 32 * 4 + 70), (40, 40, 48, 255))
    x = 5
    for name, img in jobs.items():
        if name == "attachment_collimator.png":
            continue
        up = img.resize((128, 128), Image.NEAREST)
        prev.paste(up, (x, 5), up)
        x += 133
    up = jobs["attachment_collimator.png"].resize((128, 128), Image.NEAREST)
    prev.paste(up, (5, 140), up)
    mgu = mg.resize((128, 128), Image.NEAREST)
    prev.paste(mgu, (140, 140), mgu)
    out = os.path.join(ROOT, "build", "weapon_texture_preview.png")
    os.makedirs(os.path.dirname(out), exist_ok=True)
    prev.save(out)
    print("preview:", out)


if __name__ == "__main__":
    main()
