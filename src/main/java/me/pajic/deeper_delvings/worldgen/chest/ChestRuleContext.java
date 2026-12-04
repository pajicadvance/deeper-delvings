package me.pajic.deeper_delvings.worldgen.chest;

import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.Structure;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

public class ChestRuleContext {

    private static final ThreadLocal<Structure> STRUCTURE = new ThreadLocal<>();
    private static final ThreadLocal<PlacedFeature> FEATURE = new ThreadLocal<>();
    private static final AtomicInteger ACTIVE = new AtomicInteger();

    public static boolean active() {
        return ACTIVE.get() > 0 && (STRUCTURE.get() != null || FEATURE.get() != null);
    }

    public static @Nullable Structure structure() {
        return STRUCTURE.get();
    }

    public static @Nullable PlacedFeature feature() {
        return FEATURE.get();
    }

    public static void withStructure(Structure structure, Runnable action) {
        with(STRUCTURE, structure, () -> {
            action.run();
            return null;
        });
    }

    public static <T> T withFeature(PlacedFeature feature, Supplier<T> action) {
        return with(FEATURE, feature, action);
    }

    private static <V, T> T with(ThreadLocal<V> local, V value, Supplier<T> action) {
        if (local.get() != null) return action.get();
        local.set(value);
        ACTIVE.incrementAndGet();
        try {
            return action.get();
        } finally {
            ACTIVE.decrementAndGet();
            local.remove();
        }
    }
}
