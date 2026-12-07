#!/usr/bin/env python3
"""v0.19.0 textures: taser, binoculars, long scope, AA cannon turret block,
energy shield overlay - all in the Mekanism palette."""
import math
import os
import random

from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
TEX = os.path.join(ROOT, "src/main/resources/assets/mekaarsenal/textures")
ITEM = os.path.join(TEX, "item")
BLOCK = os.path.join(TEX, "block")
MISC = os.path.join(TEX, "misc")

DARK = (27, 36, 43, 255)
STEEL = (62, 76, 88, 255)
STEEL_L = (90, 106, 118, 255)
SILVER = (199, 207, 214, 255)
SILVER_D = (152, 164, 173, 255)
GRIP = (16, 21, 26, 255)
VENT = (12, 16, 20, 255)
CYAN = (103, 232, 249, 255)
CYAN_D = (38, 132, 150, 255)
YELLOW = (255, 200, 40, 255)
YELLOW_D = (196, 148, 0, 255)


def rect(d, x0, y0, x1, y1, c):
    d.rectangle([x0, y0, x1 - 1, y1 - 1], fill=c)


def noise(img, x0, y0, x1, y1, base, amount=6, seed=7):
    rng = random.Random(seed)
    for y in range(y0, y1):
        for x in range(x0, x1):
            p = img.getpixel((x, y))
            if p[3] == 0:
                continue
            n = rng.randint(-amount, amount)
            img.putpixel((x, y), (max(0, min(255, p[0] + n)), max(0, min(255, p[1] + n)),
                                  max(0, min(255, p[2] + n)), p[3]))


def taser():
    """16x16 handheld electroshocker: dark body, fork electrodes, cyan arc."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    rect(d, 4, 6, 12, 13, DARK)
    rect(d, 4, 6, 12, 7, STEEL_L)
    rect(d, 4, 11, 12, 13, (20, 26, 32, 255))
    rect(d, 6, 13, 9, 15, GRIP)
    for x in range(6, 9):
        d.point((x, 14), STEEL)
    rect(d, 3, 7, 4, 12, STEEL)
    rect(d, 12, 7, 13, 12, STEEL)
    rect(d, 2, 8, 3, 9, SILVER)
    rect(d, 13, 8, 14, 9, SILVER)
    rect(d, 2, 7, 3, 8, CYAN)
    rect(d, 13, 7, 14, 8, CYAN)
    rect(d, 7, 9, 9, 10, CYAN)
    px = img.load()
    px[6, 9] = (180, 250, 255, 255)
    px[9, 9] = (180, 250, 255, 255)
    rect(d, 7, 11, 9, 12, YELLOW_D)
    noise(img, 4, 6, 12, 13, DARK, 5, 11)
    return img


def binoculars():
    """16x16 binoculars: twin dark barrels, cyan lens glass, center hinge."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    rect(d, 1, 4, 6, 13, DARK)
    rect(d, 10, 4, 15, 13, DARK)
    rect(d, 1, 4, 6, 5, STEEL_L)
    rect(d, 10, 4, 15, 5, STEEL_L)
    rect(d, 1, 11, 6, 13, (20, 26, 32, 255))
    rect(d, 10, 11, 15, 13, (20, 26, 32, 255))
    rect(d, 6, 6, 10, 9, STEEL)
    rect(d, 7, 7, 9, 8, VENT)
    rect(d, 2, 6, 5, 9, (10, 30, 38, 255))
    rect(d, 11, 6, 14, 9, (10, 30, 38, 255))
    px = img.load()
    px[3, 7] = CYAN
    px[4, 8] = CYAN_D
    px[12, 7] = CYAN
    px[13, 8] = CYAN_D
    rect(d, 1, 14, 6, 15, GRIP)
    rect(d, 10, 14, 15, 15, GRIP)
    noise(img, 1, 4, 15, 13, DARK, 5, 23)
    return img


