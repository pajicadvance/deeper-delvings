package me.pajic.deeper_delvings.entity;

import net.minecraft.core.Direction;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.minecart.MinecartChest;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

public class ModChestMinecart extends MinecartChest {

    private final Supplier<Block> chest;
    private final Supplier<Item> item;

    public ModChestMinecart(EntityType<? extends MinecartChest> type, Level level, Supplier<Block> chest, Supplier<Item> item) {
        super(type, level);
        this.chest = chest;
        this.item = item;
    }

    @Override @NotNull
    protected Item getDropItem() {
        return item.get();
    }

    @Override @NotNull
    public ItemStack getPickResult() {
        return new ItemStack(getDropItem());
    }

    @Override @NotNull
    public BlockState getDefaultDisplayBlockState() {
        return chest.get().defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH);
    }
}
