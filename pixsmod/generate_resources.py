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


def tool_texture(rgb, part):
    px = [[(0, 0, 0, 0) for _ in range(16)] for _ in range(16)]
    # Pixel-art head and diagonal handle, with a dark outline.
    coords = {
        "pickaxe": [(3,3),(4,3),(5,3),(6,3),(7,3),(8,3),(9,3),(10,3),(6,4),(7,5),(8,6),(9,7),(10,8),(11,9),(12,10)],
        "axe": [(5,3),(6,3),(7,3),(4,4),(5,4),(6,4),(7,4),(8,4),(6,5),(7,6),(8,7),(9,8),(10,9),(11,10),(12,11)],
        "shovel": [(6,2),(7,2),(5,3),(6,3),(7,3),(8,3),(6,4),(7,4),(7,5),(8,6),(9,7),(10,8),(11,9),(12,10)],
        "sword": [(10,2),(9,3),(8,4),(7,5),(6,6),(5,7),(4,8),(3,9),(4,10),(5,9),(6,8),(7,7)],
        "hoe": [(6,3),(7,3),(8,3),(9,3),(7,4),(8,5),(9,6),(10,7),(11,8),(12,9),(13,10)]
    }[part]
    for x, y in coords:
        px[y][x] = tint(220, rgb)
    for x, y in ((7,8),(8,9),(9,10),(10,11),(11,12),(12,13)):
        px[y][x] = (105, 70, 40, 255)
    return px


def armor_icon(rgb, part):
    px = [[(0, 0, 0, 0) for _ in range(16)] for _ in range(16)]
    shapes = {
        "helmet": [(5,3),(6,2),(7,2),(8,2),(9,3),(4,4),(5,4),(6,4),(7,4),(8,4),(9,4),(10,4),(4,5),(10,5)],
        "chestplate": [(5,2),(6,2),(7,2),(8,2),(9,2),(4,3),(10,3),(3,4),(11,4),(3,5),(11,5),(4,6),(10,6),(4,7),(10,7),(5,8),(9,8),(5,9),(9,9)],
        "leggings": [(4,2),(5,2),(6,2),(7,2),(8,2),(9,2),(10,2),(4,3),(10,3),(5,4),(9,4),(5,5),(6,6),(8,6),(9,5),(6,7),(8,7),(6,8),(8,8),(6,9),(8,9)],
        "boots": [(4,4),(5,4),(6,4),(9,4),(10,4),(11,4),(4,5),(5,5),(9,5),(10,5),(4,6),(5,6),(6,6),(9,6),(10,6),(11,6)]
    }[part]
    for x, y in shapes:
        shade = 175 if (x + y) % 3 else 230
        px[y][x] = tint(shade, rgb)
    return px


