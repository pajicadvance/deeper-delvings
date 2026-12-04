package me.pajic.deeper_delvings.gametest;

import me.pajic.deeper_delvings.block.ModBlocks;
import me.pajic.deeper_delvings.entity.ModEntities;
import me.pajic.deeper_delvings.worldgen.ChestVariants;
import me.pajic.deeper_delvings.worldgen.chest.ChestRuleContext;
import me.pajic.deeper_delvings.worldgen.dungeon.DeepslateDungeon;
import me.pajic.deeper_delvings.worldgen.dungeon.NetherDungeonType;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
//~ if <26.2 'entity.EntityTypes;' -> 'entity.EntityType;'
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;

public class FeatureGameTests {

    private static final int ATTEMPTS = 8;
    private static final ResourceKey<LootTable> SIMPLE_DUNGEON = TestWorldgen.lootTable("minecraft:chests/simple_dungeon");

    @GameTest
    public void deepslateDungeonsGenerateBelowZero(GameTestHelper helper) {
        Holder<PlacedFeature> feature = TestWorldgen.placedFeature(helper.getLevel(), "minecraft:monster_room_deep");
        Dungeon dungeon = placeMonsterRoom(helper, -30, Blocks.DEEPSLATE, origin -> ChestRuleContext.withFeature(
                feature.value(), () -> TestWorldgen.placeConfiguredFeature(helper.getLevel(), feature, origin.getX(), origin)
        ));
        Block chest = ChestVariants.configuredChest(ModBlocks.MOSSY_DEEPSLATE_CHEST);
        dungeon.chests().forEach(container -> {
            helper.assertTrue(container.state().is(chest), "Deepslate dungeon chest is " + container.state());
            helper.assertValueEqual(container.lootTable(), DeepslateDungeon.LOOT_TABLE, "deepslate dungeon loot table");
        });
        helper.assertTrue(dungeon.count(ModBlocks.MOSSY_COBBLED_DEEPSLATE) > 0, "Deepslate dungeon has no mossy cobbled deepslate");
        helper.assertTrue(dungeon.count(Blocks.COBBLED_DEEPSLATE) > 0, "Deepslate dungeon has no cobbled deepslate");
        helper.assertValueEqual(dungeon.count(Blocks.MOSSY_COBBLESTONE), 0, "mossy cobblestone");
        helper.assertValueEqual(dungeon.count(Blocks.COBBLESTONE), 0, "cobblestone");
        helper.succeed();
    }

    @GameTest
    public void dungeonsAboveZeroUseMossyChests(GameTestHelper helper) {
        Holder<PlacedFeature> feature = TestWorldgen.placedFeature(helper.getLevel(), "minecraft:monster_room");
        Dungeon dungeon = placeMonsterRoom(helper, 40, Blocks.STONE, origin -> ChestRuleContext.withFeature(
                feature.value(), () -> TestWorldgen.placeConfiguredFeature(helper.getLevel(), feature, origin.getX(), origin)
        ));
        Block chest = ChestVariants.resolveChest(ModBlocks.MOSSY_CHEST);
        dungeon.chests().forEach(container -> {
            helper.assertTrue(container.state().is(chest), "Dungeon chest is " + container.state());
            helper.assertValueEqual(container.lootTable(), SIMPLE_DUNGEON, "dungeon loot table");
        });
        helper.assertTrue(dungeon.count(Blocks.MOSSY_COBBLESTONE) > 0, "Dungeon has no mossy cobblestone");
        helper.assertValueEqual(dungeon.count(ModBlocks.MOSSY_COBBLED_DEEPSLATE), 0, "mossy cobbled deepslate");
        helper.succeed();
    }

    @GameTest
    public void dungeonsOutsideRuleContextKeepVanillaChests(GameTestHelper helper) {
        Holder<PlacedFeature> feature = TestWorldgen.placedFeature(helper.getLevel(), "minecraft:monster_room");
        Dungeon dungeon = placeMonsterRoom(helper, 40, Blocks.STONE, origin ->
                TestWorldgen.placeConfiguredFeature(helper.getLevel(), feature, origin.getX(), origin)
        );
        dungeon.chests().forEach(container -> helper.assertTrue(container.state().is(Blocks.CHEST), "Dungeon chest is " + container.state()));
        helper.succeed();
    }

