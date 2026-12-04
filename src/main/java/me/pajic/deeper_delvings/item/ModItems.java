package me.pajic.deeper_delvings.item;

import me.pajic.deeper_delvings.DeeperDelvings;
import me.pajic.deeper_delvings.block.ModBlocks;
import me.pajic.deeper_delvings.entity.ModEntities;
import me.pajic.deeper_delvings.worldgen.ChestVariant;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Block;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiConsumer;

public class ModItems {

    private static final Map<ResourceKey<Item>, Item> ITEMS = new LinkedHashMap<>();
    private static final Map<Block, Item> BLOCK_ITEMS = new LinkedHashMap<>();
    private static final Map<EntityType<?>, Item> MINECART_ITEMS = new LinkedHashMap<>();

    static {
        boolean mossyDeepslate = DeeperDelvings.mossyDeepslateSetEnabled();
        ModBlocks.getBlocks().forEach((blockKey, block) -> {
            ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, blockKey.identifier());
            Item.Properties properties = new Item.Properties().setId(key).useBlockDescriptionPrefix();
            ChestVariant variant = ChestVariant.of(block);
            if (variant != null) properties.component(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
            Item item = new ModBlockItem(block, properties, variant != null ? variant.enabled() : mossyDeepslate);
            ITEMS.put(key, item);
            BLOCK_ITEMS.put(block, item);
        });
    }

    public static final Item FIERY_SPIDER_SPAWN_EGG = createSpawnEgg(
            "fiery_spider_spawn_egg", ModEntities.FIERY_SPIDER, DeeperDelvings.fierySpiderEnabled()
    );

    public static final Item CRIMSON_CHEST_MINECART = createMinecart(
            "crimson_chest_minecart", ModEntities.CRIMSON_CHEST_MINECART
    );
    public static final Item WARPED_CHEST_MINECART = createMinecart(
            "warped_chest_minecart", ModEntities.WARPED_CHEST_MINECART
    );
    public static final Item DEEPSLATE_CHEST_MINECART = createMinecart(
            "deepslate_chest_minecart", ModEntities.DEEPSLATE_CHEST_MINECART
    );

    public static void register(BiConsumer<ResourceKey<Item>, Item> registrar) {
        ITEMS.forEach(registrar);
    }

    public static Item blockItem(Block block) {
        return BLOCK_ITEMS.get(block);
    }

    public static Item minecartItem(EntityType<?> type) {
        return MINECART_ITEMS.get(type);
    }

    private static Item createMinecart(String name, EntityType<? extends AbstractMinecart> type) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, DeeperDelvings.id(name));
        ChestVariant variant = ChestVariant.of(type);
        Item item = new ModMinecartItem(type, new Item.Properties().setId(key).stacksTo(1), variant != null && variant.enabled());
        ITEMS.put(key, item);
        MINECART_ITEMS.put(type, item);
        return item;
    }

    private static Item createSpawnEgg(String name, EntityType<?> type, boolean enabled) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, DeeperDelvings.id(name));
        Item item = new ModSpawnEggItem(new Item.Properties().setId(key).spawnEgg(type), enabled);
        ITEMS.put(key, item);
        return item;
    }
}
