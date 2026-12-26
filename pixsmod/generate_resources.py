#!/usr/bin/env python3
"""Generate all PixsMod 16x16 textures, models, blockstates and English names.

Only Python's standard library is used so the resource generation works in a
clean CI runner and does not depend on external art tools.
"""
from pathlib import Path
import json
import math
import random
import struct
import zlib

ROOT = Path(__file__).parent / "src/main/resources"
ASSET = ROOT / "assets/pixsmod"


def write_png(path, pixels, width=16, height=16):
    path.parent.mkdir(parents=True, exist_ok=True)
    raw = b"".join(b"\x00" + bytes(channel for px in row for channel in px)
                   for row in pixels)
    def chunk(kind, data):
        return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data) & 0xffffffff)
    png = (b"\x89PNG\r\n\x1a\n" +
           chunk(b"IHDR", struct.pack(">2I5B", width, height, 8, 6, 0, 0, 0)) +
           chunk(b"IDAT", zlib.compress(raw, 9)) +
           chunk(b"IEND", b""))
    path.write_bytes(png)


def tint(gray, rgb):
    return tuple(max(0, min(255, int(gray * c / 255))) for c in rgb) + (255,)


def nugget_texture(rgb, seed):
    rng = random.Random(seed)
    rows = [[(0, 0, 0, 0) for _ in range(16)] for _ in range(16)]
    shape = {
        4: range(7, 10), 5: range(5, 12), 6: range(4, 13),
        7: range(3, 13), 8: range(3, 13), 9: range(4, 12),
        10: range(5, 11), 11: range(6, 10)
    }
    for y, xs in shape.items():
        for x in xs:
            shade = (170 if y in (4, 11) or x in (3, 12) else
                     245 if (x + y) % 4 else 205)
            shade += rng.choice((-18, -8, 0, 8, 14))
            rows[y][x] = tint(max(90, min(255, shade)), rgb)
    return rows


def ore_texture(rgb, seed):
    rng = random.Random(seed)
    rows = []
    for y in range(16):
        row = []
        for x in range(16):
            base = rng.choice((90, 102, 112, 121, 133, 145))
            row.append((base, base, base, 255))
        rows.append(row)
    veins = [(4, 4), (5, 4), (6, 5), (7, 6), (8, 7), (9, 8),
             (10, 9), (11, 10), (12, 10), (7, 9), (6, 10), (5, 11)]
    for x, y in veins:
        gray = rng.choice((130, 175, 210, 240))
        rows[y][x] = tint(gray, rgb)
    for x, y in ((2, 12), (3, 12), (12, 3), (13, 3), (13, 4)):
        rows[y][x] = tint(rng.choice((150, 195, 225)), rgb)
    return rows


def model(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")


def main():
    metals = {
        "copper": (210, 112, 54),
        "silver": (178, 205, 220),
        "lead": (104, 116, 127),
        "iron": (180, 170, 158),
        "gold": (238, 190, 48),
    }
    lang = {}
    for i, (metal, rgb) in enumerate(metals.items()):
        ore = metal + "_ore"
        refined = metal + "_nugget"
        medium = "medium_" + metal + "_nugget"
        write_png(ASSET / "textures/blocks" / (ore + ".png"), ore_texture(rgb, 210 + i))
        write_png(ASSET / "textures/items" / (refined + ".png"), nugget_texture(rgb, 400 + i))
        # Medium pieces are intentionally larger, with the same grayscale-to-tint method.
        medium_rgb = tuple(max(0, min(255, int(c * 0.88))) for c in rgb)
        px = nugget_texture(medium_rgb, 500 + i)
        for y in range(16):
            for x in range(16):
                r, g, b, a = px[y][x]
                if a:
                    px[y][x] = (min(255, int(r * 1.08)), min(255, int(g * 1.08)), min(255, int(b * 1.08)), a)
        write_png(ASSET / "textures/items" / (medium + ".png"), px)
        model(ASSET / "models/block" / (ore + ".json"), {
            "parent": "block/cube_all",
            "textures": {"all": "pixsmod:blocks/" + ore}
        })
        model(ASSET / "blockstates" / (ore + ".json"), {
            "variants": {"normal": {"model": "pixsmod:" + ore}}
        })
        model(ASSET / "models/item" / (ore + ".json"), {
            "parent": "pixsmod:block/" + ore
        })
        for item in (refined, medium):
            model(ASSET / "models/item" / (item + ".json"), {
                "parent": "item/generated",
                "textures": {"layer0": "pixsmod:items/" + item}
            })
        lang["tile.pixsmod:" + ore + ".name"] = metal.capitalize() + " Ore"
        lang["item.medium_" + metal + "_nugget.name"] = "Medium " + metal.capitalize() + " Ore Nugget"
        lang["item." + refined + ".name"] = metal.capitalize() + " Nugget"

    (ASSET / "lang").mkdir(parents=True, exist_ok=True)
    with (ASSET / "lang/en_us.lang").open("w", encoding="utf-8") as out:
        for key, value in sorted(lang.items()):
            out.write(key + "=" + value + "\n")


if __name__ == "__main__":
    main()
