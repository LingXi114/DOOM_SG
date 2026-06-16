# -*- coding: utf-8 -*-
"""Molten "cap" texture for the Crucible slice cross-section (emissive lava look)."""
import os, random
from PIL import Image

random.seed(1337)
S = 32
im = Image.new("RGBA", (S, S))
px = im.load()
# value-noise-ish molten field
import math
def noise(x, y):
    return (math.sin(x*0.7+1) + math.sin(y*0.9+2) + math.sin((x+y)*0.5)) / 3.0
for y in range(S):
    for x in range(S):
        n = noise(x, y) * 0.5 + 0.5
        n = max(0.0, min(1.0, n + (random.random()-0.5)*0.35))
        # ramp dark-red -> orange -> yellow-white
        if n < 0.45:
            t = n/0.45; r=int(90+120*t); g=int(0+20*t); b=0
        elif n < 0.8:
            t=(n-0.45)/0.35; r=int(210+45*t); g=int(20+150*t); b=int(0+10*t)
        else:
            t=(n-0.8)/0.2; r=255; g=int(170+85*t); b=int(10+120*t)
        px[x, y] = (r, g, b, 255)
OUT = "C:/Users/ZhuanZ1/Desktop/DOOM_SG/src/main/resources/assets/doom_sg/textures/entity/crucible_cap.png"
os.makedirs(os.path.dirname(OUT), exist_ok=True)
im.save(OUT)
print("crucible_cap.png", im.size)
