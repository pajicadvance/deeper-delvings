package me.pajic.deeper_delvings.config;

import me.fzzyhmstrs.fzzy_config.util.AllowableIdentifiers;
import me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIdentifier;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedFloat;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedNumber;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.text.DecimalFormat;
import java.util.List;
import java.util.function.Supplier;

public class ConfigUtil {

    public static ValidatedFloat steppedFloat(float defaultValue, float max, float min, float step, String format) {
        return ValidatedNumber.setFormat(
                ValidatedNumber.withIncrement(new ValidatedFloat(defaultValue, max, min, ValidatedNumber.WidgetType.TEXTBOX_WITH_BUTTONS), step),
                new DecimalFormat(format)
        );
    }

    static ValidatedIdentifier chestBlock(Identifier defaultId) {
        return suggestingIdentifier(defaultId, () -> BuiltInRegistries.BLOCK.keySet().stream()
                .filter(id -> BuiltInRegistries.BLOCK.getValue(id) instanceof ChestBlock)
                .sorted()
                .toList()
        );
    }

    static ValidatedIdentifier containerBlock(Identifier defaultId) {
        return suggestingIdentifier(defaultId, () -> BuiltInRegistries.BLOCK.keySet().stream()
                .filter(id -> isHorizontalContainer(BuiltInRegistries.BLOCK.getValue(id)))
                .sorted()
                .toList()
        );
    }

    private static boolean isHorizontalContainer(Block block) {
        return block instanceof EntityBlock && block.defaultBlockState().hasProperty(BlockStateProperties.HORIZONTAL_FACING);
    }

    static ValidatedIdentifier chestMinecart(Identifier defaultId) {
        return suggestingIdentifier(defaultId, () -> BuiltInRegistries.ENTITY_TYPE.keySet().stream()
                .filter(id -> id.getPath().contains("chest_minecart"))
                .sorted()
                .toList()
        );
    }

    static ValidatedIdentifier suggestingIdentifier(Identifier defaultId, Supplier<List<Identifier>> suggestions) {
        return new ValidatedIdentifier(defaultId, new AllowableIdentifiers(id -> true, suggestions));
    }
}