    @GameTest
    public void placedFeatureRulesApplyDuringPlacement(GameTestHelper helper) {
        Holder<PlacedFeature> feature = TestWorldgen.placedFeature(helper.getLevel(), "deeper_delvings_test:monster_room");
        Dungeon dungeon = placeMonsterRoom(helper, 40, Blocks.STONE, origin ->
                TestWorldgen.placeFeature(helper.getLevel(), feature, origin.getX(), origin)
        );
        Block chest = ChestVariants.resolveChest(ModBlocks.OVERGROWN_CHEST);
        dungeon.chests().forEach(container -> helper.assertTrue(container.state().is(chest), "Dungeon chest is " + container.state()));
        helper.succeed();
    }

    @GameTest
    public void netherWastesDungeonsGenerate(GameTestHelper helper) {
        assertNetherDungeon(helper, NetherDungeonType.NETHER_WASTES, origin -> {
            ServerLevel level = helper.getLevel();
            TestWorldgen.fillBlocks(level, origin.offset(-7, -2, -7), origin.offset(7, 5, 7), Blocks.NETHERRACK.defaultBlockState());
            TestWorldgen.fillBlocks(level, origin.offset(-8, 0, 0), origin.offset(-2, 1, 0), Blocks.AIR.defaultBlockState());
        });
    }

    @GameTest
    public void soulSandValleyDungeonsGenerate(GameTestHelper helper) {
        assertNetherDungeon(helper, NetherDungeonType.SOUL_SAND_VALLEY, origin -> platform(helper, origin, Blocks.SOUL_SAND));
    }

    @GameTest
    public void basaltDeltasDungeonsGenerate(GameTestHelper helper) {
        assertNetherDungeon(helper, NetherDungeonType.BASALT_DELTAS, origin -> platform(helper, origin, Blocks.BASALT));
    }

    @GameTest
    public void crimsonForestDungeonsGenerate(GameTestHelper helper) {
        assertNetherDungeon(helper, NetherDungeonType.CRIMSON_FOREST, origin -> platform(helper, origin, Blocks.CRIMSON_NYLIUM));
    }

    @GameTest
    public void warpedForestDungeonsGenerate(GameTestHelper helper) {
        assertNetherDungeon(helper, NetherDungeonType.WARPED_FOREST, origin -> platform(helper, origin, Blocks.WARPED_NYLIUM));
    }

    @GameTest
    public void oreSizeOverridesCanDisableOres(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos gold = TestWorldgen.nextRegionOrigin(40);
        BlockPos emerald = TestWorldgen.nextRegionOrigin(40);
        for (BlockPos origin : List.of(gold, emerald)) {
            TestWorldgen.fillBlocks(level, origin.offset(-8, -8, -8), origin.offset(8, 8, 8), Blocks.STONE.defaultBlockState());
        }
        for (int seed = 0; seed < 4; seed++) {
            TestWorldgen.placeFeature(level, TestWorldgen.placedFeature(level, "deeper_delvings_test:gold_block_ore"), seed, gold);
            TestWorldgen.placeFeature(level, TestWorldgen.placedFeature(level, "deeper_delvings_test:emerald_block_ore"), seed, emerald);
        }
        helper.assertValueEqual(count(level, gold, 8, Blocks.GOLD_BLOCK), 0, "gold blocks placed by a disabled ore");
        helper.assertTrue(count(level, emerald, 8, Blocks.EMERALD_BLOCK) > 0, "Unscaled ore placed no blocks");
        helper.succeed();
    }

