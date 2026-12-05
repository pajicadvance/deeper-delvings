package me.pajic.deeper_delvings.util;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;
import java.util.stream.Collectors;

public class  RegistryUtil {

    public static <T> List<T> sortByPriority(Registry<T> registry, ToIntFunction<T> priority) {
        return sortByPriority(registry, priority, id -> true);
    }

    public static <T> List<T> sortByPriority(Registry<T> registry, ToIntFunction<T> priority, Predicate<Identifier> filter) {
        Map<T, String> ids = registry.entrySet().stream()
                .filter(entry -> filter.test(entry.getKey().identifier()))
                .collect(Collectors.toMap(
                        Map.Entry::getValue, entry -> entry.getKey().identifier().toString(), (a, b) -> a
                ));
        return ids.keySet().stream()
                .sorted(Comparator.comparingInt(priority).reversed().thenComparing(ids::get))
                .toList();
    }
}
