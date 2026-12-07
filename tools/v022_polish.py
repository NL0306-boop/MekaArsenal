#!/usr/bin/env python3
"""v0.22.0 texture polish: cleaner shield / efficiency module icons and a
de-noised gas grenade (symmetric wisps instead of random speckles)."""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from PIL import Image, ImageDraw

import v021_assets as base

ROOT = base.ROOT
ITEM = base.ITEM


def module_shield():
    """Heater shield with crisp rim, dark violet field and white core."""
    img = base.module_base()
    px = img.load()
    for y in range(5, 11):
        for x in range(4, 12):
            px[x, y] = (0, 0, 0, 0)
    rim = base.VIOLET_D
    field = base.VIOLET_DD
    gleam = base.VIOLET
    core = base.WHITE
    for x in range(6, 10):
        px[x, 4] = rim
    for y in range(5, 8):
        px[5, y] = rim
        px[10, y] = rim
    px[6, 8] = rim
    px[9, 8] = rim
    px[7, 9] = rim
    px[8, 9] = rim
    for y in range(5, 8):
        for x in range(6, 10):
            px[x, y] = field
    px[7, 8] = field
    px[8, 8] = field
    px[6, 5] = gleam
    px[7, 5] = gleam
    px[7, 6] = core
    px[8, 6] = gleam
    img.save(os.path.join(ITEM, "module_antimatter_shield.png"))


def module_efficiency():
    """Crisp green up-arrow (efficiency) with cyan tip and base bar."""
    img = base.module_base()
    px = img.load()
    for y in range(5, 11):
        for x in range(4, 12):
            px[x, y] = (0, 0, 0, 0)
    green = base.GREEN
    green_d = base.GREEN_D
    tip = base.CYAN
    for x in (7, 8):
        px[x, 5] = tip
    for x in range(6, 10):
        px[x, 6] = green
    for x in range(5, 11):
        px[x, 7] = green
    for x in (7, 8):
        px[x, 8] = green
        px[x, 9] = green
    for x in range(6, 10):
        px[x, 10] = green_d
    px[7, 5] = base.WHITE
    img.save(os.path.join(ITEM, "module_efficiency_unit.png"))


def gas_grenade():
    """Grenade body with a clean green band and symmetric gas wisps."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    base.rect(d, 5, 4, 11, 14, base.OLIVE)
    base.rect(d, 5, 4, 11, 5, base.OLIVE_D)
    base.rect(d, 5, 8, 11, 9, base.GREEN)
    base.rect(d, 5, 12, 11, 13, base.GREEN_DD)
    base.rect(d, 7, 2, 9, 4, base.STEEL)
    base.rect(d, 7, 2, 9, 3, base.STEEL_L)
    px = img.load()
    px[4, 6] = base.SILVER
    px[4, 7] = base.SILVER_D
    px[12, 6] = base.SILVER
    px[12, 7] = base.SILVER_D
    for x in range(6, 10, 2):
        px[x, 10] = (30, 38, 30, 255)
        px[x, 11] = (30, 38, 30, 255)
    px[5, 9] = base.SILVER_D
    px[11, 9] = base.SILVER_D
    wisps = [
        (4, 3, 150), (11, 3, 150),
        (5, 2, 190), (10, 2, 190),
        (6, 1, 140), (9, 1, 140),
        (7, 0, 110), (8, 0, 110),
    ]
    for (x, y, a) in wisps:
        px[x, y] = (150, 210, 130, a)
    img.save(os.path.join(ITEM, "gas_grenade.png"))


def preview():
    names = ["module_antimatter_shield", "module_efficiency_unit", "gas_grenade"]
    scale = 16
    comp = Image.new("RGBA", (len(names) * (16 * scale + 8), 16 * scale), (40, 40, 40, 255))
    for i, n in enumerate(names):
        img = Image.open(os.path.join(ITEM, f"{n}.png")).resize((16 * scale, 16 * scale), Image.NEAREST)
        comp.paste(img, (i * (16 * scale + 8), 0))
    out = os.path.join(ROOT, "build", "v022_polish_preview.png")
    os.makedirs(os.path.dirname(out), exist_ok=True)
    comp.save(out)
    print("preview:", out)


def main():
    module_shield()
    module_efficiency()
    gas_grenade()
    preview()
    print("v0.22.0 polish done")


if __name__ == "__main__":
    main()
