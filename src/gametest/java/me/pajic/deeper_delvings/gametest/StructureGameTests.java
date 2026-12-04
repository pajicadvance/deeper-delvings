package me.pajic.deeper_delvings.gametest;

import me.pajic.deeper_delvings.block.ModBlocks;
import me.pajic.deeper_delvings.worldgen.ChestVariants;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.List;
import java.util.function.Consumer;

public class StructureGameTests {

    private static final int ATTEMPTS = 6;

    @GameTest
    public void ancientCitiesUseDeepslateChests(GameTestHelper helper) {
        assertChestVariant(helper, "minecraft:ancient_city", "minecraft:deep_dark", ModBlocks.DEEPSLATE_CHEST);
    }

    @GameTest
    public void endCitiesUsePurpurReliquaries(GameTestHelper helper) {
        assertChestVariant(helper, "minecraft:end_city", "minecraft:end_highlands", ModBlocks.PURPUR_RELIQUARY);
    }

    @GameTest
    public void fortressesUseNetherBrickCoffers(GameTestHelper helper) {
        assertChestVariant(helper, "minecraft:fortress", "minecraft:nether_wastes", ModBlocks.NETHER_BRICK_COFFER);
    }

    @GameTest
    public void bastionsUseGoldenChests(GameTestHelper helper) {
        assertChestVariant(helper, "minecraft:bastion_remnant", "minecraft:crimson_forest", ModBlocks.GOLDEN_CHEST);
    }

    @GameTest
    public void ruinedPortalsUseGoldenChests(GameTestHelper helper) {
        assertChestVariant(helper, "minecraft:ruined_portal", "minecraft:plains", ModBlocks.GOLDEN_CHEST);
    }

    @GameTest
    public void netherRuinedPortalsUseGoldenChests(GameTestHelper helper) {
        assertChestVariant(helper, "minecraft:ruined_portal_nether", "minecraft:nether_wastes", ModBlocks.GOLDEN_CHEST);
    }

    @GameTest
    public void jungleTemplesUseMossyChests(GameTestHelper helper) {
        assertChestVariant(helper, "minecraft:jungle_pyramid", "minecraft:jungle", ModBlocks.MOSSY_CHEST);
    }

    @GameTest
    public void strongholdsUseMossyChests(GameTestHelper helper) {
        assertChestVariant(helper, "minecraft:stronghold", "minecraft:plains", ModBlocks.MOSSY_CHEST);
    }

    @GameTest
    public void oceanRuinsUseOvergrownChests(GameTestHelper helper) {
        assertChestVariant(helper, "minecraft:ocean_ruin_cold", "minecraft:cold_ocean", ModBlocks.OVERGROWN_CHEST);
    }

    @GameTest
    public void warmOceanRuinsUseOvergrownChests(GameTestHelper helper) {
        assertChestVariant(helper, "minecraft:ocean_ruin_warm", "minecraft:lukewarm_ocean", ModBlocks.OVERGROWN_CHEST);
    }

    @GameTest
    public void shipwrecksUseOvergrownChests(GameTestHelper helper) {
        assertChestVariant(helper, "minecraft:shipwreck", "minecraft:ocean", ModBlocks.OVERGROWN_CHEST);
    }

    @GameTest
    public void buriedTreasureUsesOvergrownChests(GameTestHelper helper) {
        assertChestVariant(helper, "minecraft:buried_treasure", "minecraft:beach", ModBlocks.OVERGROWN_CHEST);
    }

    @GameTest
    public void dataPackStructureRulesApplyToTemplateChests(GameTestHelper helper) {
        assertChestVariant(helper, "minecraft:igloo", "minecraft:snowy_plains", ModBlocks.OVERGROWN_CHEST);
    }

    @GameTest
    public void structuresWithoutRulesKeepVanillaChests(GameTestHelper helper) {
        StructureRun run = run(helper, "minecraft:desert_pyramid", "minecraft:desert", start -> {});
        ResourceKey<LootTable> loot = TestWorldgen.lootTable("minecraft:chests/desert_pyramid");
        List<TestWorldgen.Container> vanilla = run.chests().stream().filter(chest -> loot.equals(chest.lootTable())).toList();
        helper.assertFalse(vanilla.isEmpty(), "Desert pyramid has no vanilla chests: " + describe(run));
        vanilla.forEach(chest -> helper.assertTrue(chest.state().is(Blocks.CHEST), "Desert pyramid chest became " + chest.state()));
        helper.succeed();
    }

