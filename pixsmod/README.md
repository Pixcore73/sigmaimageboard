# PixsMod — clean rebuild

Minecraft 1.12.2 / Forge 14.23.5.2860 / Java 8.

This is a clean remake, not a patch of the previous JAR. It uses Forge's mod loader and does not use Bukkit.

## Build

Run `python3 generate_resources.py` once to create the pixel-art resource pack, then run:

```sh
gradle --no-daemon setupDecompWorkspace build
```

The GitHub Actions workflow in the parent repository performs the same build on a Java 8 runner and uploads the resulting JAR.
