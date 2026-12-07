#!/usr/bin/env python3
"""Polish pass v0.15.0: regenerate item/block textures in Mekanism visual style."""
from PIL import Image, ImageDraw
import os

ROOT = os.path.join(os.path.dirname(__file__), "..", "src", "main", "resources", "assets", "mekaarsenal", "textures")
ITEM = os.path.join(ROOT, "item")
BLOCK = os.path.join(ROOT, "block")


def hx(rgb):
    return tuple(rgb)


def shade(c, f):
    return (max(0, min(255, int(c[0] * f))), max(0, min(255, int(c[1] * f))), max(0, min(255, int(c[2] * f))), c[3] if len(c) > 3 else 255)


def solid(c):
    return (c[0], c[1], c[2], 255)


def new(w, h):
    im = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    return im, im.load()


# ---------------------------------------------------------------- suit rocket
def suit_rocket():
    im, px = new(16, 16)
    BODY = (74, 80, 88, 255)        # gunmetal
    BODY_D = shade(BODY, 0.62)
    BODY_L = shade(BODY, 1.45)
    STEEL = (168, 174, 182, 255)
    NOSE = (214, 78, 42, 255)       # warhead red-orange
    NOSE_D = shade(NOSE, 0.6)
    NOSE_L = (255, 138, 92, 255)
    GLOW = (86, 214, 255, 255)      # guidance stripe
    DARK = (32, 34, 38, 255)

    # body column x 6..9, nose top, fins bottom
    # outline / silhouette
    for y in range(1, 15):
        px[6, y] = DARK
        px[9, y] = DARK
    # nose cone (y1..3)
    px[7, 1] = NOSE_L
    px[8, 1] = NOSE_L
    px[7, 2] = NOSE
    px[8, 2] = NOSE
    px[7, 3] = NOSE_D
    px[8, 3] = NOSE_D
    # body (y4..10)
    for y in range(4, 11):
        px[7, y] = BODY_L
        px[8, y] = BODY
    # guidance window
    px[7, 6] = GLOW
    px[8, 6] = GLOW
    px[7, 7] = shade(GLOW, 0.7)
    px[8, 7] = shade(GLOW, 0.7)
    # lower body band (steel)
    for y in (10,):
        px[7, y] = STEEL
        px[8, y] = shade(STEEL, 0.75)
    # nozzle
    px[7, 11] = DARK
    px[8, 11] = DARK
    # fins
    FIN = (150, 62, 38, 255)
    for (x, y) in [(4, 10), (3, 11), (4, 11), (3, 12), (4, 12), (5, 11), (5, 12), (5, 13),
                   (11, 10), (12, 11), (11, 11), (12, 12), (11, 12), (10, 11), (10, 12), (10, 13)]:
        px[x, y] = FIN
    px[4, 10] = shade(FIN, 1.3)
    px[11, 10] = shade(FIN, 1.3)
    px[3, 12] = shade(FIN, 0.7)
    px[12, 12] = shade(FIN, 0.7)
    # exhaust glow
    px[7, 12] = (255, 196, 96, 255)
    px[8, 12] = (255, 150, 60, 255)
    px[7, 13] = (255, 236, 170, 255)
    px[8, 13] = (255, 200, 110, 255)
    im.save(os.path.join(ITEM, "suit_rocket.png"))


# ------------------------------------------------------------ smoke grenades
def smoke_grenade(name, body, band, tall):
    im, px = new(16, 16)
    DARK = (24, 26, 28, 255)
    CAP = (196, 202, 210, 255)
    CAP_D = shade(CAP, 0.6)
    CAP_L = shade(CAP, 1.2)
    y0 = 1 if tall else 4
    y1 = 14 if tall else 12
    width = 5 if tall else 4      # half width around center 7.5
    xL, xR = 8 - width, 7 + width
    # outline
    for y in range(y0, y1 + 1):
        px[xL - 1, y] = DARK
        px[xR + 1, y] = DARK
    for x in range(xL - 1, xR + 2):
        px[x, y0 - 1] = DARK
        px[x, y1 + 1] = DARK
    # body with vertical shading
    for y in range(y0, y1 + 1):
        px[xL, y] = shade(body, 0.78)
        px[xL + 1, y] = body
        px[xL + 2, y] = shade(body, 1.18)
        px[xR - 1, y] = body
        px[xR, y] = shade(body, 0.72)
    # band
    by = (y0 + y1) // 2
    for x in range(xL, xR + 1):
        px[x, by] = band
        px[x, by + 1] = shade(band, 0.75)
    # top cap
    for x in range(xL, xR + 1):
        px[x, y0] = CAP_L
        px[x, y0 + 1] = CAP
    # pin + spoon lever
    px[xR + 1, y0 - 1] = CAP
    px[xR + 2, y0 - 1] = CAP_D
    px[xR + 2, y0] = CAP_D
    px[xR, y0 - 1] = CAP_L
    # bottom rim
    for x in range(xL, xR + 1):
        px[x, y1] = shade(body, 0.55)
    im.save(os.path.join(ITEM, name))


