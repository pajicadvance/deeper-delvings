package me.pajic.deeper_delvings.config;

import me.fzzyhmstrs.fzzy_config.annotations.Action;
import me.fzzyhmstrs.fzzy_config.annotations.RequiresAction;
import me.fzzyhmstrs.fzzy_config.annotations.Version;
import me.fzzyhmstrs.fzzy_config.config.Config;
import me.fzzyhmstrs.fzzy_config.config.ConfigAction;
import me.fzzyhmstrs.fzzy_config.config.ConfigSection;
import me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedList;
import me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIdentifier;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedBoolean;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedFloat;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedInt;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedNumber;
import me.pajic.deeper_delvings.DeeperDelvings;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.net.URI;

@Version(version = 1)
public class ModConfig extends Config {

	public ModConfig() {
		super(DeeperDelvings.id("config"));
	}

    public ConfigAction dataPackGuide = new ConfigAction.Builder()
            .title(Component.translatable("deeper_delvings.config.dataPackGuide.button"))
            .build(new ClickEvent.OpenUrl(URI.create(
                    "https://github.com/pajicadvance/deeper-delvings/blob/main/DATA_PACK_GUIDE.md"
            )));

    @RequiresAction(action = Action.RESTART)
    public ValidatedBoolean deepslateMineshaftVariant = new ValidatedBoolean();
    @RequiresAction(action = Action.RESTART)
    public ValidatedBoolean netherMineshafts = new ValidatedBoolean();
    @RequiresAction(action = Action.RESTART)
    public ValidatedBoolean deepslateDungeonVariant = new ValidatedBoolean();
    public NetherDungeons netherDungeons = new NetherDungeons();
    public ChestVariants chestVariants = new ChestVariants();
    public BonusChests bonusChests = new BonusChests();
	public OreSizeMultipliers oreSizeMultipliers = new OreSizeMultipliers();
	public StructureSpawnMultipliers structureSpawnMultipliers = new StructureSpawnMultipliers();
	public ModIntegration modIntegration = new ModIntegration();
	public Misc misc = new Misc();

    public static class NetherDungeons extends ConfigSection {
        @RequiresAction(action = Action.RESTART)
        public ValidatedBoolean netherWastes = new ValidatedBoolean();
        public ValidatedFloat netherWastesBlazeChance = ConfigUtil.steppedFloat(
                0, 1, 0, 0.01F, "0.##"
        );
        @RequiresAction(action = Action.RESTART)
        public ValidatedBoolean soulSandValley = new ValidatedBoolean();
        public ValidatedFloat soulSandValleyWitherSkeletonChance = ConfigUtil.steppedFloat(
                0, 1, 0, 0.01F, "0.##"
        );
        @RequiresAction(action = Action.RESTART)
        public ValidatedBoolean basaltDeltas = new ValidatedBoolean();
        @RequiresAction(action = Action.RESTART)
        public ValidatedBoolean crimsonForest = new ValidatedBoolean();
        @RequiresAction(action = Action.RESTART)
        public ValidatedBoolean warpedForest = new ValidatedBoolean();
    }

