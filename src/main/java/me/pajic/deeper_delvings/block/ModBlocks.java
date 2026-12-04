package me.pajic.deeper_delvings.block;

import me.pajic.deeper_delvings.DeeperDelvings;
import me.pajic.deeper_delvings.mixin.block.StairBlockAccessor;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.InfestedBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;

public class ModBlocks {

    private static final Map<ResourceKey<Block>, Block> BLOCKS = new LinkedHashMap<>();

    public static final Block MOSSY_COBBLED_DEEPSLATE = create(
            "mossy_cobbled_deepslate", Block::new, Blocks.COBBLED_DEEPSLATE
    );
    public static final Block MOSSY_COBBLED_DEEPSLATE_STAIRS = create(
            "mossy_cobbled_deepslate_stairs",
            properties -> StairBlockAccessor.dd$callInit(MOSSY_COBBLED_DEEPSLATE.defaultBlockState(), properties),
            Blocks.COBBLED_DEEPSLATE_STAIRS
    );
    public static final Block MOSSY_COBBLED_DEEPSLATE_SLAB = create(
            "mossy_cobbled_deepslate_slab", SlabBlock::new, Blocks.COBBLED_DEEPSLATE_SLAB
    );
    public static final Block MOSSY_COBBLED_DEEPSLATE_WALL = create(
            "mossy_cobbled_deepslate_wall", WallBlock::new, Blocks.COBBLED_DEEPSLATE_WALL
    );
    public static final Block MOSSY_DEEPSLATE_BRICKS = create(
            "mossy_deepslate_bricks", Block::new, Blocks.DEEPSLATE_BRICKS
    );
    public static final Block MOSSY_DEEPSLATE_BRICK_STAIRS = create(
            "mossy_deepslate_brick_stairs",
            properties -> StairBlockAccessor.dd$callInit(MOSSY_DEEPSLATE_BRICKS.defaultBlockState(), properties),
            Blocks.DEEPSLATE_BRICK_STAIRS
    );
    public static final Block MOSSY_DEEPSLATE_BRICK_SLAB = create(
            "mossy_deepslate_brick_slab", SlabBlock::new, Blocks.DEEPSLATE_BRICK_SLAB
    );
    public static final Block MOSSY_DEEPSLATE_BRICK_WALL = create(
            "mossy_deepslate_brick_wall", WallBlock::new, Blocks.DEEPSLATE_BRICK_WALL
    );
    public static final Block INFESTED_MOSSY_DEEPSLATE_BRICKS = create(
            "infested_mossy_deepslate_bricks",
            properties -> new InfestedBlock(MOSSY_DEEPSLATE_BRICKS, properties),
            Blocks.INFESTED_DEEPSLATE
    );

    public static final Block CRIMSON_CHEST = createWoodenChest(
            "crimson_chest", "crimson", MapColor.CRIMSON_STEM, SoundType.NETHER_WOOD
    );
    public static final Block WARPED_CHEST = createWoodenChest(
            "warped_chest", "warped", MapColor.WARPED_STEM, SoundType.NETHER_WOOD
    );
    public static final Block MOSSY_CHEST = createWoodenChest(
            "mossy_chest", "mossy", MapColor.COLOR_GREEN, SoundType.WOOD
    );
    public static final Block OVERGROWN_CHEST = createWoodenChest(
            "overgrown_chest", "overgrown", MapColor.WARPED_NYLIUM, SoundType.WOOD
    );
    public static final Block GOLDEN_CHEST = create("golden_chest",
            properties -> new ModChestBlock(
                    DeeperDelvings.id("golden"),
                    SoundEvents.COPPER_CHEST_OPEN,
                    SoundEvents.COPPER_CHEST_CLOSE,
                    properties
            ),
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.GOLD)
                    .strength(3.0F, 6.0F)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()
    );
    public static final Block DEEPSLATE_CHEST = create("deepslate_chest",
            properties -> new ModChestBlock(
                    DeeperDelvings.id("deepslate"),
                    SoundEvents.COPPER_CHEST_OXIDIZED_OPEN,
                    SoundEvents.COPPER_CHEST_OXIDIZED_CLOSE,
                    properties
            ),
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DEEPSLATE)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .strength(3.5F, 6.0F)
                    .sound(SoundType.POLISHED_DEEPSLATE)
                    .requiresCorrectToolForDrops()
    );
    public static final Block MOSSY_DEEPSLATE_CHEST = create("mossy_deepslate_chest",
            properties -> new ModChestBlock(
                    DeeperDelvings.id("mossy_deepslate"),
                    SoundEvents.COPPER_CHEST_OXIDIZED_OPEN,
                    SoundEvents.COPPER_CHEST_OXIDIZED_CLOSE,
                    properties
            ),
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DEEPSLATE)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .strength(3.5F, 6.0F)
                    .sound(SoundType.POLISHED_DEEPSLATE)
                    .requiresCorrectToolForDrops()
    );

    public static final Block SOUL_URN = create("soul_urn",
            properties -> new VesselBlock(VesselType.SOUL_URN, properties),
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BROWN)
                    .strength(1.5F)
                    .sound(SoundType.DECORATED_POT)
                    .noOcclusion()
    );
    public static final Block BASALT_CRUCIBLE = create("basalt_crucible",
            properties -> new VesselBlock(VesselType.BASALT_CRUCIBLE, properties),
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .requiresCorrectToolForDrops()
                    .strength(2.0F, 6.0F)
                    .sound(SoundType.BASALT)
                    .lightLevel(state -> state.getValue(VesselBlock.OPEN) ? 10 : 3)
                    .noOcclusion()
    );
    public static final Block NETHER_BRICK_COFFER = create("nether_brick_coffer",
            properties -> new VesselBlock(VesselType.NETHER_BRICK_COFFER, properties),
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.NETHER)
                    .requiresCorrectToolForDrops()
                    .strength(2.0F, 6.0F)
                    .sound(SoundType.NETHER_BRICKS)
                    .noOcclusion()
    );
    public static final Block PURPUR_RELIQUARY = create("purpur_reliquary",
            properties -> new VesselBlock(VesselType.PURPUR_RELIQUARY, properties),
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_MAGENTA)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresCorrectToolForDrops()
                    .strength(1.5F, 6.0F)
                    .lightLevel(state -> state.getValue(VesselBlock.OPEN) ? 7 : 0)
                    .noOcclusion()
    );

    public static void register(BiConsumer<ResourceKey<Block>, Block> registrar) {
        BLOCKS.forEach(registrar);
    }

    public static Map<ResourceKey<Block>, Block> getBlocks() {
        return BLOCKS;
    }

    private static Block create(String name, Function<BlockBehaviour.Properties, Block> factory, Block copyFrom) {
        return create(name, factory, BlockBehaviour.Properties.ofFullCopy(copyFrom));
    }

    private static Block createWoodenChest(String name, String texture, MapColor mapColor, SoundType soundType) {
        return create(name,
                properties -> new ModChestBlock(
                        DeeperDelvings.id(texture), SoundEvents.CHEST_OPEN, SoundEvents.CHEST_CLOSE, properties
                ),
                BlockBehaviour.Properties.of()
                        .mapColor(mapColor)
                        .instrument(NoteBlockInstrument.BASS)
                        .strength(2.5F)
                        .sound(soundType)
        );
    }

    private static Block create(
            String name,
            Function<BlockBehaviour.Properties, Block> factory,
            BlockBehaviour.Properties properties
    ) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, DeeperDelvings.id(name));
        Block block = factory.apply(properties.setId(key));
        BLOCKS.put(key, block);
        return block;
    }
}
