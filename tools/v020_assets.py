#!/usr/bin/env python3
"""v0.20.0 assets: chemical sprayer + antimatter rifle 3D model sheets (32x32
multi-zone, Mekanism palette), gas filter module icon, item model JSONs."""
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
GRIP = (16, 21, 26, 255)
VENT = (12, 16, 20, 255)
GREEN = (140, 255, 106, 255)
GREEN_D = (74, 158, 60, 255)
GREEN_DD = (44, 100, 38, 255)
VIOLET = (224, 179, 255, 255)
VIOLET_D = (156, 108, 204, 255)
VIOLET_DD = (104, 64, 148, 255)
WHITE = (244, 246, 250, 255)


def rect(d, x0, y0, x1, y1, c):
    d.rectangle([x0, y0, x1 - 1, y1 - 1], fill=c)


def noise(img, x0, y0, x1, y1, amount=5, seed=7):
    rng = random.Random(seed)
    for y in range(y0, y1):
        for x in range(x0, x1):
            p = img.getpixel((x, y))
            if p[3] == 0:
                continue
            n = rng.randint(-amount, amount)
            img.putpixel((x, y), (max(0, min(255, p[0] + n)), max(0, min(255, p[1] + n)),
                                  max(0, min(255, p[2] + n)), p[3]))


def steel_panel(d, x0, y0, x1, y1, base=STEEL):
    rect(d, x0, y0, x1, y1, base)
    rect(d, x0, y0, x1, y0 + 1, STEEL_L)
    rect(d, x0, y1 - 1, x1, y1, STEEL_D)
    for x in range(x0 + 2, x1 - 2, 3):
        rect(d, x, y0 + 2, x + 1, y1 - 2, STEEL_D)


def zone_body_sprayer(d):
    """(0,0)-(8,8): dark steel receiver with green accents."""
    steel_panel(d, 0, 0, 8, 8, DARK)
    rect(d, 1, 3, 7, 4, STEEL)
    rect(d, 1, 6, 7, 7, GREEN_D)
    d.point((1, 6), GREEN)
    d.point((6, 6), GREEN)


def zone_tank(d):
    """(8,0)-(16,8): chlorine canister tank with liquid window."""
    rect(d, 8, 0, 16, 8, GREEN_DD)
    rect(d, 9, 1, 15, 6, GREEN_D)
    rect(d, 9, 1, 15, 2, (106, 200, 90, 255))
    rect(d, 10, 3, 13, 5, GREEN)
    rect(d, 8, 0, 16, 1, SILVER)
    rect(d, 8, 7, 16, 8, SILVER_D)
    d.point((9, 2), WHITE)


def zone_nozzle(d):
    """(16,0)-(24,8): steel barrel with vents."""
    steel_panel(d, 16, 0, 24, 8, STEEL)
    for x in range(18, 23, 2):
        rect(d, x, 3, x + 1, 5, VENT)


def zone_tip(d):
    """(24,0)-(32,8): nozzle tip ring with green glow."""
    rect(d, 24, 0, 32, 8, STEEL_D)
    rect(d, 25, 1, 31, 7, DARK)
    rect(d, 26, 2, 30, 6, STEEL)
    rect(d, 27, 3, 29, 5, GREEN)


def zone_grip(d):
    """(0,8)-(8,16): dark grip texture."""
    rect(d, 0, 8, 8, 16, GRIP)
    for y in range(10, 15, 2):
        rect(d, 1, y, 7, y + 1, (30, 38, 46, 255))


def sheet_sprayer():
    img = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    zone_body_sprayer(d)
    zone_tank(d)
    zone_nozzle(d)
    zone_tip(d)
    zone_grip(d)
    noise(img, 0, 0, 32, 16)
    img.save(os.path.join(ITEM, "chemical_sprayer_model.png"))
    return img


