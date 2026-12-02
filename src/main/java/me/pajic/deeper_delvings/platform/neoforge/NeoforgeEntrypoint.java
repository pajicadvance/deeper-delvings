package me.pajic.deeper_delvings.platform.neoforge;

//? neoforge {

/*import me.pajic.deeper_delvings.DeeperDelvings;
import me.pajic.deeper_delvings.block.ModBlocks;
import me.pajic.deeper_delvings.entity.ModEntities;
import me.pajic.deeper_delvings.item.ModCreativeTabs;
import me.pajic.deeper_delvings.item.ModItems;
import me.pajic.deeper_delvings.pack.ModDataPacks;
import me.pajic.deeper_delvings.worldgen.ModStructures;
import me.pajic.deeper_delvings.worldgen.bonuschest.BonusChestPlacement;
import me.pajic.deeper_delvings.worldgen.dungeon.NetherDungeonFeature;
import me.pajic.deeper_delvings.worldgen.ore.OreSizeOverride;
import me.pajic.deeper_delvings.worldgen.placement.SpreadFilter;
import me.pajic.deeper_delvings.worldgen.spawnrate.SpawnMultiplierOverride;
import me.pajic.deeper_delvings.worldgen.spawnrate.SpawnRateMultipliers;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.spider.CaveSpider;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
//? if >=26.3 {
import net.neoforged.neoforge.registries.NewDatapackRegistryEvent;
//?} else {
/^import net.neoforged.neoforge.registries.DataPackRegistryEvent;
^///?}
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(DeeperDelvings.MOD_ID)
@EventBusSubscriber(modid = DeeperDelvings.MOD_ID)
public class NeoforgeEntrypoint {

	@SubscribeEvent
	private static void onRegister(RegisterEvent event) {
		event.register(Registries.BLOCK, helper -> ModBlocks.register(helper::register));
		event.register(Registries.ENTITY_TYPE, helper -> ModEntities.register(helper::register));
		event.register(Registries.ITEM, helper -> ModItems.register(helper::register));
		event.register(Registries.STRUCTURE_TYPE, helper -> ModStructures.register(helper::register));
		//? if >=26.3 {
		event.register(Registries.FEATURE_TYPE, helper -> NetherDungeonFeature.register(helper::register));
		//?} else {
		/^event.register(Registries.FEATURE, helper -> NetherDungeonFeature.register(helper::register));
		^///?}
		event.register(Registries.PLACEMENT_MODIFIER_TYPE, helper -> SpreadFilter.register(helper::register));
		event.register(NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, helper ->
				helper.register(DeeperDelvings.id("fiery_spider_spawns"), FierySpiderBiomeModifier.CODEC)
		);
	}

	@SubscribeEvent
	private static void onEntityAttributeCreation(EntityAttributeCreationEvent event) {
		event.put(ModEntities.FIERY_SPIDER, CaveSpider.createCaveSpider().build());
	}

	@SubscribeEvent
	private static void onRegisterSpawnPlacements(RegisterSpawnPlacementsEvent event) {
		event.register(
				ModEntities.FIERY_SPIDER,
				SpawnPlacementTypes.ON_GROUND,
				Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
				Monster::checkMonsterSpawnRules,
				RegisterSpawnPlacementsEvent.Operation.REPLACE
		);
	}

	@SubscribeEvent
	private static void onBuildCreativeModeTabContents(BuildCreativeModeTabContentsEvent event) {
		ModCreativeTabs.getInsertions().forEach(insertion -> {
			if (event.getTabKey() != insertion.tab()) return;
			Item previous = insertion.after();
			for (Item item : insertion.items()) {
				event.insertAfter(
                        previous.getDefaultInstance(),
                        item.getDefaultInstance(),
                        CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS
                );
				previous = item;
			}
		});
	}

	@SubscribeEvent
	private static void onServerAboutToStart(ServerAboutToStartEvent event) {
		SpawnRateMultipliers.loadOverrides(event.getServer().registryAccess());
	}

	@SubscribeEvent
	private static void onAddPackFinders(AddPackFindersEvent event) {
		ModDataPacks.getPacks().forEach(pack -> event.addPackFinders(
				DeeperDelvings.id("resourcepacks/" + pack.id()),
				PackType.SERVER_DATA,
				Component.literal(pack.name()),
				PackSource.BUILT_IN,
				!pack.optional(),
				Pack.Position.TOP
		));
	}

	//? if >=26.3 {
	@SubscribeEvent
	private static void onNewDatapackRegistry(NewDatapackRegistryEvent event) {
		event.worldRegistry(BonusChestPlacement.REGISTRY, BonusChestPlacement.CODEC);
		event.worldRegistry(OreSizeOverride.REGISTRY, OreSizeOverride.CODEC);
		event.worldRegistry(SpawnMultiplierOverride.REGISTRY, SpawnMultiplierOverride.CODEC);
	}
	//?} else {
	/^@SubscribeEvent
	private static void onNewDatapackRegistry(DataPackRegistryEvent.NewRegistry event) {
		event.dataPackRegistry(BonusChestPlacement.REGISTRY, BonusChestPlacement.CODEC);
		event.dataPackRegistry(OreSizeOverride.REGISTRY, OreSizeOverride.CODEC);
		event.dataPackRegistry(SpawnMultiplierOverride.REGISTRY, SpawnMultiplierOverride.CODEC);
	}
	^///?}
}
*///?}