def grenades():
    OLIVE = (96, 104, 76, 255)
    OLIVE_DEEP = (72, 82, 58, 255)
    BAND_GRAY = (150, 156, 164, 255)
    BAND_DARK = (60, 66, 72, 255)
    smoke_grenade("smoke_grenade_small.png", OLIVE, BAND_GRAY, tall=False)
    smoke_grenade("smoke_grenade_large.png", OLIVE_DEEP, BAND_DARK, tall=True)


# ------------------------------------------------------------------- modules
def module_base(px, accent):
    """Mekanism-style silver module plate with dark inset and accent icon."""
    PLATE = (208, 212, 216, 255)
    PLATE_L = (236, 240, 244, 255)
    PLATE_D = (150, 156, 162, 255)
    PLATE_DD = (108, 114, 120, 255)
    INSET = (38, 42, 46, 255)
    for y in range(2, 14):
        for x in range(2, 14):
            px[x, y] = PLATE
    # bevel: light top/left, dark bottom/right
    for x in range(2, 14):
        px[x, 2] = PLATE_L
        px[x, 13] = PLATE_DD
    for y in range(2, 14):
        px[2, y] = PLATE_L
        px[13, y] = PLATE_DD
    # corner screws
    for (x, y) in [(3, 3), (12, 3), (3, 12), (12, 12)]:
        px[x, y] = PLATE_D
        px[x, y] = PLATE_DD
    # inset panel
    for y in range(5, 11):
        for x in range(4, 12):
            px[x, y] = INSET
    return PLATE_D


def module_rockets():
    im, px = new(16, 16)
    d = module_base(px, None)
    ORANGE = (255, 150, 60, 255)
    ORANGE_L = (255, 208, 140, 255)
    # three rocket tips inside the inset
    for i, x0 in enumerate([5, 7, 9]):
        h = 4 if i != 1 else 5
        for k in range(h):
            px[x0, 10 - k] = ORANGE if k else ORANGE_L
        px[x0, 11] = d
    # base line under rockets
    for x in range(5, 10):
        px[x, 10] = shade(ORANGE, 0.55)
    im.save(os.path.join(ITEM, "module_shoulder_rockets.png"))


def module_blades():
    im, px = new(16, 16)
    d = module_base(px, None)
    CYAN = (96, 220, 255, 255)
    CYAN_D = (56, 150, 190, 255)
    # diagonal energy blade
    for k in range(6):
        px[5 + k, 9 - k] = CYAN
        px[5 + k, 8 - k] = CYAN_D if k > 0 else CYAN
    px[4, 10] = (220, 228, 232, 255)
    px[5, 10] = (200, 208, 214, 255)
    px[6, 10] = (180, 188, 194, 255)
    im.save(os.path.join(ITEM, "module_wrist_blades.png"))


