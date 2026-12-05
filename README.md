# Deeper Delvings

Adds new dungeon and mineshaft variants, a new mob, a new block set and new chest variants, all vanilla themed, to make exploring below the surface more interesting. Everything can be configured or turned off.

## Deepslate mineshafts

Mineshafts that start at deepslate levels are replaced with deepslate mineshafts.
- Built from spruce wood and lit by lanterns.
- More frequent and more continuous rails, with occasional activator rails powered by redstone torches.
- TNT minecarts sitting on the rails.
- Twice as many chest minecarts, using deepslate chest minecarts, with vanilla mineshaft loot plus a small balanced extra pool.

![deepslate_mineshaft](https://raw.githubusercontent.com/pajicadvance/deeper-delvings/refs/heads/main/images/deepslate_mineshaft.webp)

## Deepslate dungeons

Dungeons at deepslate levels are built from cobbled deepslate and mossy cobbled deepslate, and their mossy deepslate chests hold vanilla dungeon loot plus a small balanced extra pool.

![deepslate_dungeon](https://raw.githubusercontent.com/pajicadvance/deeper-delvings/refs/heads/main/images/deepslate_dungeon.webp)

## Nether mineshafts

Crimson and warped mineshafts generate underneath the lava sea in crimson and warped forests.
- Built from the matching Nether wood set and lit by shroomlights.
- Fiery Spider spawners instead of cave spider spawners, and Nether foliage instead of cobwebs.
- Ancient debris hidden at the dead ends of corridors.
- Ladder shafts leading up to large lava lakes above some rooms.
- Crimson or warped chest minecarts with unique loot.
- Crimson mineshafts have piglin miners and only spawn piglins naturally, while warped mineshafts have endermen and only spawn endermen naturally.

![nether_mineshafts](https://raw.githubusercontent.com/pajicadvance/deeper-delvings/refs/heads/main/images/nether_mineshafts.webp)

## Nether dungeons

Each Nether biome has its own dungeon, with a spawner matching the biome and containers holding shared Nether dungeon loot plus a biome-themed extra pool.
- **Nether wastes**: Nether brick rooms built into the netherrack next to caves, with a Fiery Spider spawner, and a configurable chance for the spawner to be replaced with a blaze spawner, holding nether brick coffers.
- **Soul sand valleys**: Partly decayed fossils resting on the valley floor, shaped as a ribcage, a spine arch, a giant skull or scattered bones, with a skeleton spawner and soul urns instead of chests, and a configurable chance for the spawner to be replaced with a wither skeleton spawner.
- **Basalt deltas**: Rings of basalt columns around a shallow lava pool, with a magma cube spawner on a magma block in the middle and basalt crucibles instead of chests.
- **Crimson forests**: Giant crimson fungi with a thick trunk, a hoglin spawner room inside the cap, and crimson chests instead of normal chests.
- **Warped forests**: Giant warped fungi with a thick trunk, an enderman spawner room inside the cap, and warped chests instead of normal chests.

![nether_dungeons](https://raw.githubusercontent.com/pajicadvance/deeper-delvings/refs/heads/main/images/nether_dungeons.webp)

## Fiery Spider

A cave spider variant with a glowing fiery abdomen. It sets its target on fire instead of poisoning it and sets the ground on fire when it dies. It spawns from spawners in Nether mineshafts and Nether wastes dungeons, and replaces spiders in a configurable list of biomes, which contains the Inferno biome from CliffTree by default.

![fiery_spider](https://raw.githubusercontent.com/pajicadvance/deeper-delvings/refs/heads/main/images/fiery_spider.webp)

## Mossy Deepslate

Mossy deepslate counterparts of the vanilla mossy blocks - mossy cobbled deepslate and mossy deepslate bricks with their stairs, slabs and walls, and infested mossy deepslate bricks. Crafted like their vanilla counterparts, using cobbled deepslate or deepslate bricks with vines or moss blocks, and supported by the stonecutter.

![mossy_deepslate](https://raw.githubusercontent.com/pajicadvance/deeper-delvings/refs/heads/main/images/mossy_deepslate.webp)

## Chest variants

- **Crimson and warped chests**: Chests and chest minecarts made from crimson and warped wood, crafted like their vanilla counterparts using crimson or warped planks. They generate in crimson and warped dungeons and mineshafts.
- **Deepslate chests**: Chests and chest minecarts with deepslate tile panels, crafted from a chest surrounded by cobbled deepslate. They generate in deepslate mineshafts and replace chests in ancient cities.
- **Mossy deepslate chests**: Deepslate chests overgrown with moss, crafted from a chest surrounded by mossy cobbled deepslate. They generate in deepslate dungeons.
- **Mossy chests**: Oak chests overgrown with moss, crafted from a chest and a moss block. They replace chests in dungeons, jungle temples and strongholds.
- **Overgrown chests**: Waterlogged oak chests covered in seagrass, crafted from a chest and seagrass. They replace chests in shipwrecks, ocean ruins and buried treasure.
- **Golden chests**: Chests crafted from a regular chest surrounded by gold ingots. They replace chests in bastion remnants and ruined portals.
- **Nether brick coffers**: Low nether brick strongboxes bound with iron chains, crafted from nether bricks, an iron ingot and an iron chain, that hold as much as a chest and rattle open in a puff of smoke. They generate in nether wastes dungeons and replace chests in nether fortresses.
- **Soul urns**: Urns crafted from soul soil and a soul torch that hold as much as a chest and release souls when opened. They generate in soul sand valley dungeons.
- **Basalt crucibles**: Polished basalt vessels with a molten core, crafted from polished basalt around a magma block, that hold as much as a chest, glow faintly and light up when opened. They generate in basalt delta dungeons.
- **Purpur reliquaries**: Purpur caskets with pillar corners and end rod finials, crafted from purpur blocks and purpur pillars around popped chorus fruit, that hold as much as a chest. Their lid floats up when opened, releasing end rod sparks and a soft glow. They replace chests in end cities and end ships.

Chests and chest minecarts from other mods can be used in place of any chest variant by setting their IDs in the config. Each variant is disabled when all features that use it are disabled.

![chest_variants_overworld](https://raw.githubusercontent.com/pajicadvance/deeper-delvings/refs/heads/main/images/chest_variants_overworld.webp)

![chest_variants_nether_end](https://raw.githubusercontent.com/pajicadvance/deeper-delvings/refs/heads/main/images/chest_variants_nether_end.webp)

## Mod integration

- [CliffTree](https://modrinth.com/datapack/clifftree): Fiery Spiders replace spider spawns in the Inferno cave biome by default
- [Lanterns Belong on Walls](https://modrinth.com/mod/lanterns-bow): Lanterns in deepslate mineshafts are placed on the side of planks on the support beams instead of hanging from the ceiling

The mod contains chest replacement datapacks for the following mods/datapacks:
- [CliffTree](https://modrinth.com/datapack/clifftree)
- Dungeons and Taverns ([main pack](https://modrinth.com/datapack/dungeons-and-taverns) + [vanilla structure overhauls](https://modrinth.com/user/NovaWostra))
- [Enderscape](https://modrinth.com/mod/enderscape)
- [Explorify](https://modrinth.com/datapack/explorify)
- [Formations Nether](https://modrinth.com/mod/formations-nether)
- [Formations Overworld](https://modrinth.com/mod/formations-overworld)

These replace vanilla chests in structures from those mods with Deeper Delvings variants where appropriate. Each mod compatibility pack is toggleable in the config.

## Other features

- **Bonus chests**: Place extra loot chests at random enclosed spots inside structures. Woodland mansions and ocean monuments are supported out of the box, but disabled by default. Data packs can add bonus chests to any structure, see data-driven features.
- **Ore size multipliers**: Scale Overworld ore vein sizes by depth, with configurable multipliers and heights. Data packs can override the curve for any ore in any dimension, see data-driven features.
- **Structure spawn multipliers**: Adjust how often dungeons and mineshafts generate. Data packs can override the multiplier for any structure, see data-driven features.
- **Cave ambient sound frequency**: Adjust how often cave ambient sounds play. Defaults to 6000 ticks, which is 5 minutes (unchanged from vanilla).

## Data-driven features

This is only an overview of the data-driven features that the mod provides. For detailed information and usage instructions see the [data pack guide](https://github.com/pajicadvance/deeper-delvings/blob/main/DATA_PACK_GUIDE.md).

### Structure chest replacements

Replace chests and chest minecarts in any structure or placed feature with any modded chest or chest minecart with a file in `data/<namespace>/deeper_delvings/chest_variant/`. The chest variant toggles in the config enable built-in data packs that use this feature.

```json
{
  "structures": "#minecraft:shipwreck", // ID, list of IDs, or a tag. Optional
  "features": "minecraft:monster_room", // Placed feature ID, list of IDs, or a tag. Optional
  "loot_tables": "minecraft:chests/shipwreck_map", // ID or list of IDs. Optional
  "replace": "minecraft:chest", // ID, list of IDs, or a tag. Optional, defaults to vanilla chest
  "chest": "deeper_delvings:overgrown_chest", // Single ID only. Optional
  "replace_minecarts": "minecraft:chest_minecart", // ID, list of IDs, or a tag. Optional, defaults to vanilla chest minecart
  "minecart": "deeper_delvings:deepslate_chest_minecart", // Single ID only. Optional
  "priority": 1000 // Optional, defaults to 1000
}
```

### Bonus chests

Place extra loot chests at random enclosed spots inside structures. The bonus chest toggles in the config enable built-in data packs that use this feature, none of which are enabled by default. Data packs can add bonus chests to any structure with a file in `data/<namespace>/deeper_delvings/bonus_chest/`. The mod doesn't place any extra chests by default.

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

### Ore size multipliers

Scale Overworld ore vein sizes by depth, with configurable multipliers and heights. Data packs can override the curve for specific ores and dimensions with a file in `data/<namespace>/deeper_delvings/ore_size/`. Multipliers configured this way take priority over the global ore size multipliers in the config. The mod doesn't scale any ores by default.

```json
{
  "blocks": "#c:ores/diamond", // ID, list of IDs, or a tag
  "dimensions": ["minecraft:overworld"], // Optional, defaults to the Overworld
  "top_mult": 1.0, // Multiplier at and above max_y. Optional, defaults to 1
  "bottom_mult": 1.5, // Multiplier at and below min_y. Optional, defaults to 1
  "max_y": 192, // Optional, defaults to 192
  "mid_y": 96, // Height where the multiplier is 1. Optional, defaults to 96
  "min_y": 0, // Optional, defaults to 0
  "priority": 1000 // Optional, defaults to 1000
}
```

### Structure spawn multipliers

Adjust how often dungeons and mineshafts generate. Data packs can override the multiplier for specific placed features and structure sets with a file in `data/<namespace>/deeper_delvings/spawn_multiplier/`. Multipliers configured this way take priority over the global structure spawn multipliers in the config. The mod doesn't apply any spawn multipliers by default.

```json
{
  "placed_features": "minecraft:monster_room_deep", // ID, list of IDs, or a tag. Optional
  "structure_sets": "deeper_delvings:deepslate_mineshafts", // ID, list of IDs, or a tag. Optional
  "multiplier": 1.5,
  "priority": 1000 // Optional, defaults to 1000
}
```
