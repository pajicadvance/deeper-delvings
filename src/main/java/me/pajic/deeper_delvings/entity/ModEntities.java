package me.pajic.deeper_delvings.entity;

import me.pajic.deeper_delvings.DeeperDelvings;
import me.pajic.deeper_delvings.block.ModBlocks;
import me.pajic.deeper_delvings.item.ModItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

public class ModEntities {

    private static final Map<ResourceKey<EntityType<?>>, EntityType<?>> ENTITY_TYPES = new LinkedHashMap<>();

    public static final EntityType<FierySpider> FIERY_SPIDER = create(
            "fiery_spider",
            EntityType.Builder.of(FierySpider::new, MobCategory.MONSTER)
                    .sized(0.7F, 0.5F)
                    .eyeHeight(0.45F)
                    .clientTrackingRange(8)
                    .notInPeaceful()
                    .fireImmune()
    );

    public static final EntityType<ModChestMinecart> CRIMSON_CHEST_MINECART = create(
            "crimson_chest_minecart", chestMinecart(() -> ModBlocks.CRIMSON_CHEST, () -> ModItems.CRIMSON_CHEST_MINECART)
    );
    public static final EntityType<ModChestMinecart> WARPED_CHEST_MINECART = create(
            "warped_chest_minecart", chestMinecart(() -> ModBlocks.WARPED_CHEST, () -> ModItems.WARPED_CHEST_MINECART)
    );
    public static final EntityType<ModChestMinecart> DEEPSLATE_CHEST_MINECART = create(
            "deepslate_chest_minecart", chestMinecart(() -> ModBlocks.DEEPSLATE_CHEST, () -> ModItems.DEEPSLATE_CHEST_MINECART)
    );
    public static final List<EntityType<ModChestMinecart>> CHEST_MINECARTS = List.of(
            CRIMSON_CHEST_MINECART, WARPED_CHEST_MINECART, DEEPSLATE_CHEST_MINECART
    );

    public static void register(BiConsumer<ResourceKey<EntityType<?>>, EntityType<?>> registrar) {
        ENTITY_TYPES.forEach(registrar);
    }

    private static EntityType.Builder<ModChestMinecart> chestMinecart(Supplier<Block> chest, Supplier<Item> item) {
        return EntityType.Builder.<ModChestMinecart>of((type, level) -> new ModChestMinecart(type, level, chest, item), MobCategory.MISC)
                .noLootTable()
                .sized(0.98F, 0.7F)
                .passengerAttachments(0.1875F)
                .clientTrackingRange(8);
    }

    private static <T extends Entity> EntityType<T> create(String name, EntityType.Builder<T> builder) {
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, DeeperDelvings.id(name));
        EntityType<T> type = builder.build(key);
        ENTITY_TYPES.put(key, type);
        return type;
    }
}
