package me.pajic.deeper_delvings.util;

import net.minecraft.core.Registry;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.ToIntFunction;
import java.util.stream.Collectors;

public class  RegistryUtil {

    public static <T> List<T> sortByPriority(Registry<T> registry, ToIntFunction<T> priority) {
        Map<T, String> ids = registry.entrySet().stream().collect(Collectors.toMap(
                Map.Entry::getValue, entry -> entry.getKey().identifier().toString(), (a, b) -> a
        ));
        return registry.stream()
                .sorted(Comparator.comparingInt(priority).reversed().thenComparing(ids::get))
                .toList();
    }
}
