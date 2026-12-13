package dev.lasm.foodcraft.block.entity;

import dev.lasm.foodcraft.api.HeatableBlockEntity;
import dev.lasm.foodcraft.api.ItemHandlerProvider;
import dev.lasm.foodcraft.compat.ForeignModTags;
import dev.lasm.foodcraft.init.ModBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;

public class StoveBlockEntity extends BaseBlockEntity implements ItemHandlerProvider {
    public ItemStackHandler inventory;

    public int burnTime = 0;
    public int maxBurnTime = 0;

    public StoveBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntityTypes.STOVE.get(), pos, blockState);
        this.inventory = new ItemStackHandler(1) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return slot == 0 && stack.getBurnTime(RecipeType.SMELTING) > 0;
            }

            @Override
            protected void onContentsChanged(int slot) {
                inventoryChanged();
            }
        };
    }

    public boolean hasFuelAvailable() {
        return burnTime > 0 || (!inventory.getStackInSlot(0).isEmpty() && inventory.getStackInSlot(0).getBurnTime(RecipeType.SMELTING) > 0);
    }

    public static boolean hasHeatDemand(Level level, BlockPos pos) {
        BlockPos above = pos.above();
        BlockEntity aboveBe = level.getBlockEntity(above);
        if (aboveBe instanceof HeatableBlockEntity heatable) {
            return heatable.needsHeat(level, above);
        }
        if (aboveBe != null) {
            return true;
        }
        if (level.getBlockState(above).is(ForeignModTags.HEAT_CONDUCTORS)) {
            BlockPos twoAbove = pos.above(2);
            BlockEntity twoAboveBe = level.getBlockEntity(twoAbove);
            if (twoAboveBe instanceof HeatableBlockEntity heatable) {
                return heatable.needsHeat(level, twoAbove);
            }
            if (twoAboveBe != null) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Inventory")) {
            loadInventoryFixedSize(inventory, tag.getCompound("Inventory"), registries);
        }
        burnTime = tag.getInt("BurnTime");
        maxBurnTime = tag.getInt("MaxBurnTime");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("FoodCraftVersion", CURRENT_DATA_VERSION);
        tag.put("Inventory", inventory.serializeNBT(registries));
        tag.putInt("BurnTime", burnTime);
        tag.putInt("MaxBurnTime", maxBurnTime);
    }

    public static void tick(Level level, BlockPos blockPos, BlockState blockState, @NotNull StoveBlockEntity blockEntity) {
        if (!hasHeatDemand(level, blockPos)) {
            detectLit(level, blockPos, blockState, false);
            return;
        }

        if (blockEntity.burnTime > 0) {
            blockEntity.burnTime--;
            detectLit(level, blockPos, blockState, true);
            blockEntity.setChanged();
        } else if (!blockEntity.inventory.getStackInSlot(0).isEmpty()) {
            ItemStack fuelStack = blockEntity.inventory.getStackInSlot(0);
            int fuel = fuelStack.getBurnTime(RecipeType.SMELTING);
            if (fuel > 0) {
                ItemStack remainder = fuelStack.getCraftingRemainingItem();
                blockEntity.inventory.extractItem(0, 1, false);
                if (!remainder.isEmpty()) {
                    ItemEntity drop = new ItemEntity(level, blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5, remainder);
                    level.addFreshEntity(drop);
                }
                int totalBurn = fuel * 2;
                blockEntity.maxBurnTime = totalBurn;
                blockEntity.burnTime = totalBurn;
                detectLit(level, blockPos, blockState, true);
                blockEntity.inventoryChanged();
            } else {
                detectLit(level, blockPos, blockState, false);
            }
        } else {
            if (blockEntity.maxBurnTime != 0) {
                blockEntity.maxBurnTime = 0;
                blockEntity.setChanged();
            }
            detectLit(level, blockPos, blockState, false);
        }
    }

    @Override
    public ItemStackHandler getInventory() {
        return inventory;
    }
}
