<p align="center">
  <img src="docs/images/day.webp" alt="A log cabin of small spruce logs with a sod roof, a porch and a log fence, in a taiga">
</p>

<h1 align="center">Small Logs</h1>

<p align="center">
  Half-size logs for proper log cabins, with corners that lock together and a roof of living turf.<br>
  A Fabric mod for Minecraft 26.2.
</p>

<p align="center">
  <a href="https://github.com/breinsp/small-logs/releases/latest"><b>Download</b></a> ·
  <a href="https://breinsp.github.io/small-logs/">Web page</a> ·
  <a href="https://github.com/breinsp/small-logs/issues">Report a problem</a>
</p>

A vanilla log is a whole block thick, so a log wall looks like a stack of barrels. Small Logs cuts it
down: four round, half-size logs to a block, in every wood.

## What you get

### Corners that lock

![The corner of a cabin: the logs of both walls cross, and their ends stick out](docs/images/corner.webp)

Where two walls meet, the logs cross course by course and their ends reach past the wall, as on a real
cabin. It happens by itself as you build. Where three or four walls meet, the logs simply cross.

### Every wood, bark on or off

![Cabin corners in all twelve vanilla woods, plain below and stripped above](docs/images/woods.webp)

All twelve vanilla woods, bamboo, crimson and warped included. An axe strips them in place, and a
stripped corner stays a corner. With [The Graveyard](https://modrinth.com/mod/the-graveyard-fabric) or
[Better Archeology](https://modrinth.com/mod/better-archeology) installed, charred, scorched and rotten
logs can be cut too. The blocks use the game's own log textures, so they match your resource pack.

### One log at a time

![Blocks holding one, two, three and four small logs, lying and standing](docs/images/quarters.webp)

A single small log fills a quarter of a block and goes into the quarter you aim at: for beams, wood
piles, railings and trim. The fourth one makes it a full block.

### Log fences

![A fence of small logs with posts, lanterns and a gate](docs/images/fence.webp)

One round log, centred in the block. A straight run is a plain rail, and a post stands wherever the
fence turns, ends or carries something. It joins other fences, gates and walls of small logs.

### Sod roofs

![The sod roof seen from above, with grass and ferns growing on it](docs/images/roof.webp)

Small spruce logs under a layer of turf, as a block, stairs and a slab. Grass and ferns grow on it in the
colour of the biome, and the log ends show at the gables.

## Recipes

| Make | From | Where |
| --- | --- | --- |
| 1 block of small logs | 1 log | Stonecutter |
| 4 single small logs | 1 log | Stonecutter |
| 1 block of small logs | 4 single small logs, two by two | Crafting table or inventory |
| 3 small log fences | 3 single small logs in a row | Crafting table |
| 2 sod roof | wheat seeds, dirt and any block of small logs, top to bottom | Crafting table |
| 4 sod roof stairs | 6 sod roof, in the shape of stairs | Crafting table |
| 6 sod roof slabs | 3 sod roof in a row | Crafting table |
| 1 sod roof stairs or 2 slabs | 1 sod roof | Stonecutter |

Stripped logs give the stripped kind. Everything is quickest to break with an axe. As furnace fuel, a
block of small logs burns as long as a log, a single small log or a fence a quarter of that; crimson and
warped do not burn.

## Install

1. Install the [Fabric loader](https://fabricmc.net/use/installer/) for Minecraft 26.2.
2. Put [Fabric API](https://modrinth.com/mod/fabric-api) and the
   [Small Logs jar](https://github.com/breinsp/small-logs/releases/latest) into your `mods` folder.

The mod adds blocks, so on a server both the server and every player need it.

## Build it yourself

You need a JDK 25.

```
./gradlew build
```

The jar ends up in `build/libs`. Two more things you may want:

- `python tools/generate_resources.py` writes the block models, recipes, loot tables, tags and names
  into `src/main/generated`. Change the script, not the files.
- `./gradlew runClientGameTest` builds the scenes above in a real game and photographs them;
  `python tools/pictures.py` then scales the pictures into `docs/images`.

## License

[MIT](LICENSE). Use it in any modpack you like. Not an official Minecraft product, and not approved by or
associated with Mojang or Microsoft.
