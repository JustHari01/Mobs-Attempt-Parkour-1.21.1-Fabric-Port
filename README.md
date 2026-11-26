# Mobs Attempt Parkour (UNOFFICIAL)

An unofficial Fabric port for Minecraft 1.21.1. It adds short parkour jumps to selected vanilla mobs while they follow an existing target path.

## Included behavior

- Adds jumping behavior to the vanilla mobs listed in `config/mobs_attempt_parkour/config.json`.
- Detects nearby gaps and suitable landing spots, then adjusts the mob's jump and forward movement.
- Keeps the upstream configuration format and schema version so existing per-mob settings can be reused.
- Installs the goal on the logical server only.

The AI helps mobs cross nearby gaps; it does not calculate a new path around large or complex terrain. The original project also documents a spider navigation quirk.

## Requirements

- Minecraft 1.21.1
- Fabric Loader
- Fabric API
- Fabric Language Kotlin

Install the mod and its dependencies on both the client and server.

## Attribution and source

Based on [Mobs Attempt Parkour by Barribob](https://github.com/miyo6032/mobs-attempt-parkour), branch `1.20`, commit `ee047dba9f17a3844b7a43b114914151af30cac0`. The upstream project is released under CC0-1.0; this port retains that license and preserves the original icon.

The port source is maintained at [JustHari01/Mobs-Attempt-Parkour-1.21.1-Fabric-Port](https://github.com/JustHari01/Mobs-Attempt-Parkour-1.21.1-Fabric-Port).

## AI assistance

AI assistance was used while preparing this unofficial port.
