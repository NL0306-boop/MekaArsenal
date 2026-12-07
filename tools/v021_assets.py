#!/usr/bin/env python3
"""v0.21.0 assets: antimatter slug, antimatter shield module, efficiency unit
module, chlorine gas grenade + forked-barrel railgun model rework."""
import json
import os
import random

from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
TEX = os.path.join(ROOT, "src/main/resources/assets/mekaarsenal/textures")
ITEM = os.path.join(TEX, "item")
MODELS = os.path.join(ROOT, "src/main/resources/assets/mekaarsenal/models/item")

DARK = (27, 36, 43, 255)
STEEL = (62, 76, 88, 255)
STEEL_L = (90, 106, 118, 255)
STEEL_D = (44, 54, 64, 255)
SILVER = (199, 207, 214, 255)
SILVER_D = (152, 164, 173, 255)
VENT = (12, 16, 20, 255)
VIOLET = (224, 179, 255, 255)
VIOLET_D = (156, 108, 204, 255)
VIOLET_DD = (104, 64, 148, 255)
WHITE = (244, 246, 250, 255)
GREEN = (140, 255, 106, 255)
GREEN_D = (74, 158, 60, 255)
GREEN_DD = (44, 100, 38, 255)
OLIVE = (86, 96, 70, 255)
OLIVE_D = (64, 74, 54, 255)
CYAN = (103, 232, 249, 255)


def rect(d, x0, y0, x1, y1, c):
    d.rectangle([x0, y0, x1 - 1, y1 - 1], fill=c)


