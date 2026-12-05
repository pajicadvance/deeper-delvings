### Nether dungeons
- Unique variant for each Nether biome:
  - **Nether wastes**: Nether brick rooms built into the netherrack next to caves, with a Fiery Spider spawner, nether brick coffers instead of chests, and a configurable chance for the spawner to be replaced with a blaze spawner.
  - **Soul sand valleys**: Partly decayed fossils resting on the valley floor, shaped as a ribcage, a spine arch, a giant skull or scattered bones, with a skeleton spawner, soul urns instead of chests, and a configurable chance for the spawner to be replaced with a wither skeleton spawner.
  - **Basalt deltas**: Rings of basalt columns around a shallow lava pool, with a magma cube spawner on a magma block in the middle, and basalt crucibles instead of chests.
  - **Crimson forests**: Giant crimson fungi with a thick trunk, a hoglin spawner room inside the cap, and crimson chests instead of normal chests.
  - **Warped forests**: Giant warped fungi with a thick trunk, an enderman spawner room inside the cap, and warped chests instead of normal chests.
- All chests use a shared Nether dungeon loot table with an extra biome-themed pool.
- Config options to toggle each Nether dungeon variant and to adjust the blaze and wither skeleton spawner chances.

### Chest variants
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
- Added config options to use chests and chest minecarts from other mods in place of the variants from the mod. Each variant is disabled when all features that use it are disabled.
- Structure chest replacements are data driven through chest variant rules, so data packs can replace chests and chest minecarts in any structure or placed feature, or by loot table. Rules are checked by priority, which defaults to 1000. The golden, deepslate, mossy, overgrown, nether brick coffer and purpur reliquary replacements are built-in rule data packs that are enabled when their config option is on.
- The mod comes with built-in chest replacement datapacks for CliffTree, Enderscape, Dungeons and Taverns main pack + vanilla structure overhauls, Explorify, Formations Nether and Formations Overworld, which are toggleable in the config.

### Other changes
- Bonus chests are now data driven, so data packs can add bonus chests to any structure. The woodland mansion and ocean monument configs moved to built-in data packs that are enabled by default when their config option is on.
- Per-ore size multiplier overrides are now data driven and removed from the config, so data packs can set multipliers for any ore. Overrides can now target block tags and other dimensions, and overlapping overrides are resolved by a priority field that defaults to 1000.
- Per-variant dungeon and mineshaft spawn multiplier overrides are now data driven and removed from the config, so data packs can set multipliers for any structure. Overrides can now target tags and any placed feature or structure set, and overlapping overrides are resolved by a priority field that defaults to 1000.
