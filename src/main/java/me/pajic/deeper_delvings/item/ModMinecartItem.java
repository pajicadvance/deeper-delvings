package me.pajic.deeper_delvings.item;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.MinecartItem;
import org.jetbrains.annotations.NotNull;

public class ModMinecartItem extends MinecartItem {

    private final boolean enabled;

    public ModMinecartItem(EntityType<? extends AbstractMinecart> type, Properties properties, boolean enabled) {
        super(type, properties);
        this.enabled = enabled;
    }

    @Override
    public boolean isEnabled(@NotNull FeatureFlagSet featureFlagSet) {
        return enabled;
    }
}
