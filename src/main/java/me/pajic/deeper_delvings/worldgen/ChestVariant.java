package me.pajic.deeper_delvings.worldgen;

import me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIdentifier;
import me.pajic.deeper_delvings.DeeperDelvings;
import me.pajic.deeper_delvings.block.ModBlocks;
import me.pajic.deeper_delvings.config.ModConfig;
import me.pajic.deeper_delvings.entity.ModEntities;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.Function;

public enum ChestVariant {
    NETHER("nether_chests", List.of(
            new Member<>(ModBlocks.CRIMSON_CHEST, "crimson_chest",
                    options -> options.crimsonChest,
                    () -> config().netherDungeons.crimsonForest.get()),
            new Member<>(ModBlocks.WARPED_CHEST, "warped_chest",
                    options -> options.warpedChest,
                    () -> config().netherDungeons.warpedForest.get())
    ), List.of(
            new Member<>(ModEntities.CRIMSON_CHEST_MINECART, "crimson_chest_minecart",
                    options -> options.crimsonChestMinecart,
                    () -> config().netherMineshafts.get()),
            new Member<>(ModEntities.WARPED_CHEST_MINECART, "warped_chest_minecart",
                    options -> options.warpedChestMinecart,
                    () -> config().netherMineshafts.get())
    )),
    MOSSY("mossy_chests", List.of(
            new Member<>(ModBlocks.MOSSY_CHEST, "mossy_chest",
                    options -> options.mossyChest,
                    () -> options().mossyStructureChests.get())
    ), List.of()),
    OVERGROWN("overgrown_chests", List.of(
            new Member<>(ModBlocks.OVERGROWN_CHEST, "overgrown_chest",
                    options -> options.overgrownChest,
                    () -> options().overgrownStructureChests.get() || config().bonusChests.monumentChests.get())
    ), List.of()),
    GOLDEN("golden_chests", List.of(
            new Member<>(ModBlocks.GOLDEN_CHEST, "golden_chest",
                    options -> options.goldenChest,
                    () -> options().goldenBastionChests.get() || options().goldenRuinedPortalChests.get())
    ), List.of()),
    DEEPSLATE("deepslate_chests", List.of(
            new Member<>(ModBlocks.DEEPSLATE_CHEST, "deepslate_chest",
                    options -> options.deepslateChest,
                    () -> options().deepslateAncientCityChests.get())
    ), List.of(
            new Member<>(ModEntities.DEEPSLATE_CHEST_MINECART, "deepslate_chest_minecart",
                    options -> options.deepslateChestMinecart,
                    () -> config().deepslateMineshaftVariant.get())
    )),
    MOSSY_DEEPSLATE("mossy_deepslate_chests", List.of(
            new Member<>(ModBlocks.MOSSY_DEEPSLATE_CHEST, "mossy_deepslate_chest",
                    options -> options.mossyDeepslateChest,
                    () -> config().deepslateDungeonVariant.get())
    ), List.of()),
    SOUL_URN("soul_urns", List.of(
            new Member<>(ModBlocks.SOUL_URN, "soul_urn",
                    options -> options.soulUrn,
                    () -> config().netherDungeons.soulSandValley.get())
    ), List.of()),
    BASALT_CRUCIBLE("basalt_crucibles", List.of(
            new Member<>(ModBlocks.BASALT_CRUCIBLE, "basalt_crucible",
                    options -> options.basaltCrucible,
                    () -> config().netherDungeons.basaltDeltas.get())
    ), List.of()),
    NETHER_BRICK_COFFER("nether_brick_coffers", List.of(
            new Member<>(ModBlocks.NETHER_BRICK_COFFER, "nether_brick_coffer",
                    options -> options.netherBrickCoffer,
                    () -> config().netherDungeons.netherWastes.get() || options().fortressCoffers.get())
    ), List.of()),
    PURPUR_RELIQUARY("purpur_reliquaries", List.of(
            new Member<>(ModBlocks.PURPUR_RELIQUARY, "purpur_reliquary",
                    options -> options.purpurReliquary,
                    () -> options().endCityReliquaries.get())
    ), List.of());

    private static final Map<Block, Member<Block>> BLOCKS = new HashMap<>();
    private static final Map<EntityType<?>, Member<EntityType<?>>> MINECARTS = new HashMap<>();
    private static final Map<Object, ChestVariant> VARIANTS = new HashMap<>();

    static {
        for (ChestVariant variant : values()) {
            variant.blocks.forEach(member -> {
                BLOCKS.put(member.target(), member);
                VARIANTS.put(member.target(), variant);
            });
            variant.minecarts.forEach(member -> {
                MINECARTS.put(member.target(), member);
                VARIANTS.put(member.target(), variant);
            });
        }
    }

    private final String packId;
    private final List<Member<Block>> blocks;
    private final List<Member<EntityType<?>>> minecarts;

    ChestVariant(String packId, List<Member<Block>> blocks, List<Member<EntityType<?>>> minecarts) {
        this.packId = packId;
        this.blocks = blocks;
        this.minecarts = minecarts;
    }

    public String packId() {
        return packId;
    }

    public List<Block> blocks() {
        return blocks.stream().map(Member::target).toList();
    }

    public List<? extends EntityType<?>> minecarts() {
        return minecarts.stream().map(Member::target).toList();
    }

    public boolean enabled() {
        return blocks.stream().anyMatch(Member::enabled) || minecarts.stream().anyMatch(Member::enabled);
    }

    public static @Nullable ChestVariant of(Object target) {
        return VARIANTS.get(target);
    }

    static @Nullable ValidatedIdentifier option(Block block) {
        Member<Block> member = BLOCKS.get(block);
        return member == null ? null : member.option();
    }

    static @Nullable ValidatedIdentifier option(EntityType<?> type) {
        Member<EntityType<?>> member = MINECARTS.get(type);
        return member == null ? null : member.option();
    }

    private static ModConfig config() {
        return DeeperDelvings.CONFIG;
    }

    private static ModConfig.ChestVariants options() {
        return DeeperDelvings.CONFIG.chestVariants;
    }

    private record Member<T>(
            T target,
            String path,
            Function<ModConfig.ChestVariants, ValidatedIdentifier> optionGetter,
            BooleanSupplier used
    ) {
        ValidatedIdentifier option() {
            return optionGetter.apply(options());
        }

        boolean enabled() {
            return used.getAsBoolean() && option().get().equals(DeeperDelvings.id(path));
        }
    }
}