def sheet_rifle():
    img = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    # body (0,0)-(8,8)
    steel_panel(d, 0, 0, 8, 8, DARK)
    rect(d, 1, 2, 7, 3, STEEL)
    rect(d, 1, 6, 7, 7, VIOLET_DD)
    d.point((1, 6), VIOLET)
    d.point((6, 6), VIOLET)
    # barrel (8,0)-(16,8)
    steel_panel(d, 8, 0, 16, 8, STEEL)
    for x in range(10, 15, 2):
        rect(d, x, 3, x + 1, 5, VENT)
    # muzzle (16,0)-(24,8)
    rect(d, 16, 0, 24, 8, STEEL_D)
    rect(d, 17, 1, 23, 7, DARK)
    rect(d, 18, 2, 22, 6, STEEL)
    rect(d, 19, 3, 21, 5, VIOLET)
    # glow core (24,0)-(32,8): white-violet energy cell
    rect(d, 24, 0, 32, 8, VIOLET_DD)
    rect(d, 25, 1, 31, 7, VIOLET_D)
    rect(d, 26, 2, 30, 6, VIOLET)
    rect(d, 27, 3, 29, 5, WHITE)
    # grip (0,8)-(8,16)
    rect(d, 0, 8, 8, 16, GRIP)
    for y in range(10, 15, 2):
        rect(d, 1, y, 7, y + 1, (30, 38, 46, 255))
    noise(img, 0, 0, 32, 16)
    img.save(os.path.join(ITEM, "antimatter_rifle_model.png"))
    return img


def module_gas_filter():
    """Mekanism-style silver module plate with green filter grille icon."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    PLATE = (208, 212, 216, 255)
    PLATE_L = (236, 240, 244, 255)
    PLATE_D = (150, 156, 162, 255)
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
    # green filter canister with grille lines
    rect_on = lambda x0, y0, x1, y1, c: [px.__setitem__((x, y), c)
                                         for y in range(y0, y1) for x in range(x0, x1)]
    rect_on(5, 5, 11, 6, GREEN_D)
    rect_on(5, 6, 11, 10, GREEN)
    rect_on(5, 10, 11, 11, GREEN_DD)
    for x in range(6, 11, 2):
        rect_on(x, 6, x + 1, 10, GREEN_DD)
    rect_on(6, 7, 7, 8, WHITE)
    img.save(os.path.join(ITEM, "module_gas_filter.png"))
    return img


def box(fx0, fy0, fz0, fx1, fy1, fz1, uv):
    faces = {}
    for face in ("up", "down", "north", "south", "east", "west"):
        faces[face] = {"uv": list(uv), "texture": "#0"}
    return {"from": [fx0, fy0, fz0], "to": [fx1, fy1, fz1], "faces": faces}


def write_model(name, texture, boxes):
    with open(os.path.join(MODELS, "grenade_launcher.json")) as f:
        template = json.load(f)
    model = {
        "textures": {"0": f"mekaarsenal:item/{texture}", "particle": f"mekaarsenal:item/{texture}"},
        "elements": [box(*b[:-1], b[-1]) for b in boxes],
        "display": template["display"],
    }
    with open(os.path.join(MODELS, f"{name}.json"), "w") as f:
        json.dump(model, f, indent=2)


def main():
    sheet_sprayer()
    sheet_rifle()
    module_gas_filter()
    write_model("chemical_sprayer", "chemical_sprayer_model", [
        (0.5, 6.4, 6.8, 6.0, 9.8, 9.2, [0, 0, 8, 8]),
        (1.5, 9.8, 6.8, 5.5, 12.6, 9.2, [8, 0, 16, 8]),
        (6.0, 7.4, 7.3, 13.0, 8.8, 8.7, [16, 0, 24, 8]),
        (13.0, 6.9, 6.9, 15.4, 9.3, 9.1, [24, 0, 32, 8]),
        (1.0, 3.0, 7.0, 4.0, 6.4, 9.0, [0, 8, 8, 16]),
    ])
    write_model("antimatter_rifle", "antimatter_rifle_model", [
        (0.5, 7.0, 7.0, 8.0, 10.2, 9.4, [0, 0, 8, 8]),
        (8.0, 7.8, 7.6, 14.6, 9.0, 8.8, [8, 0, 16, 8]),
        (14.6, 7.2, 7.2, 16.0, 9.6, 9.2, [16, 0, 24, 8]),
        (3.0, 10.2, 7.4, 7.0, 11.6, 9.0, [24, 0, 32, 8]),
        (1.2, 3.6, 7.2, 3.8, 7.0, 9.0, [0, 8, 8, 16]),
    ])
    print("v0.20.0 assets done")


if __name__ == "__main__":
    main()
