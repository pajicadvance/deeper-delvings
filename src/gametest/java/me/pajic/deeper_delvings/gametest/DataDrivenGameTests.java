package me.pajic.deeper_delvings.gametest;

import me.pajic.deeper_delvings.DeeperDelvings;
import me.pajic.deeper_delvings.config.ModConfig;
import me.pajic.deeper_delvings.worldgen.bonuschest.BonusChestPlacement;
import me.pajic.deeper_delvings.worldgen.chest.ChestVariantRule;
import me.pajic.deeper_delvings.worldgen.dungeon.NetherDungeonType;
import me.pajic.deeper_delvings.worldgen.ore.OreSizeOverride;
import me.pajic.deeper_delvings.worldgen.ore.OreSizeScaling;
import me.pajic.deeper_delvings.worldgen.spawnrate.SpawnMultiplierOverride;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.structure.StructureSet;
//? if >=26.3 {
import net.minecraft.world.level.levelgen.structure.placement.AbstractSpreadingStructurePlacement;
//?} else {
/*import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
*///?}

import java.util.List;

public class DataDrivenGameTests {

    @GameTest
    public void builtInPacksAreLoaded(GameTestHelper helper) {
        RegistryAccess access = helper.getLevel().registryAccess();
        for (String id : List.of(
                "ancient_city", "ancient_city_loot", "end_city", "end_city_loot", "fortress", "fortress_loot",
                "bastion_remnant", "bastion_loot", "ruined_portal", "ruined_portal_loot", "dungeons", "structures",
                "mossy_structure_loot", "overgrown_structure_loot", "buried_treasure", "ocean_ruins", "shipwrecks"
        )) {
            assertEntry(helper, access, ChestVariantRule.REGISTRY, "deeper_delvings:" + id);
        }
        assertEntry(helper, access, Registries.STRUCTURE, "deeper_delvings:deepslate_mineshaft");
        assertEntry(helper, access, Registries.STRUCTURE, "deeper_delvings:crimson_mineshaft");
        assertEntry(helper, access, Registries.STRUCTURE, "deeper_delvings:warped_mineshaft");
        assertEntry(helper, access, Registries.STRUCTURE_SET, "deeper_delvings:deepslate_mineshafts");
        assertEntry(helper, access, Registries.STRUCTURE_SET, "deeper_delvings:crimson_mineshafts");
        assertEntry(helper, access, Registries.STRUCTURE_SET, "deeper_delvings:warped_mineshafts");
        helper.succeed();
    }

    @GameTest
    public void compatPacksAreLoaded(GameTestHelper helper) {
        RegistryAccess access = helper.getLevel().registryAccess();
        helper.assertTrue(registry(access, ChestVariantRule.REGISTRY).keySet().stream()
                .filter(id -> id.getNamespace().equals(DeeperDelvings.MOD_ID) && id.getPath().startsWith("compat/"))
                .count() == 32, "Compat chest rules did not all load");
        for (String mod : List.of(
                "clifftree", "dungeons_and_taverns", "enderscape", "explorify", "formations_nether", "formations_overworld"
        )) {
            helper.assertTrue(registry(access, ChestVariantRule.REGISTRY).keySet().stream()
                    .anyMatch(id -> id.getPath().startsWith("compat/" + mod + "/")), "No compat chest rules for " + mod);
        }
        helper.assertTrue(access.lookupOrThrow(Registries.STRUCTURE).get(TagKey.create(
                Registries.STRUCTURE, DeeperDelvings.id("compat/dungeons_and_taverns/end_structures")
        )).isPresent(), "Compat structure tag did not load");
        helper.succeed();
    }

    @GameTest
    public void testDataPackIsLoaded(GameTestHelper helper) {
        RegistryAccess access = helper.getLevel().registryAccess();
        helper.assertTrue(registry(access, ChestVariantRule.REGISTRY).keySet().stream()
                .filter(id -> id.getNamespace().equals("deeper_delvings_test")).count() == 13, "Test chest rules did not all load");
        helper.assertTrue(registry(access, BonusChestPlacement.REGISTRY).keySet().stream()
                .filter(id -> id.getNamespace().equals("deeper_delvings_test")).count() == 2, "Test bonus chests did not all load");
        helper.assertTrue(registry(access, OreSizeOverride.REGISTRY).keySet().stream()
                .filter(id -> id.getNamespace().equals("deeper_delvings_test")).count() == 5, "Test ore overrides did not all load");
        helper.assertTrue(registry(access, SpawnMultiplierOverride.REGISTRY).keySet().stream()
                .filter(id -> id.getNamespace().equals("deeper_delvings_test")).count() == 5, "Test spawn multipliers did not all load");
        helper.succeed();
    }

