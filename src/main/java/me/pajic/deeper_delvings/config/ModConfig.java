package me.pajic.deeper_delvings.config;

import me.fzzyhmstrs.fzzy_config.annotations.Action;
import me.fzzyhmstrs.fzzy_config.annotations.RequiresAction;
import me.fzzyhmstrs.fzzy_config.annotations.Version;
import me.fzzyhmstrs.fzzy_config.config.Config;
import me.fzzyhmstrs.fzzy_config.config.ConfigSection;
import me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedList;
import me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIdentifier;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedBoolean;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedFloat;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedInt;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedNumber;
import me.pajic.deeper_delvings.DeeperDelvings;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;

@Version(version = 1)
public class ModConfig extends Config {

	public ModConfig() {
		super(DeeperDelvings.id("config"));
	}

    @RequiresAction(action = Action.RESTART)
    public ValidatedBoolean deepslateMineshaftVariant = new ValidatedBoolean();
    @RequiresAction(action = Action.RESTART)
    public ValidatedBoolean netherMineshafts = new ValidatedBoolean();
    @RequiresAction(action = Action.RESTART)
    public ValidatedBoolean deepslateDungeonVariant = new ValidatedBoolean();
    public NetherDungeons netherDungeons = new NetherDungeons();
    public BonusChests bonusChests = new BonusChests();
	public OreSizeMultipliers oreSizeMultipliers = new OreSizeMultipliers();
	public StructureSpawnMultipliers structureSpawnMultipliers = new StructureSpawnMultipliers();
	public ModIntegration modIntegration = new ModIntegration();
	public Misc misc = new Misc();

    public static class NetherDungeons extends ConfigSection {
        @RequiresAction(action = Action.RESTART)
        public ValidatedBoolean netherWastes = new ValidatedBoolean();
        public ValidatedFloat netherWastesBlazeChance = ConfigUtil.steppedFloat(0, 1, 0, 0.01F, "0.##");
        public ValidatedBoolean soulSandValley = new ValidatedBoolean();
        public ValidatedFloat soulSandValleyWitherSkeletonChance = ConfigUtil.steppedFloat(0, 1, 0, 0.01F, "0.##");
        public ValidatedBoolean basaltDeltas = new ValidatedBoolean();
        public ValidatedBoolean crimsonForest = new ValidatedBoolean();
        public ValidatedBoolean warpedForest = new ValidatedBoolean();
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
        public ValidatedFloat dungeonChanceMult = ConfigUtil.steppedFloat(1, 2, 0.1F, 0.05F, "0.##");
        public ValidatedFloat mineshaftChanceMult = ConfigUtil.steppedFloat(1, 2, 0.1F, 0.05F, "0.##");
	}

	public static class ModIntegration extends ConfigSection {
		@RequiresAction(action = Action.RESTART)
		public ValidatedList<Identifier> fierySpiderBiomes = ConfigUtil.suggestingIdentifier(
				Identifier.fromNamespaceAndPath("clifftree", "inferno"),
				ValidatedIdentifier.ofDynamicKey(Registries.BIOME, "deeper_delvings_biomes", (id, b) -> true).getAllowableIds()::get
		).toList(Identifier.fromNamespaceAndPath("clifftree", "inferno"));
	}

	public static class Misc extends ConfigSection {
		public ValidatedInt caveAmbientSoundFrequency = new ValidatedInt(6000, 12000, 200, ValidatedNumber.WidgetType.TEXTBOX);
	}
}
