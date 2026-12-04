package me.pajic.deeper_delvings.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
//~ if <26.3 'core.registries.codec.RegistryCodecs;' -> 'core.RegistryCodecs;'
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.resources.ResourceKey;

public class ModCodecs {

    public static final int DEFAULT_PRIORITY = 1000;
    public static final MapCodec<Integer> PRIORITY = Codec.INT.optionalFieldOf("priority", DEFAULT_PRIORITY);

    public static <T> Codec<HolderSet<T>> holderSet(ResourceKey<? extends Registry<T>> registry) {
        //~ if <26.3 'RegistryCodecs.holderSet(' -> 'RegistryCodecs.homogeneousList('
        return RegistryCodecs.holderSet(registry);
    }
}
