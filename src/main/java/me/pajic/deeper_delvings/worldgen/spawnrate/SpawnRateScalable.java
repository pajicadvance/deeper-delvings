package me.pajic.deeper_delvings.worldgen.spawnrate;

import java.util.function.Supplier;

public interface SpawnRateScalable {

    void dd$setSpawnRateMultiplier(Supplier<Float> multiplier);
}