    @GameTest
    public void netherDungeonsAreAddedToTheirBiomes(GameTestHelper helper) {
        RegistryAccess access = helper.getLevel().registryAccess();
        for (NetherDungeonType type : NetherDungeonType.values()) {
            Holder<PlacedFeature> feature = TestWorldgen.placedFeature(helper.getLevel(), type.placedFeature().identifier().toString());
            Biome biome = access.lookupOrThrow(Registries.BIOME).getValueOrThrow(type.biome());
            helper.assertTrue(
                    biome.getGenerationSettings().features().get(type.step().ordinal()).contains(feature),
                    type + " dungeon is missing from " + type.biome().identifier()
            );
            Biome plains = access.lookupOrThrow(Registries.BIOME).getValueOrThrow(TestWorldgen.biome("minecraft:plains"));
            helper.assertFalse(plains.getGenerationSettings().hasFeature(feature.value()), type + " dungeon was added to plains");
        }
        helper.succeed();
    }

    @GameTest
    public void oreSizeOverridesFollowTheirCurve(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        float[][] expected = {{200, 2}, {100, 2}, {75, 1.5F}, {50, 1}, {25, 0.75F}, {0, 0.5F}, {-30, 0.5F}};
        for (float[] point : expected) {
            assertMultiplier(helper, level, Blocks.DIAMOND_BLOCK, (int) point[0], point[1]);
        }
        helper.succeed();
    }

    @GameTest
    public void oreSizeOverridesUsePriority(GameTestHelper helper) {
        assertMultiplier(helper, helper.getLevel(), Blocks.IRON_BLOCK, 40, 3F);
        helper.succeed();
    }

    @GameTest
    public void oreSizeOverridesRespectDimensions(GameTestHelper helper) {
        ServerLevel nether = helper.getLevel().getServer().getLevel(Level.NETHER);
        helper.assertTrue(nether != null, "The nether is not loaded");
        assertMultiplier(helper, helper.getLevel(), Blocks.LAPIS_BLOCK, 40, null);
        assertMultiplier(helper, nether, Blocks.LAPIS_BLOCK, 40, 4F);
        helper.succeed();
    }

    @GameTest
    public void oreSizeConfigAppliesToOverworldOres(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ModConfig.OreSizeMultipliers config = DeeperDelvings.CONFIG.oreSizeMultipliers;
        assertMultiplier(helper, level, Blocks.DIAMOND_ORE, config.multMaxY.get(), config.minMult.get());
        assertMultiplier(helper, level, Blocks.DIAMOND_ORE, config.multMidY.get(), 1F);
        assertMultiplier(helper, level, Blocks.DIAMOND_ORE, config.multMinY.get(), config.maxMult.get());
        assertMultiplier(helper, level, Blocks.STONE, config.multMinY.get(), null);
        ServerLevel nether = level.getServer().getLevel(Level.NETHER);
        helper.assertTrue(nether != null, "The nether is not loaded");
        assertMultiplier(helper, nether, Blocks.NETHER_GOLD_ORE, config.multMinY.get(), null);
        helper.succeed();
    }

    @GameTest
    public void spawnMultipliersScalePlacementCounts(GameTestHelper helper) {
        assertCount(helper, "deeper_delvings_test:count_control", 4, 4);
        assertCount(helper, "deeper_delvings_test:count_zero", 0, 0);
        assertCount(helper, "deeper_delvings_test:count_scaled", 10, 10);
        assertCount(helper, "deeper_delvings_test:count_priority", 12, 12);
        helper.succeed();
    }

    @GameTest
    public void dungeonCountsUseConfigMultiplier(GameTestHelper helper) {
        float multiplier = DeeperDelvings.CONFIG.structureSpawnMultipliers.dungeonChanceMult.get();
        assertCount(helper, "minecraft:monster_room", (int) Math.floor(10 * multiplier), (int) Math.ceil(10 * multiplier));
        assertCount(helper, "minecraft:monster_room_deep", (int) Math.floor(4 * multiplier), (int) Math.ceil(4 * multiplier));
        helper.succeed();
    }

