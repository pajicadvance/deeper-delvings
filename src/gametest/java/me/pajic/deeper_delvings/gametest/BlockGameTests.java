package me.pajic.deeper_delvings.gametest;

import me.pajic.deeper_delvings.DeeperDelvings;
import me.pajic.deeper_delvings.block.ModBlockEntities;
import me.pajic.deeper_delvings.block.ModBlocks;
import me.pajic.deeper_delvings.block.ModChestBlock;
import me.pajic.deeper_delvings.block.ModChestBlockEntity;
import me.pajic.deeper_delvings.block.VesselBlock;
import me.pajic.deeper_delvings.block.VesselBlockEntity;
import me.pajic.deeper_delvings.item.ModItems;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.InfestedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class BlockGameTests {

    @GameTest
    public void chestsCreateBlockEntities(GameTestHelper helper) {
        List<Block> chests = blocks(ModChestBlock.class);
        for (int i = 0; i < chests.size(); i++) {
            BlockPos pos = new BlockPos(i, 1, 1);
            helper.setBlock(pos, chests.get(i));
            ModChestBlockEntity chest = helper.getBlockEntity(pos, ModChestBlockEntity.class);
            helper.assertValueEqual(chest.getType(), ModBlockEntities.CHEST, "block entity type");
        }
        helper.succeed();
    }

    @GameTest
    public void chestsPairWithSameChest(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        List<Block> chests = blocks(ModChestBlock.class);
        for (int i = 0; i < chests.size(); i++) {
            BlockPos first = new BlockPos(1, 1, i);
            BlockPos second = first.east();
            place(helper, player, chests.get(i), first);
            place(helper, player, chests.get(i), second);
            ChestType type = helper.getBlockState(first).getValue(ChestBlock.TYPE);
            helper.assertTrue(type != ChestType.SINGLE, BuiltInRegistries.BLOCK.getKey(chests.get(i)) + " did not pair");
            helper.assertBlockProperty(second, ChestBlock.TYPE, type.getOpposite());
        }
        helper.succeed();
    }

    @GameTest
    public void chestsDoNotPairWithOtherChests(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        List<Block> chests = blocks(ModChestBlock.class);
        for (int i = 0; i < chests.size(); i++) {
            BlockPos first = new BlockPos(1, 1, i);
            place(helper, player, chests.get(i), first);
            place(helper, player, chests.get((i + 1) % chests.size()), first.east());
            place(helper, player, Blocks.CHEST, first.east(2));
            for (int x = 0; x < 3; x++) {
                helper.assertBlockProperty(first.east(x), ChestBlock.TYPE, ChestType.SINGLE);
            }
        }
        helper.succeed();
    }

    @GameTest
    public void vesselsOpenAndClose(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        List<BlockPos> vessels = placeVessels(helper);
        for (BlockPos pos : vessels) {
            VesselBlockEntity vessel = helper.getBlockEntity(pos, VesselBlockEntity.class);
            helper.assertBlockProperty(pos, VesselBlock.OPEN, false);
            vessel.startOpen(player);
            helper.assertBlockProperty(pos, VesselBlock.OPEN, true);
            vessel.stopOpen(player);
            helper.assertBlockProperty(pos, VesselBlock.OPEN, false);
        }
        helper.succeed();
    }

    @GameTest
    public void vesselsCloseWithoutViewers(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        List<BlockPos> vessels = placeVessels(helper);
        for (BlockPos pos : vessels) {
            helper.getBlockEntity(pos, VesselBlockEntity.class).startOpen(player);
            helper.assertBlockProperty(pos, VesselBlock.OPEN, true);
        }
        helper.succeedWhen(() -> vessels.forEach(pos -> helper.assertBlockProperty(pos, VesselBlock.OPEN, false)));
    }

    @GameTest
    public void vesselsLightUpWhenOpen(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        Map<Block, int[]> light = Map.of(
                ModBlocks.SOUL_URN, new int[]{0, 0},
                ModBlocks.BASALT_CRUCIBLE, new int[]{3, 10},
                ModBlocks.NETHER_BRICK_COFFER, new int[]{0, 0},
                ModBlocks.PURPUR_RELIQUARY, new int[]{0, 7}
        );
        for (BlockPos pos : placeVessels(helper)) {
            int[] expected = light.get(helper.getBlockState(pos).getBlock());
            helper.assertTrue(expected != null, "Missing light levels for " + helper.getBlockState(pos));
            helper.assertValueEqual(helper.getBlockState(pos).getLightEmission(), expected[0], "closed light");
            helper.getBlockEntity(pos, VesselBlockEntity.class).startOpen(player);
            helper.assertValueEqual(helper.getBlockState(pos).getLightEmission(), expected[1], "open light");
        }
        helper.succeed();
    }

    @GameTest
    public void vesselsDropContents(GameTestHelper helper) {
        floor(helper, Blocks.STONE);
        List<BlockPos> vessels = placeVessels(helper);
        for (BlockPos pos : vessels) {
            helper.getBlockEntity(pos, VesselBlockEntity.class).setItem(13, new ItemStack(Items.DIAMOND));
            helper.destroyBlock(pos);
        }
        for (BlockPos pos : vessels) {
            helper.assertBlockPresent(Blocks.AIR, pos);
            helper.assertItemEntityPresent(Items.DIAMOND, pos, 1.0);
        }
        helper.succeed();
    }

    @GameTest
    public void vesselsAcceptHopperItems(GameTestHelper helper) {
        List<BlockPos> vessels = placeVessels(helper);
        for (BlockPos pos : vessels) {
            helper.setBlock(pos.above(), Blocks.HOPPER.defaultBlockState().setValue(HopperBlock.FACING, Direction.DOWN));
            helper.getBlockEntity(pos.above(), HopperBlockEntity.class).setItem(0, new ItemStack(Items.DIAMOND));
        }
        helper.succeedWhen(() -> vessels.forEach(pos -> {
            helper.assertContainerEmpty(pos.above());
            helper.assertContainerContains(pos, Items.DIAMOND);
        }));
    }

    @GameTest
    public void vesselsOutputComparatorSignal(GameTestHelper helper) {
        for (BlockPos pos : placeVessels(helper)) {
            helper.assertValueEqual(signal(helper, pos), 0, "empty signal");
            VesselBlockEntity vessel = helper.getBlockEntity(pos, VesselBlockEntity.class);
            vessel.setItem(0, new ItemStack(Items.STONE));
            helper.assertValueEqual(signal(helper, pos), 1, "signal with one item");
            for (int slot = 0; slot < vessel.getContainerSize(); slot++) {
                vessel.setItem(slot, new ItemStack(Items.STONE, 64));
            }
            helper.assertValueEqual(signal(helper, pos), 15, "full signal");
        }
        helper.succeed();
    }

    @GameTest
    public void blocksDropThemselves(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ItemStack tool = new ItemStack(Items.NETHERITE_PICKAXE);
        int index = 0;
        for (Block block : ModBlocks.getBlocks().values()) {
            Item item = ModItems.blockItem(block);
            if (block instanceof InfestedBlock || !item.isEnabled(level.enabledFeatures())) continue;
            BlockPos pos = new BlockPos(index % 8, 1 + index / 8 % 6, index / 48);
            index++;
            helper.setBlock(pos, block);
            BlockPos absolute = helper.absolutePos(pos);
            BlockEntity blockEntity = level.getBlockEntity(absolute);
            List<ItemStack> drops = Block.getDrops(helper.getBlockState(pos), level, absolute, blockEntity, null, tool);
            helper.assertTrue(
                    drops.stream().anyMatch(stack -> stack.is(item)),
                    BuiltInRegistries.BLOCK.getKey(block) + " dropped " + drops
            );
        }
        helper.succeed();
    }

    @GameTest
    public void itemsHaveRecipes(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ContextMap context = SlotDisplayContext.fromLevel(level);
        Set<Item> results = new HashSet<>();
        for (RecipeHolder<?> recipe : level.recipeAccess().getRecipes()) {
            for (RecipeDisplay display : recipe.value().display()) {
                results.add(display.result().resolveForFirstStack(context).getItem());
            }
        }
        for (Item item : BuiltInRegistries.ITEM) {
            if (!BuiltInRegistries.ITEM.getKey(item).getNamespace().equals(DeeperDelvings.MOD_ID)) continue;
            if (item instanceof SpawnEggItem || item == ModItems.blockItem(ModBlocks.INFESTED_MOSSY_DEEPSLATE_BRICKS)) continue;
            if (!item.isEnabled(level.enabledFeatures())) continue;
            helper.assertTrue(results.contains(item), "No recipe for " + BuiltInRegistries.ITEM.getKey(item));
        }
        helper.succeed();
    }

    private static List<Block> blocks(Class<? extends Block> type) {
        return ModBlocks.getBlocks().values().stream().filter(type::isInstance).toList();
    }

    private static List<BlockPos> placeVessels(GameTestHelper helper) {
        List<Block> vessels = blocks(VesselBlock.class);
        List<BlockPos> positions = new ArrayList<>();
        for (int i = 0; i < vessels.size(); i++) {
            BlockPos pos = new BlockPos(1 + i * 2, 1, 3);
            helper.setBlock(pos, vessels.get(i));
            positions.add(pos);
        }
        return positions;
    }

    private static void place(GameTestHelper helper, Player player, Block block, BlockPos pos) {
        InteractionResult result = use(helper, player, new ItemStack(block), pos);
        helper.assertTrue(helper.getBlockState(pos).is(block), "Placing " + block + " returned " + result);
    }

    private static InteractionResult use(GameTestHelper helper, Player player, ItemStack stack, BlockPos pos) {
        BlockPos absolute = helper.absolutePos(pos);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(absolute), Direction.UP, absolute, false);
        return stack.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
    }

    private static void floor(GameTestHelper helper, Block block) {
        for (int x = 0; x < 8; x++) {
            for (int z = 0; z < 8; z++) {
                helper.setBlock(x, 0, z, block);
            }
        }
    }

    private static int signal(GameTestHelper helper, BlockPos pos) {
        return helper.getBlockState(pos).getAnalogOutputSignal(helper.getLevel(), helper.absolutePos(pos), Direction.NORTH);
    }
}
