# Deeper Delvings

Adds new underground structure variants, a new mob and a new block set to make exploring below the surface more interesting. Everything can be configured or turned off.

## Deepslate mineshafts

Mineshafts that start at deepslate levels are replaced with deepslate mineshafts.
- Built from spruce wood and lit by lanterns.
- More frequent and more continuous rails, with occasional activator rails powered by redstone torches.
- TNT minecarts sitting on the rails.
- Twice as many chest minecarts, with vanilla mineshaft loot plus a small balanced extra pool.

![deepslate_mineshaft](https://raw.githubusercontent.com/pajicadvance/deeper-delvings/refs/heads/main/images/deepslate_mineshaft.webp)

## Deepslate dungeons

Dungeons at deepslate levels are built from cobbled deepslate and mossy cobbled deepslate, and their chests hold vanilla dungeon loot plus a small balanced extra pool.

![deepslate_dungeon](https://raw.githubusercontent.com/pajicadvance/deeper-delvings/refs/heads/main/images/deepslate_dungeon.webp)

## Nether mineshafts

Crimson and warped mineshafts generate underneath the lava sea in crimson and warped forests.
- Built from the matching Nether wood set and lit by shroomlights.
- Fiery Spider spawners instead of cave spider spawners, and Nether foliage instead of cobwebs.
- Ancient debris hidden at the dead ends of corridors.
- Ladder shafts leading up to large lava lakes above some rooms.
- Unique chest minecart loot.
- Crimson mineshafts have piglin miners and only spawn piglins naturally, while warped mineshafts have endermen and only spawn endermen naturally.

![nether_mineshafts](https://raw.githubusercontent.com/pajicadvance/deeper-delvings/refs/heads/main/images/nether_mineshafts.webp)

## Nether dungeons

Each Nether biome has its own dungeon, with a spawner matching the biome and chests holding shared Nether dungeon loot plus a biome-themed extra pool.
- Nether wastes: Nether brick rooms built into the netherrack next to caves, with a Fiery Spider spawner, and a configurable chance for the spawner to be replaced with a blaze spawner.
- Soul sand valleys: Partly decayed fossils resting on the valley floor, shaped as a ribcage, a spine arch, a giant skull or scattered bones, with a skeleton spawner, and a configurable chance for the spawner to be replaced with a wither skeleton spawner.
- Basalt deltas: Rings of basalt columns around a shallow lava pool, with a magma cube spawner on a magma block in the middle.
- Crimson forests: Giant crimson fungi with a thick trunk and a hoglin spawner room inside the cap.
- Warped forests: Giant warped fungi with a thick trunk and an enderman spawner room inside the cap.

![nether_dungeons](https://raw.githubusercontent.com/pajicadvance/deeper-delvings/refs/heads/main/images/nether_dungeons.webp)

## Fiery Spider

A cave spider variant with a glowing fiery abdomen. It sets its target on fire instead of poisoning it and sets the ground on fire when it dies. It spawns from spawners in Nether mineshafts and Nether wastes dungeons, and replaces spiders in a configurable list of biomes, which contains the Inferno biome from CliffTree by default.

![fiery_spider](https://raw.githubusercontent.com/pajicadvance/deeper-delvings/refs/heads/main/images/fiery_spider.webp)

## Mossy Deepslate

Mossy deepslate counterparts of the vanilla mossy blocks: mossy cobbled deepslate and mossy deepslate bricks with their stairs, slabs and walls, and infested mossy deepslate bricks. Crafted like their vanilla counterparts, using cobbled deepslate or deepslate bricks with vines or moss blocks, and supported by the stonecutter.

![mossy_deepslate](https://raw.githubusercontent.com/pajicadvance/deeper-delvings/refs/heads/main/images/mossy_deepslate.webp)

## Other features

These are off or set to vanilla values by default.
- **Bonus chests**: Place extra loot chests at random enclosed spots inside structures. Woodland mansions and ocean monuments come with built-in data packs that are enabled by default when their option is on. Data packs can add bonus chests to any structure with a file in `data/<namespace>/deeper_delvings/bonus_chest/`:
  ```json
  {
    "structures": "minecraft:mansion", // ID, list of IDs, or a tag
    "floor_blocks": [ // ID, list of IDs, or a tag
      "minecraft:birch_planks",
      "minecraft:oak_planks",
      "minecraft:bookshelf"
    ],
    "space_blocks": "#minecraft:air", // ID, list of IDs, or a tag. Optional, defaults to air block tag
    "chance": 0.0039,
    "loot_table": "deeper_delvings:chests/woodland_mansion",
    "chest_block": "minecraft:chest" // Single ID only. Optional, defaults to vanilla chest
  }
  ```
  Every floor block with a space block above it that is enclosed from above and has a wall next to it has a `chance` to get a chest.
- **Ore size multipliers**: Scale Overworld ore vein sizes by depth, with configurable multipliers and heights. Data packs can override the curve for specific ores and dimensions with a file in `data/<namespace>/deeper_delvings/ore_size/`:
  ```json
  {
    "blocks": "#c:ores/diamond", // ID, list of IDs, or a tag
    "dimensions": ["minecraft:overworld"], // Optional, defaults to the Overworld
    "top_mult": 1.0, // Multiplier at and above max_y. Optional, defaults to 1
    "bottom_mult": 1.5, // Multiplier at and below min_y. Optional, defaults to 1
    "max_y": 192, // Optional, defaults to 192
    "mid_y": 96, // Height where the multiplier is 1. Optional, defaults to 96
    "min_y": 0 // Optional, defaults to 0
  }
  ```
  An override applies to veins that place any of its blocks in one of its dimensions, and takes priority over the config values.
- **Structure spawn multipliers**: Adjust how often dungeons and mineshafts generate. Data packs can override the multiplier for specific placed features and structure sets with a file in `data/<namespace>/deeper_delvings/spawn_multiplier/`:
  ```json
  {
    "placed_features": "minecraft:monster_room_deep", // ID, list of IDs, or a tag. Optional
    "structure_sets": "deeper_delvings:deepslate_mineshafts", // ID, list of IDs, or a tag. Optional
    "multiplier": 1.5
  }
  ```
  At least one of `placed_features` and `structure_sets` must be set. Placed features scale their count placement and structure sets scale their spawn chance. Overrides take priority over the config values and also work on features and structure sets that are not dungeons or mineshafts.
- **Cave ambient sound frequency**: Adjust how often cave ambient sounds play.
