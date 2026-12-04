package me.pajic.deeper_delvings.gametest;

import me.pajic.deeper_delvings.entity.ModEntities;
import me.pajic.deeper_delvings.mixin.worldgen.mineshaft.MineShaftPieceAccessor;
import me.pajic.deeper_delvings.worldgen.ChestVariants;
import me.pajic.deeper_delvings.worldgen.mineshaft.DeepslateMineshaftDecorator;
import me.pajic.deeper_delvings.worldgen.mineshaft.MineshaftTypes;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.structures.MineshaftStructure;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntFunction;

public class MineshaftGameTests {

    private static final int SAMPLES = 48;

    @GameTest
    public void vanillaMineshaftsStayAboveDeepslate(GameTestHelper helper) {
        TestWorldgen.Generator generator = overworld(helper);
        List<StructureStart> starts = TestWorldgen.generateAll(
                helper.getLevel(), generator,
                TestWorldgen.structure("minecraft:mineshaft"),
                SAMPLES, start -> true
        );
        helper.assertFalse(starts.isEmpty(), "No vanilla mineshafts generated");
        for (StructureStart start : starts) {
            helper.assertTrue(
                    start.getPieces().getFirst().getBoundingBox().minY() >= 0,
                    "Vanilla mineshaft starts below zero at " + start.getPieces().getFirst().getBoundingBox()
            );
            assertType(helper, start, MineshaftStructure.Type.NORMAL);
        }
        helper.succeed();
    }

    @GameTest
    public void deepslateMineshaftsStartBelowZero(GameTestHelper helper) {
        TestWorldgen.Generator generator = overworld(helper);
        List<StructureStart> starts = TestWorldgen.generateAll(
                helper.getLevel(), generator,
                TestWorldgen.structure("deeper_delvings:deepslate_mineshaft"),
                SAMPLES, start -> true
        );
        helper.assertFalse(starts.isEmpty(), "No deepslate mineshafts generated");
        for (StructureStart start : starts) {
            helper.assertTrue(
                    start.getPieces().getFirst().getBoundingBox().minY() < 0,
                    "Deepslate mineshaft starts above zero at " + start.getPieces().getFirst().getBoundingBox()
            );
            assertType(helper, start, MineshaftTypes.DEEPSLATE);
        }
        helper.succeed();
    }

    @GameTest
    public void netherMineshaftsStayBelowLavaSea(GameTestHelper helper) {
        for (String variant : List.of("crimson", "warped")) {
            TestWorldgen.Generator generator = nether(helper, variant);
            int seaLevel = generator.generator().getSeaLevel();
            List<StructureStart> starts = TestWorldgen.generateAll(
                    helper.getLevel(), generator,
                    TestWorldgen.structure("deeper_delvings:" + variant + "_mineshaft"),
                    SAMPLES, start -> true
            );
            helper.assertFalse(starts.isEmpty(), "No " + variant + " mineshafts generated");
            for (StructureStart start : starts) {
                for (StructurePiece piece : start.getPieces()) {
                    helper.assertTrue(
                            piece.getBoundingBox().maxY() < seaLevel,
                            variant + " mineshaft piece reaches above the lava sea at " + piece.getBoundingBox()
                    );
                }
                assertType(helper, start, variant.equals("crimson") ? MineshaftTypes.CRIMSON : MineshaftTypes.WARPED);
            }
        }
        helper.succeed();
    }

    @GameTest(maxTicks = 400)
    public void deepslateMineshaftsUseDeepslateMaterials(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        TestWorldgen.Generator generator = overworld(helper);
        BlockState deepslate = Blocks.DEEPSLATE.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();
        List<BoundingBox> boxes = placeMineshafts(helper, generator, "deeper_delvings:deepslate_mineshaft", y -> y < 0 ? deepslate : stone);
        Map<Block, Integer> blocks = countBlocks(level, boxes);
        helper.assertTrue(blocks.getOrDefault(Blocks.SPRUCE_PLANKS, 0) > 0, "Deepslate mineshafts have no spruce planks");
        helper.assertTrue(blocks.getOrDefault(Blocks.SPRUCE_FENCE, 0) > 0, "Deepslate mineshafts have no spruce fences");
        helper.assertTrue(blocks.getOrDefault(Blocks.LANTERN, 0) > 0, "Deepslate mineshafts have no lanterns");
        helper.assertTrue(blocks.getOrDefault(Blocks.ACTIVATOR_RAIL, 0) > 0, "Deepslate mineshafts have no activator rails");
        helper.assertValueEqual(blocks.getOrDefault(Blocks.OAK_PLANKS, 0), 0, "oak planks");
        helper.assertValueEqual(blocks.getOrDefault(Blocks.OAK_FENCE, 0), 0, "oak fences");
        helper.assertValueEqual(blocks.getOrDefault(Blocks.WALL_TORCH, 0), 0, "wall torches");
        assertMinecarts(helper, boxes, ChestVariants.configuredMinecart(ModEntities.DEEPSLATE_CHEST_MINECART), DeepslateMineshaftDecorator.LOOT_TABLE);
    }

