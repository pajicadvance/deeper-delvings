package me.pajic.deeper_delvings.worldgen.chest;

import me.pajic.deeper_delvings.pack.ModDataPacks;
import me.pajic.deeper_delvings.util.RegistryUtil;
import me.pajic.deeper_delvings.worldgen.ChestVariants;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
//~ if <26.2 'entity.EntityTypes;' -> 'entity.EntityType;'
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.storage.loot.LootTable;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class ChestVariantRules {

    private static final Index EMPTY = new Index(null, List.of(), Set.of(), Set.of());
    private static volatile Index index = EMPTY;

    public static BlockState replaceBlock(
            RegistryAccess access, BlockState state, @Nullable ResourceKey<LootTable> lootTable
    ) {
        Index index = index(access);
        if (!index.blocks.contains(state.getBlock())) return state;
        Context context = new Context(access);
        for (ChestVariantRule rule : index.rules) {
            if (rule.chest().isEmpty() || !replacesBlock(rule, state) || !context.matches(rule, lootTable)) continue;
            Block block = ChestVariants.resolveChest(rule.chest().get());
            if (block == null || block == state.getBlock()) return state;
            return ChestVariants.copyChestProperties(block, state);
        }
        return state;
    }

    public static BlockState replaceTemplateBlock(RegistryAccess access, BlockState state, @Nullable CompoundTag nbt) {
        ResourceKey<LootTable> lootTable = nbt == null ? null : nbt.getString("LootTable")
                .map(Identifier::tryParse)
                .map(id -> ResourceKey.create(Registries.LOOT_TABLE, id))
                .orElse(null);
        return replaceBlock(access, state, lootTable);
    }

    public static Entity replaceMinecart(RegistryAccess access, Entity entity, Level level) {
        Index index = index(access);
        if (!index.minecarts.contains(entity.getType()) || !(entity instanceof ContainerEntity container)) return entity;
        ResourceKey<LootTable> lootTable = container.getContainerLootTable();
        Context context = new Context(access);
        for (ChestVariantRule rule : index.rules) {
            if (rule.minecart().isEmpty() || !replacesMinecart(rule, entity) || !context.matches(rule, lootTable)) continue;
            EntityType<?> type = ChestVariants.configuredMinecart(rule.minecart().get());
            if (type == entity.getType()) return entity;
            AbstractMinecart minecart = ChestVariants.createChestMinecart(type, level);
            if (!(minecart instanceof ContainerEntity replacement)) return entity;
            minecart.setPos(entity.getX(), entity.getY(), entity.getZ());
            minecart.setYRot(entity.getYRot());
            replacement.setContainerLootTable(lootTable);
            replacement.setContainerLootTableSeed(container.getContainerLootTableSeed());
            return minecart;
        }
        return entity;
    }

    private static boolean replacesBlock(ChestVariantRule rule, BlockState state) {
        return rule.replace().map(state::is).orElseGet(() -> state.is(Blocks.CHEST));
    }

    private static boolean replacesMinecart(ChestVariantRule rule, Entity entity) {
        return rule.replaceMinecarts().map(set -> set.contains(
                entity.getType().builtInRegistryHolder()
        //~ if <26.2 'EntityTypes.CHEST_MINECART' -> 'EntityType.CHEST_MINECART'
        )).orElseGet(() -> entity.getType() == EntityTypes.CHEST_MINECART);
    }

    private static Index index(RegistryAccess access) {
        Optional<Registry<ChestVariantRule>> registry = access.lookup(ChestVariantRule.REGISTRY);
        if (registry.isEmpty()) return EMPTY;
        Index current = index;
        if (current.registry == registry.get()) return current;
        List<ChestVariantRule> rules = RegistryUtil.sortByPriority(
                registry.get(), ChestVariantRule::priority, ModDataPacks::compatRuleEnabled
        );
        Set<Block> blocks = new HashSet<>();
        Set<EntityType<?>> minecarts = new HashSet<>();
        for (ChestVariantRule rule : rules) {
            if (rule.chest().isPresent()) {
                if (rule.replace().isPresent()) {
                    rule.replace().get().forEach(holder -> blocks.add(holder.value()));
                } else blocks.add(Blocks.CHEST);
            }
            if (rule.minecart().isPresent()) {
                if (rule.replaceMinecarts().isPresent()) {
                    rule.replaceMinecarts().get().forEach(holder -> minecarts.add(holder.value()));
                }
                //~ if <26.2 'EntityTypes.CHEST_MINECART' -> 'EntityType.CHEST_MINECART'
                else minecarts.add(EntityTypes.CHEST_MINECART);
            }
        }
        current = new Index(registry.get(), rules, blocks, minecarts);
        index = current;
        return current;
    }

    private record Index(
            @Nullable Registry<ChestVariantRule> registry,
            List<ChestVariantRule> rules,
            Set<Block> blocks,
            Set<EntityType<?>> minecarts
    ) {}

    private static class Context {

        private final RegistryAccess access;
        private @Nullable Holder<Structure> structure;
        private @Nullable Holder<PlacedFeature> feature;
        private boolean resolved;

        Context(RegistryAccess access) {
            this.access = access;
        }

        boolean matches(ChestVariantRule rule, @Nullable ResourceKey<LootTable> lootTable) {
            if (rule.lootTables().isPresent() && (lootTable == null || !rule.lootTables().get().contains(lootTable))) return false;
            if (rule.structures().isEmpty() && rule.features().isEmpty()) return true;
            resolve();
            if (rule.structures().isPresent() && (structure == null || !rule.structures().get().contains(structure))) return false;
            return rule.features().isEmpty() || feature != null && rule.features().get().contains(feature);
        }

        private void resolve() {
            if (resolved) return;
            resolved = true;
            Structure currentStructure = ChestRuleContext.structure();
            if (currentStructure != null) structure = access.lookupOrThrow(Registries.STRUCTURE).wrapAsHolder(currentStructure);
            PlacedFeature currentFeature = ChestRuleContext.feature();
            if (currentFeature != null) feature = access.lookupOrThrow(Registries.PLACED_FEATURE).wrapAsHolder(currentFeature);
        }
    }
}