def model(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")




def entity_texture(rgb, seed, width=64, height=64):
    rng = random.Random(seed)
    rows = []
    for y in range(height):
        row = []
        for x in range(width):
            shade = 0.72 + 0.22 * ((x + y) % 5) / 4.0
            noise = rng.choice((-7, -3, 0, 2, 5))
            px = tuple(max(0, min(255, int(channel * shade) + noise)) for channel in rgb) + (255,)
            row.append(px)
        rows.append(row)
    # 64x64 biped skin: a recessed faceplate on the actual front-head UV island.
    if width >= 64 and height >= 64:
        for y in range(8, 16):
            for x in range(8, 16):
                if x in (8, 15) or y in (8, 15):
                    rows[y][x] = (34, 36, 40, 255)
                elif (x, y) in ((10, 11), (13, 11)):
                    rows[y][x] = (225, 231, 232, 255)
                elif y == 13 and x in (10, 11, 12, 13):
                    rows[y][x] = (48, 52, 57, 255)
                elif y in (9, 14):
                    rows[y][x] = tuple(max(0, min(255, int(v * 0.78))) for v in rgb) + (255,)
    return rows


def armor_layer(rgb, seed, leggings=False):
    width, height = 64, 32
    rows = []
    rng = random.Random(seed)
    for y in range(height):
        row = []
        for x in range(width):
            # transparent outside the atlas' central armor islands
            active = (4 <= x < 60 and 1 <= y < 31)
            if not active:
                row.append((0, 0, 0, 0))
                continue
            shade = 0.68 + 0.30 * ((x * 3 + y) % 7) / 6.0
            if (x + y) % 13 == 0:
                shade *= 0.72
            noise = rng.choice((-3, 0, 0, 2))
            row.append(tuple(max(0, min(255, int(v * shade) + noise)) for v in rgb) + (255,))
        rows.append(row)
    return rows


def texture_entities():
    entity_colors = {
        "limited_skeleton": (174, 157, 128),
        "ancient_soldier": (126, 91, 65),
        "metal_man_copper": (170, 87, 44),
        "metal_man_silver": (158, 184, 200),
        "metal_man_lead": (80, 91, 105),
        "metal_man_gold": (192, 148, 37),
        "metal_man_iron": (116, 123, 130),
        "living_fire": (26, 27, 38),
        "pearler": (37, 24, 49),
        "hell_demon": (21, 14, 29),
        "prize_slime": (45, 102, 225),
    }
    entity_dir = ASSET / "textures/entity"
    for i, (name, color) in enumerate(entity_colors.items()):
        write_png(entity_dir / (name + ".png"), entity_texture(color, 1200 + i, 64, 32 if name == "prize_slime" else 64), 64, 32 if name == "prize_slime" else 64)
    write_png(entity_dir / "red_fish.png", entity_texture((188, 42, 35), 1310, 64, 32), 64, 32)
    write_png(entity_dir / "brown_fish.png", entity_texture((116, 71, 39), 1311, 64, 32), 64, 32)
    write_png(entity_dir / "arrow_stalker.png", entity_texture((115, 83, 49), 1312, 64, 16), 64, 16)


def texture_armor(metals):
    armor_dir = ASSET / "textures/models/armor"
    for i, (metal, color) in enumerate(metals.items()):
        write_png(armor_dir / (metal + "_layer_1.png"), armor_layer(color, 1400 + i), 64, 32)
        write_png(armor_dir / (metal + "_layer_2.png"), armor_layer(color, 1500 + i, True), 64, 32)
    rust = (120, 74, 53)
    write_png(armor_dir / "rusted_iron_layer_1.png", armor_layer(rust, 1501), 64, 32)
    write_png(armor_dir / "rusted_iron_layer_2.png", armor_layer(rust, 1502, True), 64, 32)


def texture_hell_blocks():
    bedrock = []
    sulfur = []
    fire = []
    rng = random.Random(1901)
    for y in range(16):
        rb, rs, rf = [], [], []
        for x in range(16):
            n = (x * 7 + y * 11) % 23
            rb.append((38 + n, 35 + n, 34 + n, 255))

            # Small irregular cobble cells, colored as yellow sulfur stone.
            lx, ly = x % 4, y % 4
            cell = (x // 4) + (y // 4) * 4
            base = 116 + (cell * 17 % 43)
            if lx == 0 or ly == 0:
                base -= 35
            elif lx == 1 or ly == 1:
                base += 11
            base += rng.choice((-8, -3, 0, 4, 8))
            rs.append((min(255, base + 58), min(255, base + 38), max(0, base - 35), 255))

            # Transparent, jagged blue flame silhouette for the crossed fire model.
            center = 7.5 + math.sin(y * 0.53) * 1.65
            width = 2.0 + max(0.0, (y - 2) * 0.22)
            tongue = (x * 5 + y * 3) % 7
            top_edge = 15 - (6 + int(3.5 * math.sin(x * 0.72 + 0.4)) + tongue // 4)
            inside = abs(x - center) <= width and y >= max(1, top_edge)
            if inside:
                f = 105 + ((x * 9 + y * 15) % 90)
                edge = abs(x - center) >= width - 0.7
                rf.append((max(0, f - 70), max(0, f - (30 if edge else 5)),
                           min(255, f + (85 if not edge else 48)), 220 if edge else 245))
            else:
                rf.append((0, 0, 0, 0))
        bedrock.append(rb)
        sulfur.append(rs)
        fire.append(rf)
    write_png(ASSET / "textures/blocks/mineable_bedrock.png", bedrock)
    write_png(ASSET / "textures/blocks/sulfur.png", sulfur)
    write_png(ASSET / "textures/blocks/sulfur_fire.png", fire)


def register_hell_block_models(lang):
    for name in ("mineable_bedrock", "sulfur"):
        model(ASSET / "models/block" / (name + ".json"), {
            "parent": "block/cube_all",
            "textures": {"all": "pixsmod:blocks/" + name}
        })
        model(ASSET / "blockstates" / (name + ".json"), {
            "variants": {"normal": {"model": "pixsmod:" + name}}
        })
        model(ASSET / "models/item" / (name + ".json"), {
            "parent": "pixsmod:block/" + name
        })
        lang["tile.pixsmod:" + name + ".name"] = name.replace("_", " ").capitalize()
    model(ASSET / "models/block/sulfur_fire.json", {
        "parent": "block/cross",
        "textures": {"cross": "pixsmod:blocks/sulfur_fire"}
    })
    model(ASSET / "blockstates/sulfur_fire.json", {
        "variants": {"normal": {"model": "pixsmod:sulfur_fire"}}
    })
    lang["tile.pixsmod:sulfur_fire.name"] = "Sulfur Fire"




def texture_metal_block(rgb, seed):
    rng = random.Random(seed)
    rows = []
    for y in range(16):
        row = []
        for x in range(16):
            edge = x in (0, 1, 14, 15) or y in (0, 15)
            shine = 1.16 if x in (2, 3) else 0.82 if x in (12, 13) else 1.0
            shade = 0.91 + 0.08 * ((x + y) % 4) / 3.0
            if edge:
                shade *= 0.72
            row.append(tuple(max(0, min(255, int(v * shine * shade) + rng.choice((-2, 0, 2))))
                             for v in rgb) + (255,))
        rows.append(row)
    return rows


def register_metal_storage_models(metals, lang):
    for i, (metal, rgb) in enumerate(metals.items()):
        name = metal + "_block"
        write_png(ASSET / "textures/blocks" / (name + ".png"),
                  texture_metal_block(rgb, 1700 + i))
        model(ASSET / "models/block" / (name + ".json"), {
            "parent": "block/cube_all",
            "textures": {"all": "pixsmod:blocks/" + name}
        })
        model(ASSET / "blockstates" / (name + ".json"), {
            "variants": {"normal": {"model": "pixsmod:" + name}}
        })
        model(ASSET / "models/item" / (name + ".json"), {
            "parent": "pixsmod:block/" + name
        })
        lang["tile.pixsmod:" + name + ".name"] = metal.capitalize() + " Block"


def disable_removed_stone_tool_advancements():
    # Keep vanilla recipe-unlock advancements loadable after their recipes are removed.
    disabled = {
        "tools/stone_pickaxe": "Stone Pickaxe",
        "tools/stone_shovel": "Stone Shovel",
        "tools/stone_hoe": "Stone Hoe",
        "combat/stone_sword": "Stone Sword",
    }
    root = ROOT / "assets/minecraft/advancements/recipes"
    for relative, display in disabled.items():
        data = {
            "parent": "minecraft:recipes/root",
            "criteria": {
                "never": {"trigger": "minecraft:impossible"}
            }
        }
        path = root / (relative + ".json")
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
        lang["item.pixsmod:medium_" + metal + "_nugget.name"] = "Medium " + metal.capitalize() + " Ore Nugget"
        lang["item.pixsmod:" + refined + ".name"] = metal.capitalize() + " Nugget"

    # Metal ingots, hand tools and armor use the same restrained 16x16 pixel language.
    for metal in metals:
        ingot = metal + "_ingot"
        write_png(ASSET / "textures/items" / (ingot + ".png"),
                  nugget_texture(metals[metal], 800 + len(lang)))
        model(ASSET / "models/item" / (ingot + ".json"), {
            "parent": "item/generated",
            "textures": {"layer0": "pixsmod:items/" + ingot}
        })
        lang["item.pixsmod:" + ingot + ".name"] = metal.capitalize() + " Ingot"
        for part in ("pickaxe", "axe", "shovel", "sword", "hoe"):
            name = metal + "_" + part
            write_png(ASSET / "textures/items" / (name + ".png"),
                      tool_texture(metals[metal], part))
            model(ASSET / "models/item" / (name + ".json"), {
                "parent": "item/handheld",
                "textures": {"layer0": "pixsmod:items/" + name}
            })
            lang["item.pixsmod:" + name + ".name"] = metal.capitalize() + " " + part.capitalize()
        for part in ("helmet", "chestplate", "leggings", "boots"):
            name = metal + "_" + part
            write_png(ASSET / "textures/items" / (name + ".png"),
                      armor_icon(metals[metal], part))
            model(ASSET / "models/item" / (name + ".json"), {
                "parent": "item/generated",
                "textures": {"layer0": "pixsmod:items/" + name}
            })
            lang["item.pixsmod:" + name + ".name"] = metal.capitalize() + " " + part.capitalize()

    texture_entities()
    texture_armor(metals)
    iron_chunk_rgb = metals["iron"]
    write_png(ASSET / "textures/items/iron_chunk.png", nugget_texture(iron_chunk_rgb, 1999))
    model(ASSET / "models/item/iron_chunk.json", {
        "parent": "item/generated",
        "textures": {"layer0": "pixsmod:items/iron_chunk"}
    })
    lang["item.pixsmod:iron_chunk.name"] = "Iron Chunk"
    texture_hell_blocks()
    register_hell_block_models(lang)
    register_metal_storage_models(metals, lang)
    disable_removed_stone_tool_advancements()

    # Rusted soldier equipment uses a deliberately oxidized, low-saturation palette.
    rust = (132, 82, 58)
    for part in ("sword", "helmet", "chestplate", "leggings", "boots"):
        name = "rusted_iron_" + part
        if part == "sword":
            write_png(ASSET / "textures/items" / (name + ".png"), tool_texture(rust, "sword"))
            model(ASSET / "models/item" / (name + ".json"), {
                "parent": "item/handheld",
                "textures": {"layer0": "pixsmod:items/" + name}
            })
        else:
            write_png(ASSET / "textures/items" / (name + ".png"), armor_icon(rust, part))
            model(ASSET / "models/item" / (name + ".json"), {
                "parent": "item/generated",
                "textures": {"layer0": "pixsmod:items/" + name}
            })
        lang["item.pixsmod:" + name + ".name"] = "Rusted Iron " + part.capitalize()

    (ASSET / "lang").mkdir(parents=True, exist_ok=True)
    with (ASSET / "lang/en_us.lang").open("w", encoding="utf-8") as out:
        for key, value in sorted(lang.items()):
            out.write(key + "=" + value + "\n")


if __name__ == "__main__":
    main()
