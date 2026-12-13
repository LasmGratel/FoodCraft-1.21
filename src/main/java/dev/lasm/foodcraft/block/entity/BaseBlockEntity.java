package dev.lasm.foodcraft.block.entity;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.items.ItemStackHandler;

public class BaseBlockEntity extends BlockEntity {
    public static final int CURRENT_DATA_VERSION = 2;

    public BaseBlockEntity(BlockEntityType<?> type,
        BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
    }

    protected static ItemStackHandler readRawInventory(CompoundTag invTag, HolderLookup.Provider registries) {
        ItemStackHandler temp = new ItemStackHandler(1);
        temp.deserializeNBT(registries, invTag);
        return temp;
    }

    protected static void loadInventoryFixedSize(ItemStackHandler target, CompoundTag invTag, HolderLookup.Provider registries) {
        ItemStackHandler raw = readRawInventory(invTag, registries);
        for (int i = 0; i < target.getSlots(); i++) {
            target.setStackInSlot(i, i < raw.getSlots() ? raw.getStackInSlot(i) : ItemStack.EMPTY);
        }
    }

    public static void detectLit(Level level, BlockPos blockPos, BlockState blockState, boolean working) {
        if (blockState.getValue(BlockStateProperties.LIT) != working) {
            level.setBlock(blockPos, blockState.setValue(BlockStateProperties.LIT, working), 3);
        }
    }

    @Override
    @Nullable
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveWithoutMetadata(registries);
    }

    public void inventoryChanged() {
        super.setChanged();
        if (this.level != null) {
            this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 2);
        }

    }
}