def slug():
    """16x16 antimatter slug: dark casing, violet-white glowing core."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    rect(d, 2, 6, 14, 10, STEEL_D)
    rect(d, 3, 7, 13, 9, DARK)
    rect(d, 4, 7, 12, 9, VIOLET_D)
    rect(d, 5, 7, 11, 9, VIOLET)
    rect(d, 6, 7, 10, 9, WHITE)
    rect(d, 2, 6, 3, 10, SILVER)
    rect(d, 12, 6, 14, 10, VIOLET_DD)
    rect(d, 13, 4, 15, 7, STEEL)
    rect(d, 13, 9, 15, 12, STEEL)
    rect(d, 14, 5, 15, 6, STEEL_L)
    rect(d, 14, 10, 15, 11, STEEL_L)
    d.point((5, 7), WHITE)
    d.point((11, 8), WHITE)
    img.save(os.path.join(ITEM, "antimatter_slug.png"))


def module_base():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    PLATE = (208, 212, 216, 255)
    PLATE_L = (236, 240, 244, 255)
    PLATE_DD = (108, 114, 120, 255)
    INSET = (38, 42, 46, 255)
    for y in range(2, 14):
        for x in range(2, 14):
            px[x, y] = PLATE
    for x in range(2, 14):
        px[x, 2] = PLATE_L
        px[x, 13] = PLATE_DD
    for y in range(2, 14):
        px[2, y] = PLATE_L
        px[13, y] = PLATE_DD
    for (x, y) in [(3, 3), (12, 3), (3, 12), (12, 12)]:
        px[x, y] = PLATE_DD
    for y in range(5, 11):
        for x in range(4, 12):
            px[x, y] = INSET
    return img


def module_shield():
    img = module_base()
    px = img.load()
    for y in range(5, 11):
        for x in range(4, 12):
            px[x, y] = (0, 0, 0, 0)
    d = ImageDraw.Draw(img)
    d.ellipse([5, 4, 11, 12], outline=VIOLET, fill=VIOLET_DD)
    d.ellipse([6, 5, 10, 11], outline=VIOLET)
    px[8, 7] = WHITE
    px[8, 8] = VIOLET
    for (x, y) in [(5, 9), (11, 9), (7, 4), (9, 4)]:
        px[x, y] = VIOLET_D
    img.save(os.path.join(ITEM, "module_antimatter_shield.png"))


def module_efficiency():
    img = module_base()
    px = img.load()
    for x in range(5, 11):
        px[x, 6] = CYAN
        px[x, 7] = CYAN
    for k in range(3):
        px[6 + k, 8 + k] = CYAN
        px[9 - k, 8 + k] = CYAN
    for x in range(6, 10):
        px[x, 11] = GREEN_D
        px[x, 10] = GREEN
    px[7, 5] = SILVER
    px[8, 5] = SILVER
    img.save(os.path.join(ITEM, "module_efficiency_unit.png"))


def gas_grenade():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    rect(d, 5, 4, 11, 14, OLIVE)
    rect(d, 5, 4, 11, 5, OLIVE_D)
    rect(d, 5, 8, 11, 9, GREEN)
    rect(d, 5, 12, 11, 13, GREEN_DD)
    rect(d, 7, 2, 9, 4, STEEL)
    rect(d, 7, 2, 9, 3, STEEL_L)
    px = img.load()
    px[4, 6] = SILVER
    px[4, 7] = SILVER_D
    px[12, 6] = SILVER
    px[12, 7] = SILVER_D
    for x in range(6, 10, 2):
        px[x, 10] = (30, 38, 30, 255)
        px[x, 11] = (30, 38, 30, 255)
    rng = random.Random(11)
    for _ in range(10):
        x = rng.randint(3, 12)
        y = rng.randint(2, 4)
        if img.getpixel((x, y))[3] == 0:
            px[x, y] = (150, 200, 130, 140)
    img.save(os.path.join(ITEM, "gas_grenade.png"))


def box_el(frm, to, uv):
    faces = {}
    for face in ("up", "down", "north", "south", "east", "west"):
        faces[face] = {"uv": list(uv), "texture": "#0"}
    return {"from": list(frm), "to": list(to), "faces": faces}


REMOVE = {
    (9.2, 6.4, 6.9, 13.8, 9.6, 9.1),
    (13.8, 5.9, 6.3, 15.3, 10.1, 9.7),
    (15.3, 6.7, 6.9, 15.8, 9.3, 9.1),
    (10.0, 6.6, 6.72, 10.4, 9.4, 6.92),
    (11.6, 6.6, 6.72, 12.0, 9.4, 6.92),
    (13.0, 6.6, 6.72, 13.4, 9.4, 6.92),
    (10.0, 6.6, 9.08, 10.4, 9.4, 9.28),
    (11.6, 6.6, 9.08, 12.0, 9.4, 9.28),
    (13.0, 6.6, 9.08, 13.4, 9.4, 9.28),
}

PRONGS = [
    ((9.2, 9.0, 7.4), (15.3, 9.7, 8.6), (8, 12, 16, 13)),
    ((9.2, 6.3, 7.4), (15.3, 7.0, 8.6), (8, 12, 16, 13)),
    ((13.8, 9.0, 6.8), (15.3, 10.1, 9.2), (8, 4, 12, 8)),
    ((13.8, 5.9, 6.8), (15.3, 7.0, 9.2), (8, 4, 12, 8)),
    ((15.3, 8.9, 7.2), (15.8, 9.6, 8.8), (0, 12, 8, 13)),
    ((15.3, 6.4, 7.2), (15.8, 7.1, 8.8), (0, 12, 8, 13)),
    ((15.8, 8.6, 6.9), (16.7, 9.8, 9.1), (8, 12, 16, 13)),
    ((15.8, 6.2, 6.9), (16.7, 7.4, 9.1), (8, 12, 16, 13)),
    ((16.7, 8.4, 6.7), (17.0, 10.0, 9.3), (0, 12, 8, 13)),
    ((16.7, 6.0, 6.7), (17.0, 7.6, 9.3), (0, 12, 8, 13)),
]


def fork_railgun(name):
    path = os.path.join(MODELS, name)
    if not os.path.exists(path):
        return
    with open(path) as f:
        model = json.load(f)
    kept = []
    for el in model["elements"]:
        key = tuple(float(v) for v in el["from"]) + tuple(float(v) for v in el["to"])
        if key in REMOVE:
            continue
        kept.append(el)
    for frm, to, uv in PRONGS:
        kept.append(box_el(frm, to, uv))
    model["elements"] = kept
    with open(path, "w") as f:
        json.dump(model, f, indent=2)


def write_item_model(name, texture):
    model = {"parent": "minecraft:item/generated", "textures": {"layer0": f"mekaarsenal:item/{texture}"}}
    with open(os.path.join(MODELS, f"{name}.json"), "w") as f:
        json.dump(model, f, indent=2)


def main():
    slug()
    module_shield()
    module_efficiency()
    gas_grenade()
    fork_railgun("railgun.json")
    fork_railgun("railgun_loaded.json")
    write_item_model("antimatter_slug", "antimatter_slug")
    write_item_model("gas_grenade", "gas_grenade")
    write_item_model("module_antimatter_shield", "module_antimatter_shield")
    write_item_model("module_efficiency_unit", "module_efficiency_unit")
    print("v0.21.0 assets done")


if __name__ == "__main__":
    main()
