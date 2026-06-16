# -*- coding: utf-8 -*-
import os
from PIL import Image, ImageChops
SRC = "C:/Game_Files/图片/贴图/裁决剑-1.png"
OUT = "C:/Users/ZhuanZ1/Desktop/DOOM_SG/src/main/resources/assets/doom_sg/textures/item/crucible.png"
SIZE = 64
im = Image.open(SRC).convert("RGBA")
bbox = im.getchannel("A").getbbox()
im = im.crop(bbox)
w, h = im.size
s = max(w, h)
canvas = Image.new("RGBA", (s, s), (0, 0, 0, 0))
canvas.paste(im, ((s - w) // 2, (s - h) // 2))
im = canvas
r, g, b, a = im.split()
pm = Image.merge("RGBA", (ImageChops.multiply(r, a), ImageChops.multiply(g, a), ImageChops.multiply(b, a), a))
pm = pm.resize((SIZE, SIZE), Image.LANCZOS)
out = Image.new("RGBA", (SIZE, SIZE))
src, dst = pm.load(), out.load()
for y in range(SIZE):
    for x in range(SIZE):
        rr, gg, bb, aa = src[x, y]
        dst[x, y] = (0, 0, 0, 0) if aa == 0 else (min(255, rr*255//aa), min(255, gg*255//aa), min(255, bb*255//aa), aa)
os.makedirs(os.path.dirname(OUT), exist_ok=True)
out.save(OUT)
print("crucible.png", out.size, "from bbox", bbox)
