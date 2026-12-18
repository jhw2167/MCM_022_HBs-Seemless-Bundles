import os
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, "..", "..", "common", "src", "main", "resources", "assets", "hbs_bundles", "textures", "gui", "bundle_inv.png")

COLORS = ["red", "blue", "green", "purple", "orange"]
SLOTS = COLORS + ["locked"]

TOP_TAB_W, TOP_TAB_H = 26, 28
TAB_DUP_COLS = {10: 2, 11: 2}
TAB_DUP_ROWS = {6: 1, 12: 1, 18: 2}
HOME_ICON_OFFSET = (2, 2)
SLOT_V, SLOT_SIZE = 56, 18
SIDE_V, SIDE_W, SIDE_H = 74, 64, 32
HOME_U = 128


def load(name):
    return Image.open(os.path.join(HERE, name)).convert("RGBA")


def stretch(im, dup_cols, dup_rows):
    xs = [x for x in range(im.width) for _ in range(1 + dup_cols.get(x, 0))]
    ys = [y for y in range(im.height) for _ in range(1 + dup_rows.get(y, 0))]
    out = Image.new("RGBA", (len(xs), len(ys)))
    src, dst = im.load(), out.load()
    for ny, oy in enumerate(ys):
        for nx, ox in enumerate(xs):
            dst[nx, ny] = src[ox, oy]
    return out


def home_tab():
    grey, home = load("top_tab_grey.png"), load("top_tab_home.png")
    out = stretch(grey, TAB_DUP_COLS, TAB_DUP_ROWS)
    gp, hp, op = grey.load(), home.load(), out.load()
    for y in range(home.height):
        for x in range(home.width):
            if hp[x, y] != gp[x, y]:
                op[x + HOME_ICON_OFFSET[0], y + HOME_ICON_OFFSET[1]] = hp[x, y]
    return out


def strip_outline(im):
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

top_tabs = [home_tab(), stretch(load("top_tab_grey.png"), TAB_DUP_COLS, TAB_DUP_ROWS)]
top_tabs += [stretch(load("top_tab_%s.png" % c), TAB_DUP_COLS, TAB_DUP_ROWS) for c in COLORS]
for i, tab in enumerate(top_tabs):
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
