# PixsMod — clean rebuild

**Target:** Minecraft 1.12.2 · Forge 14.23.5.2860 · Java 8  
**Loader:** Forge mod (not Bukkit)

This is a clean remake, not a patch of the old JAR. It uses a restrained 16×16 pixel-art style and generates its own textures, models, blockstates and English display names.

## Included systems

- Copper, silver, lead, iron and gold ores, medium ore nuggets, ordinary nuggets, ingots, metal-specific tools, armor and storage blocks.
- Medium nuggets smelt into four ordinary nuggets. Vanilla iron/gold ore drops are also converted to medium nuggets.
- Hard difficulty lock, Moody brightness lock, removed knockback (hostile mobs receive a short slow instead), Nether portal travel disabled.
- Stone pickaxe, shovel, sword and hoe recipes removed; stone axe retained.
- Limited-ammunition skeletons, rare Ancient Soldiers in rusted iron gear, and slow high-damage Metal Men with five metal variants.
- Arrow Stalker, Living Fire, Pearler, Hell Demon, Prize Slime, red fish and brown fish.
- Zombie block breaking, rare mob progression, persistent villager influence and the staged invasion after Hell is first reached.
- A separate Nether-like Hell dimension with structures disabled, deep darkness, sulfur and blue sulfur fire; mineable bedrock serves as the access/exit seal. Death respawns the player in Hell.

## Build

The CI workflow provisions Temurin Java 8 and Gradle 7.5.1 automatically. From this directory, after installing Java 8 and Gradle 7.5.1:

```sh
python3 generate_resources.py
python3 verify_resources.py
gradle --no-daemon clean build
```

The compiled JAR is written to `build/libs/PixsMod-0.1.0.jar`. The root repository workflow also boots a dedicated Forge server as a smoke test and uploads the build artifact.

## Install

1. Install Minecraft Forge **1.12.2-14.23.5.2860**.
2. Put `PixsMod-0.1.0.jar` in the instance's `mods` folder.
3. For multiplayer, install the same JAR on the client and server.
4. Create a new world. Ore generation and the bedrock conversion work as chunks load; a new save is strongly recommended.

## World-generation note

Hell is implemented as a separate dimension using the Nether terrain generator with structure generation disabled, reached through the mineable bedrock layer. It is **not** implemented as a literal 500–1000-block vertical extension of the Overworld chunk height. That would require a separate chunk-height/coremod implementation and is not silently claimed here.

The first build is intended as a playable systems foundation. Client-side rendering should still be visually checked in-game on a real 1.12.2 client; the automated resource audit validates texture dimensions, PNG integrity, model references and language keys.