    @GameTest
    public void bonusChestsSpawnInMatchingStructures(GameTestHelper helper) {
        StructureRun run = run(helper, "minecraft:desert_pyramid", "minecraft:desert", start -> {});
        ResourceKey<LootTable> bonus = TestWorldgen.lootTable("deeper_delvings_test:chests/bonus");
        ResourceKey<LootTable> never = TestWorldgen.lootTable("deeper_delvings_test:chests/never");
        Block expected = ChestVariants.configuredChest(ModBlocks.GOLDEN_CHEST);
        List<TestWorldgen.Container> chests = run.chests().stream().filter(chest -> bonus.equals(chest.lootTable())).toList();
        helper.assertFalse(chests.isEmpty(), "No bonus chests were placed");
        for (TestWorldgen.Container chest : chests) {
            helper.assertTrue(chest.state().is(expected), "Bonus chest at " + chest.pos() + " is " + chest.state());
            BlockPos below = chest.pos().below();
            helper.assertTrue(
                    helper.getLevel().getBlockState(below).isSolid(), "Bonus chest at " + chest.pos() + " is not on a floor"
            );
        }
        helper.assertTrue(
                run.chests().stream().noneMatch(chest -> never.equals(chest.lootTable())),
                "Bonus chest with zero chance was placed"
        );
        helper.succeed();
    }

    private static void assertChestVariant(GameTestHelper helper, String structure, String biome, Block chest) {
        assertChestVariant(helper, structure, biome, chest, start -> {});
    }

    private static void assertChestVariant(
            GameTestHelper helper, String structure, String biome, Block chest, Consumer<StructureStart> prepare
    ) {
        Block expected = ChestVariants.resolveChest(chest);
        helper.assertTrue(expected != null, BuiltInRegistries.BLOCK.getKey(chest) + " is not a valid chest");
        String last = "";
        for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
            StructureRun run = run(helper, structure, biome, prepare);
            last = describe(run);
            List<TestWorldgen.Container> chests = run.chests();
            if (chests.stream().noneMatch(container -> container.state().is(expected))) {
                assertNoVanillaChests(helper, structure, chests);
                continue;
            }
            assertNoVanillaChests(helper, structure, chests);
            helper.succeed();
            return;
        }
        helper.fail("No " + BuiltInRegistries.BLOCK.getKey(expected) + " was placed in " + structure + ", last run: " + last);
    }

    private static void assertNoVanillaChests(GameTestHelper helper, String structure, List<TestWorldgen.Container> chests) {
        for (TestWorldgen.Container container : chests) {
            helper.assertFalse(
                    container.state().is(Blocks.CHEST),
                    structure + " placed a vanilla chest at " + container.pos() + " with loot " + container.lootTable()
            );
        }
    }

    private static StructureRun run(GameTestHelper helper, String structure, String biome, Consumer<StructureStart> prepare) {
        ServerLevel level = helper.getLevel();
        ResourceKey<Biome> biomeKey = TestWorldgen.biome(biome);
        TestWorldgen.Generator generator = TestWorldgen.generator(level, NoiseGeneratorSettings.OVERWORLD, biomeKey);
        ResourceKey<Structure> key = TestWorldgen.structure(structure);
        StructureStart start = TestWorldgen.find(helper, generator, key, s -> true);
        BoundingBox box = start.getBoundingBox();
        TestWorldgen.raiseGround(level, box, 62, Blocks.STONE.defaultBlockState());
        prepare.accept(start);
        TestWorldgen.place(level, generator, start, level.getSeed() ^ (31L * box.minX() + box.minZ()));
        return new StructureRun(start, TestWorldgen.chests(level, start.getBoundingBox()));
    }

    private static String describe(StructureRun run) {
        return run.start().getBoundingBox() + " pieces " + run.start().getPieces().size() + " chests " + run.chests().stream()
                .map(chest -> BuiltInRegistries.BLOCK.getKey(
                        chest.state().getBlock()) + "@" + chest.pos().toShortString() + "/" + chest.lootTable()
                ).toList();
    }

    private record StructureRun(StructureStart start, List<TestWorldgen.Container> chests) {}
}