    @GameTest(maxTicks = 400)
    public void crimsonMineshaftsUseCrimsonMaterials(GameTestHelper helper) {
        assertNetherMineshaft(helper, "crimson", Blocks.CRIMSON_PLANKS, Blocks.CRIMSON_FENCE, ModEntities.CRIMSON_CHEST_MINECART);
    }

    @GameTest(maxTicks = 400)
    public void warpedMineshaftsUseWarpedMaterials(GameTestHelper helper) {
        assertNetherMineshaft(helper, "warped", Blocks.WARPED_PLANKS, Blocks.WARPED_FENCE, ModEntities.WARPED_CHEST_MINECART);
    }

    private static void assertNetherMineshaft(GameTestHelper helper, String variant, Block planks, Block fence, EntityType<?> minecart) {
        ServerLevel level = helper.getLevel();
        TestWorldgen.Generator generator = nether(helper, variant);
        BlockState netherrack = Blocks.NETHERRACK.defaultBlockState();
        List<BoundingBox> boxes = placeMineshafts(helper, generator, "deeper_delvings:" + variant + "_mineshaft", y -> netherrack);
        Map<Block, Integer> blocks = countBlocks(level, boxes);
        helper.assertTrue(blocks.getOrDefault(planks, 0) > 0, variant + " mineshafts have no " + planks);
        helper.assertTrue(blocks.getOrDefault(fence, 0) > 0, variant + " mineshafts have no " + fence);
        helper.assertTrue(blocks.getOrDefault(Blocks.SHROOMLIGHT, 0) > 0, variant + " mineshafts have no shroomlights");
        helper.assertValueEqual(blocks.getOrDefault(Blocks.OAK_PLANKS, 0), 0, "oak planks");
        helper.assertValueEqual(blocks.getOrDefault(Blocks.WALL_TORCH, 0), 0, "wall torches");
        assertMinecarts(
                helper, boxes, ChestVariants.configuredMinecart(minecart),
                TestWorldgen.lootTable("deeper_delvings:chests/" + variant + "_mineshaft")
        );
    }

    private static List<BoundingBox> placeMineshafts(
            GameTestHelper helper, TestWorldgen.Generator generator, String structure, IntFunction<BlockState> fill
    ) {
        ServerLevel level = helper.getLevel();
        List<BoundingBox> boxes = new ArrayList<>();
        for (int attempt = 0; attempt < SAMPLES && boxes.size() < 4; attempt++) {
            StructureStart start = TestWorldgen.generate(level, generator, TestWorldgen.structure(structure), TestWorldgen.nextRegion());
            if (start == null || start.getPieces().size() < 20) continue;
            BoundingBox box = start.getBoundingBox().inflatedBy(2);
            TestWorldgen.forceLoad(level, box);
            TestWorldgen.fill(level, box, fill);
            TestWorldgen.place(level, generator, start, level.getSeed() ^ (31L * box.minX() + box.minZ()));
            boxes.add(box);
        }
        helper.assertTrue(boxes.size() == 4, "Not enough " + structure + " starts generated");
        return boxes;
    }

    private static void assertMinecarts(GameTestHelper helper, List<BoundingBox> boxes, EntityType<?> expected, ResourceKey<LootTable> loot) {
        ServerLevel level = helper.getLevel();
        helper.succeedWhen(() -> {
            List<AbstractMinecart> minecarts = new ArrayList<>();
            for (BoundingBox box : boxes) {
                TestWorldgen.entities(level, AbstractMinecart.class, box).stream()
                        .filter(minecart -> minecart instanceof ContainerEntity)
                        .forEach(minecarts::add);
            }
            helper.assertFalse(minecarts.isEmpty(), "No chest minecarts were placed");
            for (AbstractMinecart minecart : minecarts) {
                helper.assertValueEqual(minecart.getType(), expected, "chest minecart type");
                helper.assertValueEqual(((ContainerEntity) minecart).getContainerLootTable(), loot, "chest minecart loot table");
            }
            boxes.forEach(box -> TestWorldgen.release(level, box));
        });
    }

    private static Map<Block, Integer> countBlocks(ServerLevel level, List<BoundingBox> boxes) {
        Map<Block, Integer> counts = new HashMap<>();
        for (BoundingBox box : boxes) {
            for (BlockPos pos : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
                counts.merge(level.getBlockState(pos).getBlock(), 1, Integer::sum);
            }
        }
        return counts;
    }

    private static void assertType(GameTestHelper helper, StructureStart start, MineshaftStructure.Type type) {
        for (StructurePiece piece : start.getPieces()) {
            if (piece instanceof MineShaftPieceAccessor accessor) {
                helper.assertValueEqual(accessor.dd$callGetType(), type, "mineshaft piece type");
            }
        }
    }

    private static TestWorldgen.Generator overworld(GameTestHelper helper) {
        return TestWorldgen.generator(helper.getLevel(), NoiseGeneratorSettings.OVERWORLD, TestWorldgen.biome("minecraft:plains"));
    }

    private static TestWorldgen.Generator nether(GameTestHelper helper, String variant) {
        return TestWorldgen.generator(helper.getLevel(), NoiseGeneratorSettings.NETHER, TestWorldgen.biome("minecraft:" + variant + "_forest"));
    }
}