    public static class ChestVariants extends ConfigSection {
        @RequiresAction(action = Action.RESTART)
        public ValidatedBoolean goldenBastionChests = new ValidatedBoolean();
        @RequiresAction(action = Action.RESTART)
        public ValidatedBoolean goldenRuinedPortalChests = new ValidatedBoolean();
        @RequiresAction(action = Action.RESTART)
        public ValidatedBoolean fortressCoffers = new ValidatedBoolean();
        @RequiresAction(action = Action.RESTART)
        public ValidatedBoolean endCityReliquaries = new ValidatedBoolean();
        @RequiresAction(action = Action.RESTART)
        public ValidatedBoolean deepslateAncientCityChests = new ValidatedBoolean();
        @RequiresAction(action = Action.RESTART)
        public ValidatedBoolean mossyStructureChests = new ValidatedBoolean();
        @RequiresAction(action = Action.RESTART)
        public ValidatedBoolean overgrownStructureChests = new ValidatedBoolean();
        @RequiresAction(action = Action.RESTART)
        public ValidatedIdentifier crimsonChest = ConfigUtil.chestBlock(DeeperDelvings.id("crimson_chest"));
        @RequiresAction(action = Action.RESTART)
        public ValidatedIdentifier warpedChest = ConfigUtil.chestBlock(DeeperDelvings.id("warped_chest"));
        @RequiresAction(action = Action.RESTART)
        public ValidatedIdentifier goldenChest = ConfigUtil.chestBlock(DeeperDelvings.id("golden_chest"));
        @RequiresAction(action = Action.RESTART)
        public ValidatedIdentifier deepslateChest = ConfigUtil.chestBlock(DeeperDelvings.id("deepslate_chest"));
        @RequiresAction(action = Action.RESTART)
        public ValidatedIdentifier mossyDeepslateChest = ConfigUtil.chestBlock(DeeperDelvings.id("mossy_deepslate_chest"));
        @RequiresAction(action = Action.RESTART)
        public ValidatedIdentifier mossyChest = ConfigUtil.chestBlock(DeeperDelvings.id("mossy_chest"));
        @RequiresAction(action = Action.RESTART)
        public ValidatedIdentifier overgrownChest = ConfigUtil.chestBlock(DeeperDelvings.id("overgrown_chest"));
        @RequiresAction(action = Action.RESTART)
        public ValidatedIdentifier soulUrn = ConfigUtil.containerBlock(DeeperDelvings.id("soul_urn"));
        @RequiresAction(action = Action.RESTART)
        public ValidatedIdentifier basaltCrucible = ConfigUtil.containerBlock(DeeperDelvings.id("basalt_crucible"));
        @RequiresAction(action = Action.RESTART)
        public ValidatedIdentifier netherBrickCoffer = ConfigUtil.containerBlock(DeeperDelvings.id("nether_brick_coffer"));
        @RequiresAction(action = Action.RESTART)
        public ValidatedIdentifier purpurReliquary = ConfigUtil.containerBlock(DeeperDelvings.id("purpur_reliquary"));
        @RequiresAction(action = Action.RESTART)
        public ValidatedIdentifier crimsonChestMinecart = ConfigUtil.chestMinecart(DeeperDelvings.id("crimson_chest_minecart"));
        @RequiresAction(action = Action.RESTART)
        public ValidatedIdentifier warpedChestMinecart = ConfigUtil.chestMinecart(DeeperDelvings.id("warped_chest_minecart"));
        @RequiresAction(action = Action.RESTART)
        public ValidatedIdentifier deepslateChestMinecart = ConfigUtil.chestMinecart(DeeperDelvings.id("deepslate_chest_minecart"));
    }

    public static class BonusChests extends ConfigSection {
        @RequiresAction(action = Action.RESTART)
        public ValidatedBoolean mansionChests = new ValidatedBoolean(false);
        @RequiresAction(action = Action.RESTART)
        public ValidatedBoolean monumentChests = new ValidatedBoolean(false);
    }

	public static class OreSizeMultipliers extends ConfigSection {
        public ValidatedFloat minMult = ConfigUtil.steppedFloat(1, 2, 0.1F, 0.05F, "0.##");
        public ValidatedFloat maxMult = ConfigUtil.steppedFloat(1, 2, 0.1F, 0.05F, "0.##");
        public ValidatedInt multMaxY = new ValidatedInt(192, 384, -64);
        public ValidatedInt multMidY = new ValidatedInt(96, 384, -64);
        public ValidatedInt multMinY = new ValidatedInt(0, 384, -64);
	}

	public static class StructureSpawnMultipliers extends ConfigSection {
        public ValidatedFloat dungeonChanceMult = ConfigUtil.steppedFloat(
                1, 2, 0.1F, 0.05F, "0.##"
        );
        public ValidatedFloat mineshaftChanceMult = ConfigUtil.steppedFloat(
                1, 2, 0.1F, 0.05F, "0.##"
        );
	}

	public static class ModIntegration extends ConfigSection {
        @RequiresAction(action = Action.RESTART)
        public ValidatedList<Identifier> fierySpiderBiomes = ConfigUtil.suggestingIdentifier(
                Identifier.fromNamespaceAndPath("clifftree", "inferno"),
                ValidatedIdentifier.ofDynamicKey(
                        Registries.BIOME,
                        "deeper_delvings_biomes",
                        (id, b) -> true
                ).getAllowableIds()::get
        ).toList(Identifier.fromNamespaceAndPath("clifftree", "inferno"));
        @RequiresAction(action = Action.RESTART)
        public ValidatedBoolean lanternsBelongOnWallsCompat = new ValidatedBoolean();
		@RequiresAction(action = Action.RESTART)
		public ValidatedBoolean cliffTreeCompat = new ValidatedBoolean();
		@RequiresAction(action = Action.RESTART)
		public ValidatedBoolean dungeonsAndTavernsCompat = new ValidatedBoolean();
		@RequiresAction(action = Action.RESTART)
		public ValidatedBoolean enderscapeCompat = new ValidatedBoolean();
		@RequiresAction(action = Action.RESTART)
		public ValidatedBoolean explorifyCompat = new ValidatedBoolean();
		@RequiresAction(action = Action.RESTART)
		public ValidatedBoolean formationsNetherCompat = new ValidatedBoolean();
		@RequiresAction(action = Action.RESTART)
		public ValidatedBoolean formationsOverworldCompat = new ValidatedBoolean();
	}

	public static class Misc extends ConfigSection {
		public ValidatedInt caveAmbientSoundFrequency = new ValidatedInt(
                6000, 12000, 200,
                ValidatedNumber.WidgetType.TEXTBOX
        );
	}
}
