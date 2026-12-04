package me.pajic.deeper_delvings.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.ChestLidController;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.entity.LidBlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class VesselBlockEntity extends RandomizableContainerBlockEntity implements LidBlockEntity {

    private static final float LID_SPEED = 0.1F;

    private final VesselType type;
    private NonNullList<ItemStack> items = NonNullList.withSize(27, ItemStack.EMPTY);
    private final ChestLidController lidController = new ChestLidController();
    private float lidAtChange;
    private long lidChangeTime;
    private boolean lidOpening;
    private long closeSoundTime = -1;
    private final ContainerOpenersCounter openersCounter = new ContainerOpenersCounter() {

        @Override
        protected void onOpen(@NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState state) {
            type.onOpen(level, pos);
            changeLid(level, true);
            updateBlockState(level, pos, state, true);
        }

        @Override
        protected void onClose(@NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState state) {
            changeLid(level, false);
            updateBlockState(level, pos, state, false);
        }

        @Override
        protected void openerCountChanged(@NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState state, int previous, int current) {
            level.blockEvent(pos, state.getBlock(), 1, current);
        }

        @Override
        public boolean isOwnContainer(@NotNull Player player) {
            return player.containerMenu instanceof ChestMenu menu && menu.getContainer() == VesselBlockEntity.this;
        }
    };

    public VesselBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.VESSEL, pos, state);
        type = state.getBlock() instanceof VesselBlock vessel ? vessel.type() : VesselType.SOUL_URN;
    }

    public static void lidAnimateTick(Level level, BlockPos pos, BlockState state, VesselBlockEntity vessel) {
        vessel.lidController.tickLid();
    }

    @Override
    public boolean triggerEvent(int id, int param) {
        if (id == 1) {
            lidController.shouldBeOpen(param > 0);
            return true;
        }
        return super.triggerEvent(id, param);
    }

    @Override
    public float getOpenNess(float partialTicks) {
        return lidController.getOpenness(partialTicks);
    }

    @Override
    protected void saveAdditional(@NotNull ValueOutput output) {
        super.saveAdditional(output);
        if (!trySaveLootTable(output)) ContainerHelper.saveAllItems(output, items);
    }

    @Override
    protected void loadAdditional(@NotNull ValueInput input) {
        super.loadAdditional(input);
        items = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
        if (!tryLoadLootTable(input)) ContainerHelper.loadAllItems(input, items);
    }

    @Override
    public int getContainerSize() {
        return 27;
    }

    @Override @NotNull
    protected NonNullList<ItemStack> getItems() {
        return items;
    }

    @Override
    protected void setItems(@NotNull NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override @NotNull
    protected Component getDefaultName() {
        return type.containerName();
    }

    @Override @NotNull
    protected AbstractContainerMenu createMenu(int containerId, @NotNull Inventory inventory) {
        return ChestMenu.threeRows(containerId, inventory, this);
    }

    @Override
    public void startOpen(@NotNull ContainerUser user) {
        if (!remove && !user.getLivingEntity().isSpectator()) {
            openersCounter.incrementOpeners(user.getLivingEntity(), getLevel(), getBlockPos(), getBlockState(), user.getContainerInteractionRange());
        }
    }

    @Override
    public void stopOpen(@NotNull ContainerUser user) {
        if (!remove && !user.getLivingEntity().isSpectator()) {
            openersCounter.decrementOpeners(user.getLivingEntity(), getLevel(), getBlockPos(), getBlockState());
        }
    }

    @Override @NotNull
    public List<ContainerUser> getEntitiesWithContainerOpen() {
        return openersCounter.getEntitiesWithContainerOpen(getLevel(), getBlockPos());
    }

    public void recheckOpen() {
        if (!remove) openersCounter.recheckOpeners(getLevel(), getBlockPos(), getBlockState());
    }

    public void tickCloseSound() {
        if (remove || closeSoundTime < 0 || level == null) return;
        long remaining = closeSoundTime - level.getGameTime();
        if (remaining > 0) {
            level.scheduleTick(getBlockPos(), getBlockState().getBlock(), (int) remaining);
            return;
        }
        closeSoundTime = -1;
        type.onClose(level, getBlockPos());
    }

    private void changeLid(Level level, boolean opening) {
        long time = level.getGameTime();
        lidAtChange = lidOpenness(time);
        lidChangeTime = time;
        lidOpening = opening;
        if (opening) {
            closeSoundTime = -1;
            return;
        }
        closeSoundTime = time + Math.max(0, Mth.ceil(lidAtChange / LID_SPEED) - type.closeSoundLead());
        tickCloseSound();
    }

    private float lidOpenness(long time) {
        float change = (time - lidChangeTime) * LID_SPEED;
        return lidOpening ? Math.min(1.0F, lidAtChange + change) : Math.max(0.0F, lidAtChange - change);
    }

    private void updateBlockState(Level level, BlockPos pos, BlockState state, boolean open) {
        level.setBlockAndUpdate(pos, state.setValue(VesselBlock.OPEN, open));
    }
}