def attachment_long_scope():
    """32x32 long-range sniper scope: large tube, big objective lens, cyan optics."""
    img = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    rect(d, 3, 12, 29, 21, DARK)
    rect(d, 3, 12, 29, 13, STEEL_L)
    rect(d, 3, 19, 29, 21, (18, 24, 30, 255))
    rect(d, 3, 12, 5, 21, STEEL)
    rect(d, 27, 12, 29, 21, STEEL)
    rect(d, 6, 14, 26, 19, VENT)
    rect(d, 7, 15, 25, 18, (8, 20, 26, 255))
    for x in range(7, 25):
        t = (x - 7) / 18.0
        c = (int(40 + 60 * (1 - t)), int(120 + 100 * (1 - t)), int(140 + 100 * (1 - t)), 255)
        rect(d, x, 15, x + 1, 18, c)
    rect(d, 23, 15, 25, 18, (200, 250, 255, 255))
    rect(d, 1, 11, 3, 22, STEEL)
    rect(d, 29, 11, 31, 22, STEEL)
    rect(d, 0, 12, 1, 21, SILVER_D)
    rect(d, 31, 12, 32, 21, SILVER_D)
    rect(d, 13, 8, 19, 12, DARK)
    rect(d, 14, 9, 18, 11, STEEL)
    rect(d, 15, 9, 17, 10, CYAN)
    rect(d, 12, 21, 20, 24, SILVER_D)
    rect(d, 12, 21, 20, 22, SILVER)
    rect(d, 10, 22, 12, 26, DARK)
    rect(d, 20, 22, 22, 26, DARK)
    rect(d, 10, 25, 12, 27, STEEL)
    rect(d, 20, 25, 22, 27, STEEL)
    noise(img, 3, 12, 29, 13, STEEL, 4, 41)
    return img


def aa_cannon_turret():
    """16x16 block texture: steel panel with yellow AA accent, cannon breech."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    STEEL = (110, 116, 124, 255)
    STEEL_L = (158, 166, 174, 255)
    STEEL_D = (70, 76, 84, 255)
    DARK = (34, 36, 40, 255)
    rect(d, 0, 0, 16, 16, STEEL)
    for x in range(16):
        d.point((x, 0), STEEL_L)
        d.point((x, 15), DARK)
    for y in range(16):
        d.point((0, y), STEEL_L)
        d.point((15, y), DARK)
    for x in range(1, 15):
        d.point((x, 7), STEEL_D)
        d.point((x, 8), (56, 60, 66, 255))
    rect(d, 2, 10, 14, 13, YELLOW_D)
    for i, x in enumerate(range(2, 14, 4)):
        rect(d, x, 10, x + 2, 13, YELLOW if (i % 2 == 0) else YELLOW_D)
    for x in (3, 5, 9, 11):
        rect(d, x, 2, x + 1, 5, DARK)
        d.point((x, 5), STEEL_D)
    rect(d, 6, 8, 10, 10, DARK)
    rect(d, 7, 8, 9, 9, CYAN_D)
    px = img.load()
    px[7, 8] = CYAN
    px[8, 8] = CYAN
    for (x, y) in [(1, 1), (14, 1), (1, 14), (14, 14), (2, 7), (13, 7)]:
        d.point((x, y), STEEL_L)
    return img


def energy_shield():
    """64x64 radial cyan electric-web shield overlay (used emissive, alpha fades)."""
    size = 64
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    px = img.load()
    c = size / 2.0
    rng = random.Random(97)
    for y in range(size):
        for x in range(size):
            dx = (x + 0.5 - c) / c
            dy = (y + 0.5 - c) / c
            r = math.hypot(dx, dy)
            if r > 1.0:
                continue
            base = (1.0 - r) ** 1.6
            ang = math.atan2(dy, dx)
            web = 0.0
            spokes = math.cos(ang * 6.0) ** 2
            rings = math.cos(r * 16.0 + spokes * 1.4) ** 2
            web = max(web, spokes * max(0.0, 1.0 - r) * 0.9)
            web = max(web, rings * (0.35 + 0.65 * (1.0 - r)))
            flick = rng.random() * 0.10
            a = max(0.0, min(1.0, base * 0.55 + web * 0.55 + flick))
            if a < 0.04:
                continue
            glow = min(1.0, 0.45 + 0.55 * web)
            red = int(40 + 90 * (1.0 - glow))
            green = int(160 + 70 * glow)
            blue = int(200 + 55 * glow)
            px[x, y] = (red, green, blue, int(a * 235))
    return img


def main():
    os.makedirs(MISC, exist_ok=True)
    jobs = {
        os.path.join(ITEM, "taser.png"): taser(),
        os.path.join(ITEM, "binoculars.png"): binoculars(),
        os.path.join(ITEM, "attachment_long_scope.png"): attachment_long_scope(),
        os.path.join(BLOCK, "aa_cannon_turret.png"): aa_cannon_turret(),
        os.path.join(MISC, "energy_shield.png"): energy_shield(),
    }
    for path, img in jobs.items():
        img.save(path)
        print("wrote", os.path.relpath(path, ROOT))

    prev = Image.new("RGBA", (5 * 140 + 5, 160), (40, 40, 48, 255))
    x = 5
    for path, img in jobs.items():
        up = img.resize((128, 128) if img.width == 32 else (128, 128), Image.NEAREST)
        prev.paste(up, (x, 15), up)
        x += 140
    out = os.path.join(ROOT, "build", "v019_texture_preview.png")
    os.makedirs(os.path.dirname(out), exist_ok=True)
    prev.save(out)
    print("preview:", out)


if __name__ == "__main__":
    main()
