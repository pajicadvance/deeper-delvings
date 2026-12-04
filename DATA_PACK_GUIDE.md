# Data Pack Guide

Deeper Delvings has four data-driven features that data packs can use:

- [Bonus chests](#bonus-chests): Extra loot chests placed inside structures.
- [Chest variant rules](#chest-variant-rules): Replace the chests and chest minecarts generated in structures and features.
- [Ore size overrides](#ore-size-overrides): Scale ore vein sizes by height.
- [Spawn multiplier overrides](#spawn-multiplier-overrides): Change how often placed features and structure sets generate.

Each feature reads JSON files from its own folder under `data/<namespace>/deeper_delvings/`. A file with the same ID in a data pack higher in the pack list replaces the lower one.

These are world generation registries, so they are read when a world loads. `/reload` does not apply changes, a rejoin or restart is required. Changes only affect chunks that generate after the changes are made.

## Common value formats

| Format | Accepted values | Example |
|---|---|---|
| ID | One registry ID | `"minecraft:chest"` |
| ID list | One ID, a list of IDs, or a tag | `"minecraft:mansion"`, `["minecraft:oak_planks", "minecraft:bookshelf"]`, `"#minecraft:ruined_portal"` |
| Loot table list | One loot table ID or a list of them | `"minecraft:chests/igloo_chest"`, `["minecraft:chests/shipwreck_map", "minecraft:chests/shipwreck_supply"]` |

An ID list cannot contain both tags and IDs. To match a tag and some extra IDs, either create a tag that contains both, or use separate files.

## Priority

Chest variant rules, ore size overrides and spawn multiplier overrides have an optional `priority` field, which is an integer that defaults to `1000`. When several files match the same chest, vein or entry, the file with the highest priority applies. Files with the same priority are ordered by file ID.

The built-in chest variant rules use the default priority. To take precedence over them, use a priority above `1000`. To only apply where no other file matches, use a priority below `1000`.

## Bonus chests

Bonus chests place extra loot chests at random enclosed spots inside a structure. Files go in `data/<namespace>/deeper_delvings/bonus_chest/`.

| Field | Format | Required | Description |
|---|---|---|---|
| `structures` | ID list | Yes | Structures to place chests in. |
| `floor_blocks` | ID list | Yes | Blocks a chest can stand on. |
| `space_blocks` | ID list | No | Blocks that count as empty space. Defaults to `#minecraft:air`. |
| `chance` | Number from 0 to 1 | Yes | Chance for each valid spot to get a chest. |
| `loot_table` | ID | Yes | Loot table of the chests. |
| `chest_block` | ID | No | Chest block to place. Defaults to `minecraft:chest`. |

A spot is valid when:

1. It is inside the structure's bounding box.
2. The block below is a floor block and the spot itself is a space block.
3. There is a solid block somewhere above the spot inside the bounding box (indoors).
4. At least one horizontal neighbor is not a space block, so the chest stands against a wall.

The chest faces away from the wall where possible. It is waterlogged when placed in water, if the block supports it. If `chest_block` is one of this mod's chest variants, the block set in the config for that variant is placed instead.

Because every valid spot rolls `chance`, it's recommended to use small values for the amount of extra chests to be reasonable. The built-in woodland mansion file uses `0.0039` and the ocean monument file uses `0.0025`, which results in an average of 5 to 7 extra chests.

### Example: Woodland mansion

This is a built-in data pack, enabled with the `bonusChests.mansionChests` config option:

```json
{
  "structures": "minecraft:mansion",
  "floor_blocks": [
    "minecraft:birch_planks",
    "minecraft:oak_planks",
    "minecraft:bookshelf"
  ],
  "chance": 0.0039,
  "loot_table": "deeper_delvings:chests/woodland_mansion"
}
```

### Example: Underwater chests

This is a built-in data pack, enabled with the `bonusChests.monumentChests` config option. It uses a custom block tag for `space_blocks` so that water also counts as empty space:

```json
{
  "structures": "minecraft:monument",
  "floor_blocks": [
    "minecraft:prismarine",
    "minecraft:prismarine_bricks"
  ],
  "space_blocks": "#deeper_delvings:ocean_monument_bonus_chest_space",
  "chance": 0.0025,
  "loot_table": "deeper_delvings:chests/ocean_monument",
  "chest_block": "deeper_delvings:overgrown_chest"
}
```

`data/deeper_delvings/tags/block/ocean_monument_bonus_chest_space.json`:

```json
{
  "values": [
    "#minecraft:air",
    "minecraft:water"
  ]
}
```

### Example: All villages

```json
{
  "structures": "#minecraft:village",
  "floor_blocks": "#minecraft:planks",
  "chance": 0.002,
  "loot_table": "minecraft:chests/village/village_plains_house"
}
```

## Chest variant rules

Chest variant rules replace the chests and chest minecarts generated in structures and features. The mod's own structure replacements use these rules. Each replacement config option turns on a built-in data pack with its rules. Files go in `data/<namespace>/deeper_delvings/chest_variant/`.

| Field | Format | Required | Description |
|---|---|---|---|
| `structures` | ID list | No* | Structures the rule applies in. |
| `features` | ID list | No* | Placed features the rule applies in. |
| `loot_tables` | Loot table list | No* | Loot tables the container must have. |
| `replace` | ID list | No | Blocks to replace. Defaults to `minecraft:chest`. |
| `chest` | ID | No** | Chest block to place instead. |
| `replace_minecarts` | ID list | No | Entities to replace. Defaults to `minecraft:chest_minecart`. |
| `minecart` | ID | No** | Chest minecart to spawn instead. |
| `priority` | Integer | No | Rules with a higher priority are checked first. Defaults to `1000`. See [priority](#priority). |

\* At least one of `structures`, `features` and `loot_tables` must be set.
\** At least one of `chest` and `minecart` must be set.

### Rule matching

- A rule applies only when every condition it sets matches.
- `structures` matches containers placed during structure generation. `features` matches containers during placed feature generation.
- `loot_tables` matches a container by its loot table. This also works for structures from other mods, as long as they keep the vanilla loot tables. A rule with only `loot_tables` applies everywhere that loot table appears.
- Rules are checked from the highest `priority` down, and then by file ID. The first rule that matches wins, so a more specific rule needs a higher priority than a general one.
- A rule never replaces a block or entity that is not in its `replace` or `replace_minecarts` list.
- The new chest keeps the loot table, seed, facing, chest type and waterlogged state of the old one where it has those properties.

### Using this mod's variants

If `chest` or `minecart` is one of this mod's variants, the block or entity set in the config for that variant is placed instead. For example, a rule that places `deeper_delvings:golden_chest` places whatever the `chestVariants.goldenChest` option is set to.

The mod's variants are disabled when all the features that use them are disabled. A disabled variant has no recipe, loot table or creative tab entry, and its item cannot be used. Rules should only reference variants that are enabled.

Containers from other mods can be used directly. A chest block must have a horizontal facing property and a container block entity. A chest minecart must be a minecart with a container. Invalid entries fall back to the vanilla chest or chest minecart.

### Built-in rules

| Config option | Data pack | Replacement |
|---|---|---|
| `goldenBastionChests` | `golden_bastion_chests` | Golden chests in bastion remnants |
| `goldenRuinedPortalChests` | `golden_ruined_portal_chests` | Golden chests in ruined portals |
| `deepslateAncientCityChests` | `deepslate_ancient_city_chests` | Deepslate chests in ancient cities |
| `fortressCoffers` | `fortress_coffers` | Nether brick coffers in nether fortresses |
| `endCityReliquaries` | `end_city_reliquaries` | Purpur reliquaries in end cities and end ships |
| `mossyStructureChests` | `mossy_structure_chests` | Mossy chests in dungeons, jungle temples and strongholds |
| `overgrownStructureChests` | `overgrown_structure_chests` | Overgrown chests in shipwrecks, ocean ruins and buried treasure |

Each pack matches its structures by ID and by their vanilla loot tables, in separate files. The rule files are in `data/deeper_delvings/deeper_delvings/chest_variant/` inside each pack. A data pack can change a built-in rule with a file of the same ID. To turn a built-in pack off, use its config option.

Deepslate and Nether dungeons and mineshafts place their containers directly and do not use rules.

### Example: Structures from another mod

Overgrown chests in every structure in a tag from another mod:

```json
{
  "structures": "#example_mod:underwater_ruins",
  "chest": "deeper_delvings:overgrown_chest"
}
```

### Example: Loot tables only

Golden chests wherever the bastion treasure loot table is used, including structures from other mods that use the loot table:

```json
{
  "loot_tables": "minecraft:chests/bastion_treasure",
  "chest": "deeper_delvings:golden_chest"
}
```

### Example: One room in a structure

The built-in mossy rule makes all stronghold chests mossy. This rule has a higher priority, and makes only the library chests golden:

```json
{
  "structures": "minecraft:stronghold",
  "loot_tables": "minecraft:chests/stronghold_library",
  "chest": "deeper_delvings:golden_chest",
  "priority": 1010
}
```

### Example: Placed features

Mossy chests in vanilla dungeons:

```json
{
  "features": [
    "minecraft:monster_room",
    "minecraft:monster_room_deep"
  ],
  "chest": "deeper_delvings:mossy_chest"
}
```

### Example: Chest minecarts

Deepslate chest minecarts in the mineshafts of another mod:

```json
{
  "structures": "example_mod:deep_mineshaft",
  "minecart": "deeper_delvings:deepslate_chest_minecart"
}
```

### Example: Other containers

Replace both chests and trapped chests in a structure with a container from another mod:

```json
{
  "structures": "example_mod:frozen_tomb",
  "replace": [
    "minecraft:chest",
    "minecraft:trapped_chest"
  ],
  "chest": "example_mod:frozen_chest"
}
```

## Ore size overrides

Ore size overrides scale the size of ore veins depending on their height. Files go in `data/<namespace>/deeper_delvings/ore_size/`.

| Field | Format | Required | Description |
|---|---|---|---|
| `blocks` | ID list | Yes | Ore blocks the override applies to. |
| `dimensions` | List of dimension IDs | No | Dimensions the override applies in. Defaults to `["minecraft:overworld"]`. |
| `top_mult` | Number, 0 or more | No | Multiplier at and above `max_y`. Defaults to `1`. |
| `bottom_mult` | Number, 0 or more | No | Multiplier at and below `min_y`. Defaults to `1`. |
| `max_y` | Integer | No | Defaults to `192`. |
| `mid_y` | Integer | No | Height where the multiplier is `1`. Defaults to `96`. |
| `min_y` | Integer | No | Defaults to `0`. |
| `priority` | Integer | No | Overrides with a higher priority apply first. Defaults to `1000`. See [priority](#priority). |

`max_y` must be greater than `mid_y`, and `mid_y` must be greater than `min_y`.

The multiplier changes linearly from `top_mult` at `max_y` to `1` at `mid_y`, and from `1` at `mid_y` to `bottom_mult` at `min_y`. It stays at `top_mult` above `max_y` and at `bottom_mult` below `min_y`. A multiplier of `1.5` makes veins 50% larger.

An override applies to a vein that places any of its blocks in one of its dimensions. Overrides take priority over the `oreSizeMultipliers` config values. The config values apply to all blocks in the `#c:ores` tag in the Overworld. When several overrides match the same vein, only the one with the highest priority applies.

### Example: Larger diamond veins deep down

```json
{
  "blocks": "#c:ores/diamond",
  "bottom_mult": 1.5,
  "max_y": 16,
  "mid_y": 0,
  "min_y": -64
}
```

Diamond veins are normal size at Y 0 and above, and grow to 1.5 times their size at Y -64.

### Example: Smaller coal veins at the surface

```json
{
  "blocks": [
    "minecraft:coal_ore",
    "minecraft:deepslate_coal_ore"
  ],
  "top_mult": 0.5
}
```

### Example: Nether ores

```json
{
  "blocks": [
    "minecraft:nether_gold_ore",
    "minecraft:nether_quartz_ore"
  ],
  "dimensions": ["minecraft:the_nether"],
  "top_mult": 0.75,
  "bottom_mult": 1.25,
  "max_y": 120,
  "mid_y": 64,
  "min_y": 10
}
```

To keep a block at its vanilla size while the config multipliers are set, add an override with only `blocks`, since all multipliers default to `1`.

## Spawn multiplier overrides

Spawn multiplier overrides change how often placed features and structure sets generate. Files go in `data/<namespace>/deeper_delvings/spawn_multiplier/`.

| Field | Format | Required | Description |
|---|---|---|---|
| `placed_features` | ID list | No* | Placed features to scale. |
| `structure_sets` | ID list | No* | Structure sets to scale. |
| `multiplier` | Number, 0 or more | Yes | Multiplier to apply. `0` disables generation. |
| `priority` | Integer | No | Overrides with a higher priority apply first. Defaults to `1000`. See [priority](#priority). |

\* At least one of `placed_features` and `structure_sets` must be set.

- Placed features have their count placement scaled. A count of 2 with a multiplier of 1.5 places 3 features. A fractional result rounds up or down at random.
- Structure sets have their spawn chance scaled.
- Overrides take priority over the `structureSpawnMultipliers` config values, which only apply to dungeons and mineshafts. Overrides work on any placed feature or structure set.
- When several overrides target the same entry, only the one with the highest priority applies.
- A placed feature without a count placement is not affected.

### Example: More deep dungeons

```json
{
  "placed_features": "minecraft:monster_room_deep",
  "multiplier": 1.5
}
```

### Example: Fewer deepslate mineshafts

```json
{
  "structure_sets": "deeper_delvings:deepslate_mineshafts",
  "multiplier": 0.5
}
```

### Example: Both in one file

```json
{
  "placed_features": [
    "minecraft:monster_room",
    "minecraft:monster_room_deep"
  ],
  "structure_sets": "minecraft:mineshafts",
  "multiplier": 2
}
```

### Example: Disable a structure

```json
{
  "structure_sets": "minecraft:shipwrecks",
  "multiplier": 0
}
```