    @GameTest
    public void structureSetMultipliersScaleFrequency(GameTestHelper helper) {
        RegistryAccess access = helper.getLevel().registryAccess();
        long seed = helper.getLevel().getSeed();
        Registry<StructureSet> sets = access.lookupOrThrow(Registries.STRUCTURE_SET);
        StructureSet control = sets.getValueOrThrow(key(Registries.STRUCTURE_SET, "deeper_delvings_test:control"));
        StructureSet disabled = sets.getValueOrThrow(key(Registries.STRUCTURE_SET, "deeper_delvings_test:disabled"));
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                helper.assertTrue(allowed(control, x, z, seed), "Control structure set rejected chunk " + x + ", " + z);
                helper.assertFalse(allowed(disabled, x, z, seed), "Disabled structure set allowed chunk " + x + ", " + z);
            }
        }
        helper.succeed();
    }

    @GameTest
    public void spreadFilterSelectsOneChunkPerCell(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        PlacedFeature feature = TestWorldgen.placedFeature(level, "deeper_delvings_test:spread").value();
        PlacementModifier spread = feature.placement().getFirst();
        int spacing = 4;
        int separation = 1;
        for (int cellX = -2; cellX < 2; cellX++) {
            for (int cellZ = -2; cellZ < 2; cellZ++) {
                int selected = 0;
                for (int dx = 0; dx < spacing; dx++) {
                    for (int dz = 0; dz < spacing; dz++) {
                        int chunkX = cellX * spacing + dx;
                        int chunkZ = cellZ * spacing + dz;
                        BlockPos pos = new BlockPos(SectionPos.sectionToBlockCoord(chunkX), 64, SectionPos.sectionToBlockCoord(chunkZ));
                        if (TestWorldgen.positions(level, feature, spread, 0, pos).isEmpty()) continue;
                        selected++;
                        helper.assertTrue(
                                dx < spacing - separation && dz < spacing - separation,
                                "Spread filter selected chunk " + chunkX + ", " + chunkZ + " inside the separation"
                        );
                    }
                }
                helper.assertValueEqual(selected, 1, "selected chunks in cell " + cellX + ", " + cellZ);
            }
        }
        helper.succeed();
    }

    private static void assertCount(GameTestHelper helper, String id, int min, int max) {
        ServerLevel level = helper.getLevel();
        PlacedFeature feature = TestWorldgen.placedFeature(level, id).value();
        PlacementModifier count = feature.placement().getFirst();
        for (int seed = 0; seed < 8; seed++) {
            int positions = TestWorldgen.positions(level, feature, count, seed, BlockPos.ZERO).size();
            helper.assertTrue(positions >= min && positions <= max, id + " placed " + positions + " times, expected " + min + "-" + max);
        }
    }

    private static void assertMultiplier(GameTestHelper helper, ServerLevel level, Block block, int y, Float expected) {
        Float multiplier = OreSizeScaling.getMultiplier(level, List.of(block.defaultBlockState()), y);
        String message = block + " at y " + y + " in " + level.dimension().identifier() + " has multiplier " + multiplier + ", expected " + expected;
        if (expected == null) {
            helper.assertTrue(multiplier == null, message);
        } else {
            helper.assertTrue(multiplier != null && Math.abs(multiplier - expected) < 1.0E-4F, message);
        }
    }

    private static boolean allowed(StructureSet set, int x, int z, long seed) {
        //? if >=26.3 {
        return set.placement().applyAdditionalChunkRestrictions(x, z, seed);
        //?} else {
        /*return set.placement().applyAdditionalChunkRestrictions(x, z, seed);
        *///?}
    }

    private static <T> void assertEntry(GameTestHelper helper, RegistryAccess access, ResourceKey<? extends Registry<T>> registry, String id) {
        helper.assertTrue(registry(access, registry).containsKey(Identifier.parse(id)), "Missing " + registry.identifier() + " entry " + id);
    }

    private static <T> Registry<T> registry(RegistryAccess access, ResourceKey<? extends Registry<T>> registry) {
        return access.lookupOrThrow(registry);
    }

    private static <T> ResourceKey<T> key(ResourceKey<? extends Registry<T>> registry, String id) {
        return ResourceKey.create(registry, Identifier.parse(id));
    }
}
