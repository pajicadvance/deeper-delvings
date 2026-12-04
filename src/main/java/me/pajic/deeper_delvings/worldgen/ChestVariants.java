package me.pajic.deeper_delvings.worldgen;

import com.mojang.logging.LogUtils;
import me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIdentifier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
//~ if <26.2 'entity.EntityTypes;' -> 'entity.EntityType;'
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.storage.loot.LootTable;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class ChestVariants {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Map<Block, Boolean> VALID_BLOCKS = new ConcurrentHashMap<>();
    private static final Set<Identifier> WARNED = ConcurrentHashMap.newKeySet();

    public static Block configuredChest(Block block) {
        ValidatedIdentifier option = ChestVariant.option(block);
        return option != null ? chestBlock(option) : block;
    }

    public static EntityType<?> configuredMinecart(EntityType<?> type) {
        ValidatedIdentifier option = ChestVariant.option(type);
        return option != null ? chestMinecart(option) : type;
    }

    public static @Nullable Block resolveChest(Block block) {
        Block configured = configuredChest(block);
        if (configured != block) return configured;
        if (VALID_BLOCKS.computeIfAbsent(block, ChestVariants::isValidChest)) return block;
        Identifier id = BuiltInRegistries.BLOCK.getKey(block);
        if (WARNED.add(id)) LOGGER.warn("Chest variant rule block {} is not a container block with a facing property, skipping it", id);
        return null;
    }

    public static BlockState copyChestProperties(Block block, BlockState original) {
        BlockState state = block.defaultBlockState();
        state = copy(state, original, ChestBlock.FACING);
        state = copy(state, original, ChestBlock.TYPE);
        return copy(state, original, ChestBlock.WATERLOGGED);
    }

    public static @Nullable AbstractMinecart createChestMinecart(EntityType<?> type, Level level) {
        Entity entity = type.create(level, EntitySpawnReason.CHUNK_GENERATION);
        if (entity instanceof AbstractMinecart minecart && entity instanceof ContainerEntity) return minecart;
        Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
        if (WARNED.add(id)) LOGGER.warn("Chest minecart variant {} is not a minecart with a container, using the vanilla chest minecart", id);
        //~ if <26.2 'EntityTypes.CHEST_MINECART' -> 'EntityType.CHEST_MINECART'
        return EntityTypes.CHEST_MINECART.create(level, EntitySpawnReason.CHUNK_GENERATION);
    }

    public static void spawnChestMinecart(
            EntityType<?> type, WorldGenLevel level, BlockPos pos, RandomSource random, ResourceKey<LootTable> lootTable
    ) {
        AbstractMinecart minecart = createChestMinecart(type, level.getLevel());
        long seed = random.nextLong();
        if (!(minecart instanceof ContainerEntity container)) return;
        minecart.setInitialPos(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
        container.setContainerLootTable(lootTable);
        container.setContainerLootTableSeed(seed);
        level.addFreshEntity(minecart);
    }

    private static Block chestBlock(ValidatedIdentifier option) {
        Identifier id = option.get();
        Block block = BuiltInRegistries.BLOCK.getOptional(id).orElse(null);
        if (block != null && VALID_BLOCKS.computeIfAbsent(block, ChestVariants::isValidChest)) return block;
        if (WARNED.add(id)) LOGGER.warn("Chest variant {} is not a container block with a facing property, using the vanilla chest", id);
        return Blocks.CHEST;
    }

    private static EntityType<?> chestMinecart(ValidatedIdentifier option) {
        Identifier id = option.get();
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(id).orElse(null);
        if (type != null) return type;
        if (WARNED.add(id)) LOGGER.warn("Chest minecart variant {} does not exist, using the vanilla chest minecart", id);
        //~ if <26.2 'EntityTypes.CHEST_MINECART' -> 'EntityType.CHEST_MINECART'
        return EntityTypes.CHEST_MINECART;
    }

    private static boolean isValidChest(Block block) {
        BlockState state = block.defaultBlockState();
        return state.hasProperty(ChestBlock.FACING) &&
                block instanceof EntityBlock entityBlock &&
                entityBlock.newBlockEntity(BlockPos.ZERO, state) instanceof RandomizableContainer;
    }

    private static <T extends Comparable<T>> BlockState copy(BlockState state, BlockState original, Property<T> property) {
        if (!state.hasProperty(property) || !original.hasProperty(property)) return state;
        return state.setValue(property, original.getValue(property));
    }
}
