package me.pajic.deeper_delvings.mixin.worldgen.chest;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import me.pajic.deeper_delvings.worldgen.chest.ChestVariantRules;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.ArrayList;
import java.util.List;

@Mixin(StructureTemplate.class)
public class StructureTemplateMixin {

    @ModifyReturnValue(
            method = "processBlockInfos",
            at = @At("RETURN")
    )
    private static List<StructureBlockInfo> replaceChestVariants(
            List<StructureBlockInfo> infos,
            @Local(argsOnly = true, name = "level") ServerLevelAccessor level
    ) {
        List<StructureBlockInfo> result = infos;
        for (int i = 0; i < infos.size(); i++) {
            StructureBlockInfo info = infos.get(i);
            BlockState replaced = ChestVariantRules.replaceTemplateBlock(level.registryAccess(), info.state(), info.nbt());
            if (replaced == info.state()) continue;
            if (result == infos) result = new ArrayList<>(infos);
            result.set(i, new StructureBlockInfo(info.pos(), replaced, info.nbt()));
        }
        return result;
    }
}