# ------------------------------------------------- grenade launcher 32x32
def grenade_launcher():
    im, px = new(32, 32)
    DARK = (26, 28, 30, 255)
    STEEL = (140, 148, 156, 255)
    STEEL_L = (188, 196, 204, 255)
    STEEL_D = (96, 102, 110, 255)
    OLIVE = (94, 102, 74, 255)
    OLIVE_L = shade(OLIVE, 1.25)
    OLIVE_D = shade(OLIVE, 0.68)
    ORANGE = (255, 170, 60, 255)
    CYAN = (96, 220, 255, 255)

    def tile(x0, fill_top, fill_mid, fill_bot, edge=True):
        for y in range(8):
            row = fill_top if y < 2 else (fill_bot if y > 5 else fill_mid)
            for x in range(x0, x0 + 8):
                px[x, y] = row
        if edge:
            for x in range(x0, x0 + 8):
                px[x, 0] = shade(fill_top, 1.15)
                px[x, 7] = DARK
            px[x0, 0] = shade(fill_top, 1.3)
            px[x0 + 7, 0] = shade(fill_top, 0.85)

    # zone 0-8: receiver + grip (steel body with olive grip panel)
    tile(0, STEEL, STEEL, STEEL_D)
    for y in range(3, 8):
        px[2, y] = OLIVE
        px[3, y] = OLIVE_L
        px[4, y] = OLIVE_D
    px[1, 1] = STEEL_L
    # zone 8-16: barrel (steel gradient, dark bore rings, cyan port)
    tile(8, STEEL, STEEL, STEEL_D)
    for y in range(8):
        px[8, y] = shade(STEEL, 1.2)
        px[15, y] = DARK
    px[11, 2] = DARK
    px[12, 2] = DARK
    px[11, 5] = CYAN
    px[12, 5] = shade(CYAN, 0.7)
    # zone 16-24: drum (olive with steel band + rivets)
    tile(16, OLIVE, OLIVE, OLIVE_D)
    for y in range(8):
        px[16, y] = OLIVE_L
        px[23, y] = shade(OLIVE, 0.5)
    for x in range(17, 23):
        px[x, 1] = STEEL
        px[x, 6] = STEEL_D
    for (x, y) in [(18, 3), (21, 3), (18, 5), (21, 5)]:
        px[x, y] = OLIVE_L
    # zone 24-32: muzzle (steel with dark bore, orange ring)
    tile(24, STEEL, STEEL_D, STEEL_D)
    for y in range(8):
        px[31, y] = DARK
    for y in (2, 5):
        for x in range(25, 30):
            px[x, y] = ORANGE if y == 2 else shade(ORANGE, 0.7)
    for x in (27, 28):
        px[x, 3] = DARK
        px[x, 4] = DARK
    im.save(os.path.join(ITEM, "grenade_launcher_model.png"))


# ------------------------------------------------------------- flak turret
def flak_turret():
    im, px = new(16, 16)
    STEEL = (110, 116, 124, 255)
    STEEL_L = (158, 166, 174, 255)
    STEEL_D = (70, 76, 84, 255)
    DARK = (34, 36, 40, 255)
    ORANGE = (255, 179, 0, 255)
    ORANGE_D = (196, 128, 0, 255)
    for y in range(16):
        for x in range(16):
            px[x, y] = STEEL
    # panel bevels
    for x in range(16):
        px[x, 0] = STEEL_L
        px[x, 15] = DARK
    for y in range(16):
        px[0, y] = STEEL_L
        px[15, y] = DARK
    # horizontal plate split
    for x in range(1, 15):
        px[x, 7] = STEEL_D
        px[x, 8] = shade(STEEL_D, 0.8)
    # hazard stripes on lower plate
    for i, x in enumerate(range(2, 14, 3)):
        for y in range(10, 14):
            px[x + (y - 10), y] = ORANGE if (x // 3) % 2 == 0 else ORANGE_D
    # vents on upper plate
    for x in (4, 6, 8, 10):
        px[x, 3] = DARK
        px[x, 4] = DARK
        px[x, 5] = STEEL_D
    # emissive sensor strip
    for x in range(3, 13):
        px[x, 12] = ORANGE
    px[3, 12] = (255, 220, 120, 255)
    px[12, 12] = (255, 220, 120, 255)
    # rivets
    for (x, y) in [(1, 1), (14, 1), (1, 14), (14, 14), (2, 7), (13, 7)]:
        px[x, y] = STEEL_L
    im.save(os.path.join(BLOCK, "flak_turret.png"))


suit_rocket()
grenades()
module_rockets()
module_blades()
grenade_launcher()
flak_turret()
print("textures regenerated")

# preview sheet upscaled for visual inspection
names = ["item/suit_rocket.png", "item/smoke_grenade_small.png", "item/smoke_grenade_large.png",
         "item/module_shoulder_rockets.png", "item/module_wrist_blades.png",
         "item/grenade_launcher_model.png", "block/flak_turret.png"]
scale = 12
imgs = [Image.open(os.path.join(ROOT, n)).convert("RGBA") for n in names]
w = sum(im.width * scale + 8 for im in imgs)
h = max(im.height * scale for im in imgs) + 8
sheet = Image.new("RGBA", (w, h), (60, 60, 64, 255))
x = 4
for im in imgs:
    big = im.resize((im.width * scale, im.height * scale), Image.NEAREST)
    sheet.paste(big, (x, 4), big)
    x += big.width + 8
sheet.save("/tmp/texture_preview.png")
print("preview written")
