# -*- coding: utf-8 -*-
"""Generate DOOM SG item textures:
   - shoulder_cannon.png  : from the provided 454x340 render, cropped + square + 64px
   - armor_shard.png      : steel-blue armor shield/shard (16x16)
   - life_container.png    : vanilla-style red heart (16x16)
"""
import os
from PIL import Image, ImageChops, ImageDraw

ART = "C:/Game_Files/图片/贴图/肩炮贴图.png"
OUT = "C:/Users/ZhuanZ1/Desktop/DOOM_SG/src/main/resources/assets/doom_sg/textures/item"
os.makedirs(OUT, exist_ok=True)

# ---------------------------------------------------------------- cannon icon
def build_cannon(size=64):
    im = Image.open(ART).convert("RGBA")
    bbox = im.getchannel("A").getbbox()          # crop to opaque content
    im = im.crop(bbox)
    w, h = im.size
    s = max(w, h)
    canvas = Image.new("RGBA", (s, s), (0, 0, 0, 0))
    canvas.paste(im, ((s - w) // 2, (s - h) // 2))
    im = canvas
    # premultiply alpha so the transparent-white background doesn't bleed a halo on downscale
    r, g, b, a = im.split()
    pm = Image.merge("RGBA", (ImageChops.multiply(r, a),
                              ImageChops.multiply(g, a),
                              ImageChops.multiply(b, a), a))
    pm = pm.resize((size, size), Image.LANCZOS)
    out = Image.new("RGBA", (size, size))
    src, dst = pm.load(), out.load()
    for y in range(size):
        for x in range(size):
            rr, gg, bb, aa = src[x, y]
            if aa == 0:
                dst[x, y] = (0, 0, 0, 0)
            else:                                  # un-premultiply
                dst[x, y] = (min(255, rr * 255 // aa),
                             min(255, gg * 255 // aa),
                             min(255, bb * 255 // aa), aa)
    out.save(os.path.join(OUT, "shoulder_cannon.png"))
    print("cannon:", out.size, "from bbox", bbox)

# ---------------------------------------------------------------- armor shard
def build_armor_shard():
    S = 16
    im = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    # shield silhouette
    shield = [(3, 2), (12, 2), (12, 8), (8, 14), (3, 8)]
    d.polygon(shield, fill=(74, 110, 138, 255), outline=(20, 36, 56, 255))   # steel blue + navy outline
    # top bevel highlight
    d.line([(4, 3), (11, 3)], fill=(150, 190, 220, 255))
    d.line([(4, 3), (4, 7)], fill=(120, 160, 195, 255))
    # central seam + lower shade for a plated look
    d.line([(8, 3), (8, 12)], fill=(40, 64, 92, 255))
    d.polygon([(8, 8), (11, 8), (8, 13)], fill=(56, 86, 112, 255))           # shaded right facet
    # a chipped corner -> "fragment"
    d.point((12, 7), fill=(0, 0, 0, 0))
    d.point((11, 8), fill=(0, 0, 0, 0))
    im.save(os.path.join(OUT, "armor_shard.png"))
    print("armor_shard:", im.size)

# ---------------------------------------------------------------- life container (vanilla heart)
def build_life_container():
    S = 16
    im = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    px = im.load()
    # 13x12 heart bitmap (1 = outline, 2 = red, 3 = highlight), centered in 16x16
    rows = [
        "  XX   XX  ",
        " XffX XffX ",
        "XfhffXffffX",
        "XfhfffffffX",
        "XfhfffffffX",
        " XfffffffX ",
        "  XfffffX  ",
        "   XfffX   ",
        "    XfX    ",
        "     X     ",
    ]
    col = {"X": (60, 0, 0, 255), "f": (220, 20, 20, 255), "h": (255, 120, 120, 255)}
    ox = (S - 11) // 2
    oy = (S - len(rows)) // 2
    for j, row in enumerate(rows):
        for i, ch in enumerate(row):
            if ch in col:
                px[ox + i, oy + j] = col[ch]
    im.save(os.path.join(OUT, "life_container.png"))
    print("life_container:", im.size)

build_cannon()
build_armor_shard()
build_life_container()
print("done")
