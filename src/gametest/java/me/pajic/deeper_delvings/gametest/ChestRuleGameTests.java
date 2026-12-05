package me.pajic.deeper_delvings.gametest;

import me.pajic.deeper_delvings.DeeperDelvings;
import me.pajic.deeper_delvings.block.ModBlocks;
import me.pajic.deeper_delvings.entity.ModEntities;
import me.pajic.deeper_delvings.pack.ModDataPacks;
import me.pajic.deeper_delvings.worldgen.ChestVariants;
import me.pajic.deeper_delvings.worldgen.chest.ChestRuleContext;
import me.pajic.deeper_delvings.worldgen.chest.ChestVariantRules;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.Direction;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
//~ if <26.2 'entity.EntityTypes;' -> 'entity.EntityType;'
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class ChestRuleGameTests {

    private static final BlockState CHEST = Blocks.CHEST.defaultBlockState();

    @GameTest
    public void lootTableRulesReplaceChests(GameTestHelper helper) {
        assertReplacement(helper, CHEST, loot("golden"), ModBlocks.GOLDEN_CHEST);
        assertReplacement(helper, CHEST, loot("unknown"), Blocks.CHEST);
        assertReplacement(helper, CHEST, null, Blocks.CHEST);
        helper.succeed();
    }

    @GameTest
    public void builtInLootTableRulesReplaceChests(GameTestHelper helper) {
        assertReplacement(helper, CHEST, vanillaLoot("ancient_city"), ModBlocks.DEEPSLATE_CHEST);
        assertReplacement(helper, CHEST, vanillaLoot("ancient_city_ice_box"), ModBlocks.DEEPSLATE_CHEST);
        assertReplacement(helper, CHEST, vanillaLoot("end_city_treasure"), ModBlocks.PURPUR_RELIQUARY);
        assertReplacement(helper, CHEST, vanillaLoot("nether_bridge"), ModBlocks.NETHER_BRICK_COFFER);
        assertReplacement(helper, CHEST, vanillaLoot("bastion_treasure"), ModBlocks.GOLDEN_CHEST);
        assertReplacement(helper, CHEST, vanillaLoot("ruined_portal"), ModBlocks.GOLDEN_CHEST);
        assertReplacement(helper, CHEST, vanillaLoot("jungle_temple"), ModBlocks.MOSSY_CHEST);
        assertReplacement(helper, CHEST, vanillaLoot("stronghold_library"), ModBlocks.MOSSY_CHEST);
        assertReplacement(helper, CHEST, vanillaLoot("shipwreck_treasure"), ModBlocks.OVERGROWN_CHEST);
        assertReplacement(helper, CHEST, vanillaLoot("buried_treasure"), ModBlocks.OVERGROWN_CHEST);
        assertReplacement(helper, CHEST, vanillaLoot("simple_dungeon"), Blocks.CHEST);
        assertReplacement(helper, CHEST, vanillaLoot("desert_pyramid"), Blocks.CHEST);
        helper.succeed();
    }

    @GameTest
    public void compatLootTableRulesReplaceChests(GameTestHelper helper) {
        assertReplacement(helper, CHEST, compatLoot("clifftree:chests/shipwreck_map"), ModBlocks.OVERGROWN_CHEST);
        assertReplacement(helper, CHEST, compatLoot("enderscape:stronghold/chest/altar"), ModBlocks.MOSSY_CHEST);
        assertReplacement(helper, CHEST, compatLoot("enderscape:mirestone_ruins/chest"), ModBlocks.PURPUR_RELIQUARY);
        assertReplacement(helper, CHEST, compatLoot("nova_structures:chests/surface_dungeon/main_loot"), ModBlocks.MOSSY_CHEST);
        assertReplacement(helper, CHEST, compatLoot("nova_structures:chests/stronghold/library_eye"), ModBlocks.MOSSY_CHEST);
        assertReplacement(helper, CHEST, compatLoot("nova_structures:chests/conduit_ruin/conduit_ruin_big"), ModBlocks.OVERGROWN_CHEST);
        assertReplacement(helper, CHEST, compatLoot("nova_structures:chests/piglin_outstation/outstation_treasure"), ModBlocks.GOLDEN_CHEST);
        assertReplacement(helper, CHEST, compatLoot("nova_structures:chests/ancient_city_house"), ModBlocks.DEEPSLATE_CHEST);
        assertReplacement(helper, CHEST, compatLoot("minecraft:chests/nether_fortress/fort_inside"), ModBlocks.NETHER_BRICK_COFFER);
        assertReplacement(helper, CHEST, compatLoot("nova_structures:chests/nether_tower/nether_crimson_tower_chart_lesser"), ModBlocks.CRIMSON_CHEST);
        assertReplacement(helper, CHEST, compatLoot("nova_structures:chests/nether_tower/nether_warped_tower_chart_lesser"), ModBlocks.WARPED_CHEST);
        assertReplacement(helper, CHEST, compatLoot("nova_structures:chests/nether_tower/nether_soul_tower_chart_lesser"), ModBlocks.SOUL_URN);
        assertReplacement(helper, CHEST, compatLoot("nova_structures:chests/end_castle/supply"), ModBlocks.PURPUR_RELIQUARY);
        assertReplacement(helper, CHEST, compatLoot("formationsnether:sphere_cage/piglin"), ModBlocks.GOLDEN_CHEST);
        assertReplacement(helper, CHEST, compatLoot("formationsoverworld:raft"), ModBlocks.OVERGROWN_CHEST);
        assertReplacement(helper, CHEST, compatLoot("nova_structures:chests/dungeon_1"), Blocks.CHEST);
        helper.succeed();
    }

    @GameTest
    public void compatRulesNeedTheirVariantPack(GameTestHelper helper) {
        helper.assertTrue(ModDataPacks.compatRuleEnabled(DeeperDelvings.id("compat/mod/golden_bastion_chests/rule")), "Enabled pack gate was rejected");
        helper.assertFalse(ModDataPacks.compatRuleEnabled(DeeperDelvings.id("compat/mod/woodland_mansion_bonus_chests/rule")), "Disabled pack gate was accepted");
        helper.assertFalse(ModDataPacks.compatRuleEnabled(DeeperDelvings.id("compat/mod/unknown_pack/rule")), "Unknown pack gate was accepted");
        helper.assertTrue(ModDataPacks.compatRuleEnabled(DeeperDelvings.id("compat/rule")), "Ungated compat rule was rejected");
        helper.assertTrue(ModDataPacks.compatRuleEnabled(Identifier.fromNamespaceAndPath("other", "compat/mod/unknown_pack/rule")), "Rule from another namespace was rejected");
        helper.succeed();
    }

    @GameTest
    public void rulesCopyChestProperties(GameTestHelper helper) {
        BlockState original = CHEST
                .setValue(ChestBlock.FACING, Direction.EAST)
                .setValue(ChestBlock.TYPE, ChestType.LEFT)
                .setValue(ChestBlock.WATERLOGGED, true);
        BlockState replaced = ChestVariantRules.replaceBlock(access(helper), original, loot("golden"));
        helper.assertTrue(replaced.is(ChestVariants.resolveChest(ModBlocks.GOLDEN_CHEST)), "Chest was replaced with " + replaced);
        helper.assertValueEqual(replaced.getValue(ChestBlock.FACING), Direction.EAST, "facing");
        helper.assertValueEqual(replaced.getValue(ChestBlock.TYPE), ChestType.LEFT, "chest type");
        helper.assertValueEqual(replaced.getValue(ChestBlock.WATERLOGGED), true, "waterlogged");
        helper.succeed();
    }

    @GameTest
    public void higherPriorityRulesWin(GameTestHelper helper) {
        assertReplacement(helper, CHEST, loot("priority"), ModBlocks.DEEPSLATE_CHEST);
        helper.succeed();
    }

    @GameTest
    public void equalPriorityRulesAreOrderedById(GameTestHelper helper) {
        assertReplacement(helper, CHEST, loot("tie"), ModBlocks.MOSSY_CHEST);
        helper.succeed();
    }

    @GameTest
    public void rulesOnlyReplaceListedBlocks(GameTestHelper helper) {
        BlockState trapped = Blocks.TRAPPED_CHEST.defaultBlockState();
        assertReplacement(helper, trapped, loot("trapped"), ModBlocks.MOSSY_CHEST);
        assertReplacement(helper, CHEST, loot("trapped"), Blocks.CHEST);
        assertReplacement(helper, trapped, loot("golden"), Blocks.TRAPPED_CHEST);
        assertReplacement(helper, Blocks.BARREL.defaultBlockState(), loot("golden"), Blocks.BARREL);
        helper.succeed();
    }

    @GameTest
    public void invalidChestRulesKeepTheOriginalChest(GameTestHelper helper) {
        assertReplacement(helper, CHEST, loot("invalid"), Blocks.CHEST);
        helper.succeed();
    }

    @GameTest
    public void structureRulesNeedStructureContext(GameTestHelper helper) {
        Structure igloo = structure(helper, "minecraft:igloo");
        Structure swampHut = structure(helper, "minecraft:swamp_hut");
        assertReplacement(helper, CHEST, null, Blocks.CHEST);
        ChestRuleContext.withStructure(igloo, () -> assertReplacement(helper, CHEST, null, ModBlocks.OVERGROWN_CHEST));
        ChestRuleContext.withStructure(swampHut, () -> {
            assertReplacement(helper, CHEST, null, Blocks.CHEST);
            assertReplacement(helper, CHEST, loot("swamp"), ModBlocks.GOLDEN_CHEST);
        });
        assertReplacement(helper, CHEST, loot("swamp"), Blocks.CHEST);
        helper.succeed();
    }

    @GameTest
    public void builtInStructureRulesMatchStructures(GameTestHelper helper) {
        assertStructureReplacement(helper, "minecraft:ancient_city", ModBlocks.DEEPSLATE_CHEST);
        assertStructureReplacement(helper, "minecraft:end_city", ModBlocks.PURPUR_RELIQUARY);
        assertStructureReplacement(helper, "minecraft:fortress", ModBlocks.NETHER_BRICK_COFFER);
        assertStructureReplacement(helper, "minecraft:bastion_remnant", ModBlocks.GOLDEN_CHEST);
        assertStructureReplacement(helper, "minecraft:ruined_portal_mountain", ModBlocks.GOLDEN_CHEST);
        assertStructureReplacement(helper, "minecraft:jungle_pyramid", ModBlocks.MOSSY_CHEST);
        assertStructureReplacement(helper, "minecraft:stronghold", ModBlocks.MOSSY_CHEST);
        assertStructureReplacement(helper, "minecraft:ocean_ruin_warm", ModBlocks.OVERGROWN_CHEST);
        assertStructureReplacement(helper, "minecraft:shipwreck_beached", ModBlocks.OVERGROWN_CHEST);
        assertStructureReplacement(helper, "minecraft:buried_treasure", ModBlocks.OVERGROWN_CHEST);
        assertStructureReplacement(helper, "minecraft:desert_pyramid", Blocks.CHEST);
        assertStructureReplacement(helper, "minecraft:mansion", Blocks.CHEST);
        helper.succeed();
    }

    @GameTest
    public void featureRulesNeedFeatureContext(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        PlacedFeature testRoom = TestWorldgen.placedFeature(level, "deeper_delvings_test:monster_room").value();
        PlacedFeature monsterRoom = TestWorldgen.placedFeature(level, "minecraft:monster_room").value();
        PlacedFeature deepMonsterRoom = TestWorldgen.placedFeature(level, "minecraft:monster_room_deep").value();
        PlacedFeature other = TestWorldgen.placedFeature(level, "minecraft:ore_diamond").value();
        assertFeatureReplacement(helper, testRoom, ModBlocks.OVERGROWN_CHEST);
        assertFeatureReplacement(helper, monsterRoom, ModBlocks.MOSSY_CHEST);
        assertFeatureReplacement(helper, deepMonsterRoom, ModBlocks.MOSSY_CHEST);
        assertFeatureReplacement(helper, other, Blocks.CHEST);
        helper.succeed();
    }

    @GameTest
    public void ruleContextIsClearedAfterUse(GameTestHelper helper) {
        ChestRuleContext.withStructure(structure(helper, "minecraft:igloo"), () ->
                helper.assertTrue(ChestRuleContext.active(), "Rule context is inactive during structure placement")
        );
        helper.assertFalse(ChestRuleContext.active(), "Rule context stayed active");
        helper.assertTrue(ChestRuleContext.structure() == null, "Structure context was not cleared");
        helper.succeed();
    }

    @GameTest
    public void minecartRulesReplaceChestMinecarts(GameTestHelper helper) {
        //~ if <26.2 'EntityTypes.' -> 'EntityType.'
        assertMinecart(helper, EntityTypes.CHEST_MINECART, loot("minecart"), ModEntities.CRIMSON_CHEST_MINECART);
        //~ if <26.2 'EntityTypes.' -> 'EntityType.'
        assertMinecart(helper, EntityTypes.CHEST_MINECART, loot("golden"), EntityTypes.CHEST_MINECART);
        //~ if <26.2 'EntityTypes.' -> 'EntityType.'
        assertMinecart(helper, EntityTypes.HOPPER_MINECART, loot("minecart"), EntityTypes.HOPPER_MINECART);
        //~ if <26.2 'EntityTypes.' -> 'EntityType.'
        assertMinecart(helper, EntityTypes.HOPPER_MINECART, loot("hopper"), ModEntities.WARPED_CHEST_MINECART);
        //~ if <26.2 'EntityTypes.' -> 'EntityType.'
        assertMinecart(helper, EntityTypes.CHEST_MINECART, loot("hopper"), EntityTypes.CHEST_MINECART);
        helper.succeed();
    }

    private static void assertMinecart(GameTestHelper helper, EntityType<?> type, ResourceKey<LootTable> lootTable, EntityType<?> expected) {
        ServerLevel level = helper.getLevel();
        Entity entity = type.create(level, EntitySpawnReason.COMMAND);
        helper.assertTrue(entity instanceof ContainerEntity, type + " is not a container");
        ContainerEntity container = (ContainerEntity) entity;
        container.setContainerLootTable(lootTable);
        container.setContainerLootTableSeed(1234L);
        entity.setPos(helper.absoluteVec(new Vec3(2.5, 1, 2.5)));
        Entity replaced = ChestVariantRules.replaceMinecart(access(helper), entity, level);
        EntityType<?> configured = ChestVariants.configuredMinecart(expected);
        helper.assertValueEqual(replaced.getType(), configured, "minecart replacing " + type + " with loot " + lootTable.identifier());
        helper.assertValueEqual(((ContainerEntity) replaced).getContainerLootTable(), lootTable, "replacement loot table");
        helper.assertValueEqual(((ContainerEntity) replaced).getContainerLootTableSeed(), 1234L, "replacement loot seed");
        helper.assertTrue(replaced.position().distanceTo(entity.position()) < 1.0E-6, "Replacement minecart moved");
    }

    private static void assertFeatureReplacement(GameTestHelper helper, PlacedFeature feature, Block expected) {
        ChestRuleContext.withFeature(feature, () -> {
            assertReplacement(helper, CHEST, null, expected);
            return null;
        });
    }

    private static void assertStructureReplacement(GameTestHelper helper, String structure, Block expected) {
        ChestRuleContext.withStructure(structure(helper, structure), () -> assertReplacement(helper, CHEST, null, expected));
    }

    private static void assertReplacement(
            GameTestHelper helper, BlockState state, @Nullable ResourceKey<LootTable> lootTable, Block expected
    ) {
        Block resolved = expected == state.getBlock() ? expected : ChestVariants.resolveChest(expected);
        BlockState replaced = ChestVariantRules.replaceBlock(access(helper), state, lootTable);
        helper.assertTrue(
                replaced.is(resolved),
                state.getBlock() + " with loot " +
                        (lootTable == null ? "none" : lootTable.identifier())
                        + " became " + replaced + ", expected " + resolved
        );
    }

    private static Structure structure(GameTestHelper helper, String id) {
        return access(helper).lookupOrThrow(Registries.STRUCTURE).getValueOrThrow(TestWorldgen.structure(id));
    }

    private static RegistryAccess access(GameTestHelper helper) {
        return helper.getLevel().registryAccess();
    }

    private static ResourceKey<LootTable> loot(String name) {
        return TestWorldgen.lootTable("deeper_delvings_test:chests/" + name);
    }

    private static ResourceKey<LootTable> compatLoot(String id) {
        return TestWorldgen.lootTable(id);
    }

    private static ResourceKey<LootTable> vanillaLoot(String name) {
        return TestWorldgen.lootTable("minecraft:chests/" + name);
    }
}
