import os
import subprocess
import sys
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.normpath(os.path.join(HERE, "..", ".."))
RECOLOR = os.path.join(ROOT, "MCM_000_HBs-Foundation", "assets", "tools", "recolor_texture.py")
BUNDLE = os.path.join(ROOT, "minecraft-assets", "assets", "minecraft", "textures", "item", "bundle_filled.png")
OUT = os.path.normpath(os.path.join(HERE, "..", "common", "src", "main", "resources", "assets", "hbs_bundles", "textures", "item"))

LEATHER_RANGE = "421E01-CD7B46"
EMBLEM_SIZE = 8
EMBLEM_POS = (4, 7)

NETHER_BRICK = os.path.join(HERE, "nether_brick.png")
NETHER_BRICK_RANGE = "1E1013-552E34"
STONE_BRICK_GREY = "3A3A3A-A8A8A8"
STONE_BRICK_EMBLEM = "stone_brick_emblem.png"

BUNDLES = [
    ("tools", "F68235", "iron_pickaxe.png"),
    ("magic", "AA3BE1", "enchanted_book.png"),
    ("nature", "7AE13B", "leather.png"),
    ("blocks", "3B9EE1", STONE_BRICK_EMBLEM),
    ("ores", "F63535", "raw_iron.png"),
]


def recolor(bundle, color):
    name = "%s_bundle.png" % bundle
    subprocess.run([sys.executable, RECOLOR, BUNDLE, "%s=%s" % (LEATHER_RANGE, color),
                    "--name", name, "--copy-to", OUT], check=True)
    return os.path.join(OUT, name)


def stone_brick_emblem():
    subprocess.run([sys.executable, RECOLOR, NETHER_BRICK, "%s=%s" % (NETHER_BRICK_RANGE, STONE_BRICK_GREY),
                    "--name", STONE_BRICK_EMBLEM, "--copy-to", HERE], check=True)


def emblem(icon_file):
    icon = Image.open(os.path.join(HERE, icon_file)).convert("RGBA")
    small = icon.resize((EMBLEM_SIZE, EMBLEM_SIZE), Image.BOX)
    px = small.load()
    for y in range(EMBLEM_SIZE):
        for x in range(EMBLEM_SIZE):
            r, g, b, a = px[x, y]
            px[x, y] = (r, g, b, 255) if a >= 128 else (0, 0, 0, 0)
    return small


os.makedirs(OUT, exist_ok=True)
stone_brick_emblem()
for bundle, color, icon_file in BUNDLES:
    bag = Image.open(recolor(bundle, color)).convert("RGBA")
    bag.alpha_composite(emblem(icon_file), EMBLEM_POS)
    bag.save(os.path.join(OUT, "%s_bundle_upgrade.png" % bundle))
    print("wrote", "%s_bundle_upgrade.png" % bundle)
