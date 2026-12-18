import os
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, "..", "..", "common", "src", "main", "resources", "assets", "hbs_bundles", "textures", "gui", "bundle_inv.png")

COLORS = ["red", "blue", "green", "purple", "orange"]
TOP_TABS = ["home", "grey"] + COLORS
SLOTS = COLORS + ["locked"]

TOP_TAB_W, TOP_TAB_H = 22, 24
SLOT_V, SLOT_SIZE = 48, 18
SIDE_V, SIDE_W, SIDE_H = 66, 64, 32
HOME_U = 128


def load(name):
    return Image.open(os.path.join(HERE, name)).convert("RGBA")


def strip_outline(im):
    # Base variant: pure black outline pixels become the sprite's darkest non-black shade.
    px = im.load()
    opaque = [px[x, y] for y in range(im.height) for x in range(im.width) if px[x, y][3] > 0 and px[x, y][:3] != (0, 0, 0)]
    dark = min(opaque, key=lambda p: p[0] + p[1] + p[2])
    out = im.copy()
    opx = out.load()
    for y in range(im.height):
        for x in range(im.width):
            if px[x, y][3] > 0 and px[x, y][:3] == (0, 0, 0):
                opx[x, y] = dark
    return out


sheet = Image.new("RGBA", (256, 256), (0, 0, 0, 0))

for i, name in enumerate(TOP_TABS):
    tab = load("top_tab_%s.png" % name)
    sheet.paste(tab, (i * TOP_TAB_W, 0))
    sheet.paste(strip_outline(tab), (i * TOP_TAB_W, TOP_TAB_H))

for i, name in enumerate(SLOTS):
    sheet.paste(load("inv_slot_%s.png" % name), (i * SLOT_SIZE, SLOT_V))

for i, name in enumerate(COLORS):
    side = load("side_tab_%s.png" % name)
    sheet.paste(side, (0, SIDE_V + i * SIDE_H))
    sheet.paste(strip_outline(side), (SIDE_W, SIDE_V + i * SIDE_H))

home = load("home.png")
sheet.paste(home, (HOME_U, SIDE_V))
sheet.paste(strip_outline(home), (HOME_U + SIDE_W, SIDE_V))

os.makedirs(os.path.dirname(OUT), exist_ok=True)
sheet.save(OUT)
print("wrote", os.path.normpath(OUT))