    private static void assertNetherDungeon(GameTestHelper helper, NetherDungeonType type, Consumer<BlockPos> terrain) {
        ServerLevel level = helper.getLevel();
        Holder<PlacedFeature> feature = TestWorldgen.placedFeature(level, type.placedFeature().identifier().toString());
        Map<NetherDungeonType, Set<EntityType<?>>> mobs = Map.of(
                //~ if <26.2 'EntityTypes.' -> 'EntityType.'
                NetherDungeonType.NETHER_WASTES, Set.of(EntityTypes.BLAZE, ModEntities.FIERY_SPIDER),
                //~ if <26.2 'EntityTypes.' -> 'EntityType.'
                NetherDungeonType.SOUL_SAND_VALLEY, Set.of(EntityTypes.WITHER_SKELETON, EntityTypes.SKELETON),
                //~ if <26.2 'EntityTypes.' -> 'EntityType.'
                NetherDungeonType.BASALT_DELTAS, Set.of(EntityTypes.MAGMA_CUBE),
                //~ if <26.2 'EntityTypes.' -> 'EntityType.'
                NetherDungeonType.CRIMSON_FOREST, Set.of(EntityTypes.HOGLIN),
                //~ if <26.2 'EntityTypes.' -> 'EntityType.'
                NetherDungeonType.WARPED_FOREST, Set.of(EntityTypes.ENDERMAN)
        );
        for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
            BlockPos origin = TestWorldgen.nextRegionOrigin(80);
            terrain.accept(origin);
            if (!TestWorldgen.placeConfiguredFeature(level, feature, attempt, origin)) continue;
            BoundingBox box = new BoundingBox(origin).inflatedBy(16);
            List<TestWorldgen.Container> chests = TestWorldgen.chests(level, box);
            if (chests.isEmpty()) continue;
            for (TestWorldgen.Container chest : chests) {
                helper.assertTrue(chest.state().is(type.chestBlock()), type + " dungeon chest is " + chest.state());
                helper.assertValueEqual(chest.lootTable(), type.lootTable(), type + " dungeon loot table");
            }
            List<EntityType<?>> spawners = spawners(level, box);
            helper.assertValueEqual(spawners.size(), 1, type + " dungeon spawner count");
            helper.assertTrue(mobs.get(type).contains(spawners.getFirst()), type + " dungeon spawns " + spawners.getFirst());
            helper.succeed();
            return;
        }
        helper.fail(type + " dungeon did not generate with a chest");
    }

    private static List<EntityType<?>> spawners(ServerLevel level, BoundingBox box) {
        List<EntityType<?>> types = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
            if (level.getBlockEntity(pos) instanceof SpawnerBlockEntity spawner) {
                Entity entity = spawner.getSpawner().getOrCreateDisplayEntity(level, pos);
                if (entity != null) types.add(entity.getType());
            }
        }
        return types;
    }

    private static void platform(GameTestHelper helper, BlockPos origin, Block floor) {
        ServerLevel level = helper.getLevel();
        TestWorldgen.fillBlocks(level, origin.offset(-10, -3, -10), origin.offset(10, -1, 10), floor.defaultBlockState());
    }

    private static Dungeon placeMonsterRoom(GameTestHelper helper, int y, Block terrain, Function<BlockPos, Boolean> place) {
        ServerLevel level = helper.getLevel();
        for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
            BlockPos origin = TestWorldgen.nextRegionOrigin(y).offset(attempt, 0, 0);
            TestWorldgen.fillBlocks(level, origin.offset(-6, -2, -6), origin.offset(6, 5, 6), terrain.defaultBlockState());
            TestWorldgen.fillBlocks(level, origin.offset(-7, 0, 0), origin.offset(-2, 1, 0), Blocks.AIR.defaultBlockState());
            if (!place.apply(origin)) continue;
            BoundingBox box = new BoundingBox(origin).inflatedBy(6);
            List<TestWorldgen.Container> chests = TestWorldgen.chests(level, box);
            if (chests.isEmpty()) continue;
            helper.assertValueEqual(spawners(level, box).size(), 1, "dungeon spawner count");
            return new Dungeon(level, box, chests);
        }
        helper.fail("Dungeon did not generate with a chest");
        throw new IllegalStateException();
    }

    private static int count(ServerLevel level, BlockPos center, int radius, Block block) {
        int count = 0;
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, -radius, -radius), center.offset(radius, radius, radius))) {
            BlockState state = level.getBlockState(pos);
            if (state.is(block)) count++;
        }
        return count;
    }

    private record Dungeon(ServerLevel level, BoundingBox box, List<TestWorldgen.Container> chests) {

        int count(Block block) {
            int count = 0;
            for (BlockPos pos : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
                if (level.getBlockState(pos).is(block)) count++;
            }
            return count;
        }
    }
}
