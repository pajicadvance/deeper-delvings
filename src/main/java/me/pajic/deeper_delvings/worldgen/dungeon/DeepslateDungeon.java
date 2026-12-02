package me.pajic.deeper_delvings.worldgen.dungeon;

import me.pajic.deeper_delvings.DeeperDelvings;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;

public class DeepslateDungeon {

    public static final ResourceKey<LootTable> LOOT_TABLE = ResourceKey.create(
            Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath(DeeperDelvings.MOD_ID, "chests/deepslate_dungeon")
    );

    public static boolean useDeepslateVariant(BlockPos origin) {
        return DeeperDelvings.CONFIG.deepslateDungeonVariant.get() && origin.getY() < 0;
    }
}
