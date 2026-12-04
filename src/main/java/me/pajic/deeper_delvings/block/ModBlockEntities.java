package me.pajic.deeper_delvings.block;

import me.pajic.deeper_delvings.DeeperDelvings;
import me.pajic.deeper_delvings.platform.MultiLoaderUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.function.BiConsumer;

public class ModBlockEntities {

    public static final BlockEntityType<ModChestBlockEntity> CHEST = MultiLoaderUtil.INSTANCE.createBlockEntityType(
            ModChestBlockEntity::new,
            ModBlocks.CRIMSON_CHEST, ModBlocks.WARPED_CHEST, ModBlocks.GOLDEN_CHEST,
            ModBlocks.DEEPSLATE_CHEST, ModBlocks.MOSSY_DEEPSLATE_CHEST, ModBlocks.MOSSY_CHEST, ModBlocks.OVERGROWN_CHEST
    );

    public static final BlockEntityType<VesselBlockEntity> VESSEL = MultiLoaderUtil.INSTANCE.createBlockEntityType(
            VesselBlockEntity::new, ModBlocks.SOUL_URN, ModBlocks.BASALT_CRUCIBLE, ModBlocks.NETHER_BRICK_COFFER,
            ModBlocks.PURPUR_RELIQUARY
    );

    public static void register(BiConsumer<ResourceKey<BlockEntityType<?>>, BlockEntityType<?>> registrar) {
        registrar.accept(ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, DeeperDelvings.id("chest")), CHEST);
        registrar.accept(ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, DeeperDelvings.id("vessel")), VESSEL);
    }
}
