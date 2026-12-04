package me.pajic.deeper_delvings.gametest;

import me.pajic.deeper_delvings.block.ModBlocks;
import me.pajic.deeper_delvings.entity.FierySpider;
import me.pajic.deeper_delvings.entity.ModChestMinecart;
import me.pajic.deeper_delvings.entity.ModEntities;
import me.pajic.deeper_delvings.item.ModItems;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//~ if <26.2 'entity.EntityTypes;' -> 'entity.EntityType;'
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.InfestedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class EntityGameTests {

    @GameTest
    public void infestedBricksReleaseSilverfish(GameTestHelper helper) {
        floor(helper, Blocks.STONE);
        BlockPos pos = new BlockPos(3, 1, 3);
        helper.setBlock(pos, ModBlocks.INFESTED_MOSSY_DEEPSLATE_BRICKS);
        helper.getLevel().destroyBlock(helper.absolutePos(pos), true);
        //~ if <26.2 'EntityTypes.' -> 'EntityType.'
        helper.succeedWhen(() -> helper.assertEntityPresent(EntityTypes.SILVERFISH, pos, 2.0));
    }

    @GameTest
    public void silverfishInfestMossyDeepslateBricks(GameTestHelper helper) {
        BlockState host = ModBlocks.MOSSY_DEEPSLATE_BRICKS.defaultBlockState();
        helper.assertTrue(InfestedBlock.isCompatibleHostBlock(host), "Mossy deepslate bricks are not a silverfish host");
        helper.assertValueEqual(
                InfestedBlock.infestedStateByHost(host).getBlock(), ModBlocks.INFESTED_MOSSY_DEEPSLATE_BRICKS, "infested block"
        );
        helper.assertValueEqual(
                ((InfestedBlock) ModBlocks.INFESTED_MOSSY_DEEPSLATE_BRICKS).getHostBlock(), ModBlocks.MOSSY_DEEPSLATE_BRICKS, "host block"
        );
        helper.succeed();
    }

    @GameTest
    public void fierySpiderIgnitesTarget(GameTestHelper helper) {
        floor(helper, Blocks.STONE);
        FierySpider spider = helper.spawnWithNoFreeWill(ModEntities.FIERY_SPIDER, new BlockPos(2, 1, 3));
        //~ if <26.2 'EntityTypes.' -> 'EntityType.'
        Mob pig = helper.spawnWithNoFreeWill(EntityTypes.PIG, new BlockPos(4, 1, 3));
        helper.assertTrue(spider.fireImmune(), "Fiery spider is not fire immune");
        ServerLevel level = helper.getLevel();
        helper.assertTrue(spider.doHurtTarget(level, pig), "Fiery spider attack failed");
        boolean ignites = level.getDifficulty() == Difficulty.NORMAL || level.getDifficulty() == Difficulty.HARD;
        helper.assertValueEqual(pig.getRemainingFireTicks() > 0, ignites, "target on fire");
        helper.succeed();
    }

    @GameTest
    public void fierySpiderLeavesFire(GameTestHelper helper) {
        floor(helper, Blocks.NETHERRACK);
        BlockPos pos = new BlockPos(3, 1, 3);
        FierySpider spider = helper.spawnWithNoFreeWill(ModEntities.FIERY_SPIDER, pos);
        helper.kill(spider);
        helper.succeedWhen(() -> {
            helper.assertTrue(spider.isRemoved(), "Fiery spider is still dying");
            helper.assertBlockPresent(Blocks.FIRE, pos);
        });
    }

    @GameTest
    public void chestMinecartsPlaceOnRails(GameTestHelper helper) {
        floor(helper, Blocks.STONE);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        List<BlockPos> rails = ModEntities.CHEST_MINECARTS.stream().map(type -> {
            BlockPos pos = new BlockPos(1 + ModEntities.CHEST_MINECARTS.indexOf(type) * 2, 1, 3);
            helper.setBlock(pos, Blocks.RAIL);
            InteractionResult result = use(helper, player, new ItemStack(ModItems.minecartItem(type)), pos);
            helper.assertTrue(result.consumesAction(), "Placing " + type + " returned " + result);
            return pos;
        }).toList();
        for (int i = 0; i < rails.size(); i++) {
            helper.assertEntityPresent(ModEntities.CHEST_MINECARTS.get(i), rails.get(i), 1.0);
        }
        helper.succeed();
    }

    @GameTest
    public void chestMinecartsDropTheirItem(GameTestHelper helper) {
        floor(helper, Blocks.STONE);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        for (int i = 0; i < ModEntities.CHEST_MINECARTS.size(); i++) {
            BlockPos pos = new BlockPos(1 + i * 3, 1, 3);
            ModChestMinecart minecart = helper.spawn(ModEntities.CHEST_MINECARTS.get(i), pos);
            helper.assertValueEqual(
                    minecart.getPickResult().getItem(), ModItems.minecartItem(minecart.getType()), "pick result"
            );
            helper.hurt(minecart, helper.getLevel().damageSources().playerAttack(player), 100.0F);
            helper.assertTrue(minecart.isRemoved(), "Minecart was not destroyed");
            helper.assertItemEntityPresent(ModItems.minecartItem(minecart.getType()), pos, 1.5);
            helper.assertItemEntityNotPresent(Items.MINECART, pos, 1.5);
        }
        helper.succeed();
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
}
