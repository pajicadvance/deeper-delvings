package me.pajic.deeper_delvings.worldgen.chest;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import me.pajic.deeper_delvings.DeeperDelvings;
import me.pajic.deeper_delvings.util.ModCodecs;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.List;
import java.util.Optional;

public record ChestVariantRule(
        Optional<HolderSet<Structure>> structures,
        Optional<HolderSet<PlacedFeature>> features,
        Optional<List<ResourceKey<LootTable>>> lootTables,
        Optional<HolderSet<Block>> replace,
        Optional<Block> chest,
        Optional<HolderSet<EntityType<?>>> replaceMinecarts,
        Optional<EntityType<?>> minecart,
        int priority
) {

    public static final ResourceKey<Registry<ChestVariantRule>> REGISTRY = ResourceKey.createRegistryKey(
            DeeperDelvings.id("chest_variant")
    );

    public static final Codec<ChestVariantRule> CODEC = RecordCodecBuilder.<ChestVariantRule>create(instance -> instance.group(
            ModCodecs.holderSet(Registries.STRUCTURE).optionalFieldOf("structures").forGetter(ChestVariantRule::structures),
            ModCodecs.holderSet(Registries.PLACED_FEATURE).optionalFieldOf("features").forGetter(ChestVariantRule::features),
            ExtraCodecs.compactListCodec(ResourceKey.codec(Registries.LOOT_TABLE)).optionalFieldOf("loot_tables").forGetter(ChestVariantRule::lootTables),
            ModCodecs.holderSet(Registries.BLOCK).optionalFieldOf("replace").forGetter(ChestVariantRule::replace),
            BuiltInRegistries.BLOCK.byNameCodec().optionalFieldOf("chest").forGetter(ChestVariantRule::chest),
            ModCodecs.holderSet(Registries.ENTITY_TYPE).optionalFieldOf("replace_minecarts").forGetter(ChestVariantRule::replaceMinecarts),
            BuiltInRegistries.ENTITY_TYPE.byNameCodec().optionalFieldOf("minecart").forGetter(ChestVariantRule::minecart),
            ModCodecs.PRIORITY.forGetter(ChestVariantRule::priority)
    ).apply(instance, ChestVariantRule::new)).validate(ChestVariantRule::validate);

    private static DataResult<ChestVariantRule> validate(ChestVariantRule rule) {
        if (rule.structures.isEmpty() && rule.features.isEmpty() && rule.lootTables.isEmpty()) {
            return DataResult.error(() -> "At least one of structures, features and loot_tables must be set");
        }
        if (rule.chest.isEmpty() && rule.minecart.isEmpty()) {
            return DataResult.error(() -> "At least one of chest and minecart must be set");
        }
        return DataResult.success(rule);
    }
}
