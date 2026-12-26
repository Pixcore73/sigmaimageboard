#!/usr/bin/env python3
"""Fail CI if any generated model points at a missing/corrupt resource."""
from pathlib import Path
import json
import struct
import zlib

ASSET_ROOT = Path("src/main/resources/assets")


def inspect_png(path):
    blob = path.read_bytes()
    if not blob.startswith(b"\x89PNG\r\n\x1a\n"):
        raise SystemExit("Invalid PNG signature: " + str(path))
    pos = 8
    width = height = bit_depth = color_type = None
    compressed = bytearray()
    while pos < len(blob):
        if pos + 12 > len(blob):
            raise SystemExit("Truncated PNG chunk: " + str(path))
        length = struct.unpack(">I", blob[pos:pos + 4])[0]
        kind = blob[pos + 4:pos + 8]
        end = pos + 12 + length
        if end > len(blob):
            raise SystemExit("Truncated PNG data: " + str(path))
        payload = blob[pos + 8:pos + 8 + length]
        crc = struct.unpack(">I", blob[pos + 8 + length:end])[0]
        if zlib.crc32(kind + payload) & 0xffffffff != crc:
            raise SystemExit("PNG CRC mismatch: " + str(path))
        if kind == b"IHDR":
            width, height, bit_depth, color_type, compression, filtering, interlace = struct.unpack(">2I5B", payload)
            if bit_depth != 8 or color_type != 6 or compression or filtering or interlace:
                raise SystemExit("Unexpected PNG format: " + str(path))
        elif kind == b"IDAT":
            compressed.extend(payload)
        elif kind == b"IEND":
            break
        pos = end
    if width is None or height is None:
        raise SystemExit("Missing IHDR: " + str(path))
    try:
        raw = zlib.decompress(bytes(compressed))
    except zlib.error as exc:
        raise SystemExit("Corrupt PNG stream {}: {}".format(path, exc))
    expected = height * (width * 4 + 1)
    if len(raw) != expected:
        raise SystemExit("Wrong decoded size for {}: {} != {}".format(path, len(raw), expected))
    return width, height


def resource_file(location, suffix):
    if ":" in location:
        namespace, relative = location.split(":", 1)
    else:
        namespace, relative = "minecraft", location
    if relative.startswith("block/") or relative.startswith("item/"):
        relative = relative.split("/", 1)[1]
    if suffix == "texture":
        return ASSET_ROOT / namespace / "textures" / (relative + ".png")
    if suffix == "model":
        folder = "block" if location.split(":", 1)[-1].startswith("block/") else "item"
        return ASSET_ROOT / namespace / "models" / folder / (relative + ".json")
    return None


def main():
    root = ASSET_ROOT / "pixsmod"
    if not root.is_dir():
        raise SystemExit("Generated PixsMod assets are missing.")

    pngs = sorted(root.rglob("*.png"))
    if not pngs:
        raise SystemExit("No textures were generated.")
    sizes = {}
    for path in pngs:
        sizes[path] = inspect_png(path)

    checked_models = 0
    for path in sorted((root / "models").rglob("*.json")):
        data = json.loads(path.read_text(encoding="utf-8"))
        for value in (data.get("textures") or {}).values():
            if isinstance(value, str) and value.startswith("pixsmod:"):
                target = resource_file(value, "texture")
                if not target.is_file():
                    raise SystemExit("Missing texture {} referenced by {}".format(target, path))
        parent = data.get("parent")
        if isinstance(parent, str) and parent.startswith("pixsmod:block/"):
            target = root / "models/block" / (parent.split("/", 1)[1] + ".json")
            if not target.is_file():
                raise SystemExit("Missing parent model {} referenced by {}".format(target, path))
        checked_models += 1

    for path in sorted((root / "blockstates").glob("*.json")):
        data = json.loads(path.read_text(encoding="utf-8"))
        for variant in data.get("variants", {}).values():
            model = variant.get("model")
            if isinstance(model, str) and model.startswith("pixsmod:"):
                target = root / "models/block" / (model.split(":", 1)[1] + ".json")
                if not target.is_file():
                    raise SystemExit("Missing blockstate model {} referenced by {}".format(target, path))

    expected = [
        "textures/entity/limited_skeleton.png", "textures/entity/ancient_soldier.png",
        "textures/entity/metal_man_copper.png", "textures/entity/metal_man_silver.png",
        "textures/entity/metal_man_lead.png", "textures/entity/metal_man_gold.png",
        "textures/entity/metal_man_iron.png", "textures/entity/arrow_stalker.png",
        "textures/entity/living_fire.png", "textures/entity/pearler.png",
        "textures/entity/hell_demon.png", "textures/entity/prize_slime.png",
        "textures/entity/red_fish.png", "textures/entity/brown_fish.png",
        "textures/models/armor/copper_layer_1.png", "textures/models/armor/copper_layer_2.png",
        "textures/models/armor/silver_layer_1.png", "textures/models/armor/lead_layer_1.png",
        "textures/models/armor/gold_layer_1.png", "textures/models/armor/iron_layer_1.png",
        "textures/models/armor/rusted_iron_layer_1.png",
        "textures/blocks/sulfur_fire.png", "textures/blocks/mineable_bedrock.png",
    ]
    for relative in expected:
        if not (root / relative).is_file():
            raise SystemExit("Missing required asset: " + relative)

    lang_path = root / "lang/en_us.lang"
    if not lang_path.is_file():
        raise SystemExit("Missing English language file.")
    lang = {}
    for line in lang_path.read_text(encoding="utf-8").splitlines():
        if not line or line.startswith("#") or "=" not in line:
            continue
        key, value = line.split("=", 1)
        lang[key] = value

    for path in sorted((root / "models/item").glob("*.json")):
        name = path.stem
        if (root / "blockstates" / (name + ".json")).is_file():
            key = "tile.pixsmod:" + name + ".name"
        else:
            key = "item.pixsmod:" + name + ".name"
        if key not in lang or not lang[key].strip():
            raise SystemExit("Missing English display name {} for {}".format(key, path))

    print("Verified {} PNG textures, {} block/item models, and all English item/block display names.".format(len(pngs), checked_models))
    print("All generated PNG CRCs, dimensions, model texture references and required mob/armor assets are valid.")


if __name__ == "__main__":
    main()
