package me.pajic.deeper_delvings.block;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
//? if <26.3 {
/*import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
*///?}

public class ModChestBlock extends ChestBlock {

    //? if <26.3 {
    /*public static final MapCodec<ModChestBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Identifier.CODEC.fieldOf("texture").forGetter(ModChestBlock::texture),
            BuiltInRegistries.SOUND_EVENT.byNameCodec().fieldOf("open_sound").forGetter(ChestBlock::getOpenChestSound),
            BuiltInRegistries.SOUND_EVENT.byNameCodec().fieldOf("close_sound").forGetter(ChestBlock::getCloseChestSound),
            propertiesCodec()
    ).apply(instance, ModChestBlock::new));
    *///?}

    private final Identifier texture;

    public ModChestBlock(Identifier texture, SoundEvent openSound, SoundEvent closeSound, Properties properties) {
        super(() -> ModBlockEntities.CHEST, openSound, closeSound, properties);
        this.texture = texture;
    }

    public Identifier texture() {
        return texture;
    }

    //? if <26.3 {
    /*@Override @NotNull
    public MapCodec<? extends ChestBlock> codec() {
        return CODEC;
    }
    *///?}

    @Override @NotNull
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        return new ModChestBlockEntity(pos, state);
    }
}
