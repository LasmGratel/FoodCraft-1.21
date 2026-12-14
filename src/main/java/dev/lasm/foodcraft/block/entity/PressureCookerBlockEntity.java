package dev.lasm.foodcraft.block.entity;

import dev.lasm.foodcraft.api.FluidAttachedRecipeInput;
import dev.lasm.foodcraft.api.FluidRecipeWrapper;
import dev.lasm.foodcraft.api.HeatableBlockEntity;
import dev.lasm.foodcraft.api.ItemHandlerProvider;
import dev.lasm.foodcraft.block.PressureCookerBlock;
import dev.lasm.foodcraft.init.ModBlockEntityTypes;
import dev.lasm.foodcraft.init.ModRecipeTypes;
import dev.lasm.foodcraft.network.SyncFluidTank;
import dev.lasm.foodcraft.recipe.PressureCookingRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeManager.CachedCheck;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.util.Lazy;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.RangedWrapper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class PressureCookerBlockEntity extends BaseBlockEntity implements HeatableBlockEntity, ItemHandlerProvider {
    public static final int WORK_TIME = 200;

    // Slots 0..2: 3 ingredients (1 each), Slot 3: output (1)
    public ItemStackHandler inventory;
    public SyncFluidTank fluidTank;

    public boolean lidClosed = false;
    public int cookingTime = 0;
    public int maxCookingTime = 0;

    @Nullable
    private RecipeHolder<PressureCookingRecipe> lastRecipe;
    @Nullable
    private ResourceLocation pendingRecipeId = null;

    private final CachedCheck<FluidAttachedRecipeInput, PressureCookingRecipe> quickCheck;

    public PressureCookerBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntityTypes.PRESSURE_COOKER.get(), pos, blockState);
        this.inventory = new ItemStackHandler(4) {
            @Override
            public int getSlotLimit(int slot) {
                return slot == 3 ? super.getSlotLimit(slot) : 1;
            }

            @Override
            protected void onContentsChanged(int slot) {
                inventoryChanged();
            }
        };

        this.fluidTank = new SyncFluidTank(1000);
        fluidTank.setValidator(fluidStack -> fluidStack.getFluid().isSame(Fluids.WATER));
        fluidTank.setOnContentsChanged(this::inventoryChanged);
        this.quickCheck = RecipeManager.createCheck(ModRecipeTypes.PRESSURE_COOKING.get());
    }

    public void setLidClosed(boolean closed) {
        this.lidClosed = closed;
        if (this.level != null && !this.level.isClientSide) {
            BlockState state = getBlockState();
            if (state.hasProperty(PressureCookerBlock.OPEN) && state.getValue(PressureCookerBlock.OPEN) != !closed) {
                this.level.setBlock(this.worldPosition, state.setValue(PressureCookerBlock.OPEN, !closed), 3);
            }
        }
        inventoryChanged();
    }

    @Nullable
    public RecipeHolder<PressureCookingRecipe> getActiveRecipe() {
        return lastRecipe;
    }

    public int getIngredientCount() {
        int count = 0;
        for (int i = 0; i < 3; i++) {
            if (!inventory.getStackInSlot(i).isEmpty()) {
                count++;
            }
        }
        return count;
    }

    public boolean hasMatchingRecipe(Level level) {
        return quickCheck.getRecipeFor(recipeWrapperLazy.get(), level).isPresent();
    }

    public void cancelCooking() {
        lastRecipe = null;
        pendingRecipeId = null;
        cookingTime = 0;
        maxCookingTime = 0;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, Provider registries) {
        super.loadAdditional(tag, registries);
        fluidTank.readFromNBT(registries, tag);
        if (fluidTank.getFluidAmount() > fluidTank.getCapacity()) {
            fluidTank.setFluid(fluidTank.getFluid().copyWithAmount(fluidTank.getCapacity()));
        }
        if (tag.contains("Inventory")) {
            int version = tag.getInt("FoodCraftVersion");
            if (version >= CURRENT_DATA_VERSION) {
                loadInventoryFixedSize(inventory, tag.getCompound("Inventory"), registries);
            } else {
                ItemStackHandler old = readRawInventory(tag.getCompound("Inventory"), registries);
                for (int i = 0; i < inventory.getSlots(); i++) {
                    inventory.setStackInSlot(i, ItemStack.EMPTY);
                }
                for (int i = 0; i < 3; i++) {
                    if (old.getSlots() > i + 2 && !old.getStackInSlot(i + 2).isEmpty()) {
                        inventory.setStackInSlot(i, old.getStackInSlot(i + 2).copy());
                    }
                }
                if (old.getSlots() > 5 && !old.getStackInSlot(5).isEmpty()) {
                    inventory.setStackInSlot(3, old.getStackInSlot(5).copy());
                }
            }
        }
        lidClosed = tag.contains("LidClosed")
            ? tag.getBoolean("LidClosed")
            : tag.contains("LastRecipe") && !tag.getString("LastRecipe").isEmpty();
        cookingTime = tag.getInt("CookingTime");
        maxCookingTime = tag.getInt("MaxCookingTime");
        if (tag.contains("LastRecipe")) {
            pendingRecipeId = ResourceLocation.tryParse(tag.getString("LastRecipe"));
        } else {
            pendingRecipeId = null;
            lastRecipe = null;
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("FoodCraftVersion", CURRENT_DATA_VERSION);
        fluidTank.writeToNBT(registries, tag);
        tag.put("Inventory", inventory.serializeNBT(registries));
        tag.putBoolean("LidClosed", lidClosed);
        tag.putInt("CookingTime", cookingTime);
        tag.putInt("MaxCookingTime", maxCookingTime);
        if (lastRecipe != null) {
            tag.putString("LastRecipe", lastRecipe.id().toString());
        } else if (pendingRecipeId != null) {
            tag.putString("LastRecipe", pendingRecipeId.toString());
        }
    }

    private final Lazy<FluidRecipeWrapper> recipeWrapperLazy = Lazy.of(() -> new FluidRecipeWrapper(new RangedWrapper(inventory, 0, 3), fluidTank));

    @SuppressWarnings("unchecked")
    private void resolvePendingRecipe(Level level) {
        if (lastRecipe == null && pendingRecipeId != null && level instanceof ServerLevel serverLevel) {
            lastRecipe = (RecipeHolder<PressureCookingRecipe>) serverLevel.getRecipeManager().byKey(pendingRecipeId).orElse(null);
            pendingRecipeId = null;
        }
    }

    @Override
    public boolean needsHeat(Level level, BlockPos pos) {
        if (!lidClosed) {
            return false;
        }
        if (lastRecipe != null || pendingRecipeId != null) {
            return true;
        }
        return inventory.getStackInSlot(3).isEmpty() && hasMatchingRecipe(level);
    }

    public static void tick(Level level, BlockPos blockPos, BlockState blockState, @NotNull PressureCookerBlockEntity blockEntity) {
        blockEntity.resolvePendingRecipe(level);

        boolean shouldBeOpen = !blockEntity.lidClosed;
        if (blockState.hasProperty(PressureCookerBlock.OPEN) && blockState.getValue(PressureCookerBlock.OPEN) != shouldBeOpen) {
            blockState = blockState.setValue(PressureCookerBlock.OPEN, shouldBeOpen);
            level.setBlock(blockPos, blockState, 3);
        }

        if (!blockEntity.lidClosed) {
            detectLit(level, blockPos, blockState, false);
            return;
        }

        if (blockEntity.lastRecipe != null) {
            if (blockEntity.isHeated(level, blockPos)) {
                blockEntity.cookingTime--;
                detectLit(level, blockPos, blockState, true);

                if (level instanceof ServerLevel serverLevel && blockEntity.cookingTime % 3 == 0) {
                    serverLevel.sendParticles(
                        ParticleTypes.CLOUD,
                        blockPos.getX() + 0.5, blockPos.getY() + 1.03, blockPos.getZ() + 0.5,
                        1, 0.02, 0.0, 0.02, 0.08
                    );
                }
                if (blockEntity.cookingTime % 20 == 0) {
                    level.playSound(null, blockPos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.2F, 1.8F);
                }

                if (blockEntity.cookingTime <= 0) {
                    ItemStack result = blockEntity.lastRecipe.value().getResultItem(level.registryAccess()).copy();
                    if (blockEntity.inventory.insertItem(3, result, true).isEmpty()) {
                        blockEntity.inventory.insertItem(3, result, false);
                        blockEntity.lastRecipe = null;
                        blockEntity.pendingRecipeId = null;
                        blockEntity.cookingTime = 0;
                        blockEntity.maxCookingTime = 0;
                        detectLit(level, blockPos, blockState, false);
                        level.playSound(null, blockPos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.8F, 1.3F);
                        blockEntity.inventoryChanged();
                    }
                } else {
                    blockEntity.setChanged();
                }
            } else {
                detectLit(level, blockPos, blockState, false);
            }
            return;
        }

        if (blockEntity.inventory.getStackInSlot(3).isEmpty()) {
            var recipe = blockEntity.quickCheck.getRecipeFor(blockEntity.recipeWrapperLazy.get(), level).orElse(null);
            if (recipe != null && blockEntity.hasAvailableHeat(level, blockPos)) {
                blockEntity.lastRecipe = recipe;
                blockEntity.pendingRecipeId = null;
                blockEntity.cookingTime = WORK_TIME;
                blockEntity.maxCookingTime = WORK_TIME;
                blockEntity.inventory.extractItem(0, 1, false);
                blockEntity.inventory.extractItem(1, 1, false);
                blockEntity.inventory.extractItem(2, 1, false);
                blockEntity.fluidTank.drain(recipe.value().getFluidInput(), FluidAction.EXECUTE);
                detectLit(level, blockPos, blockState, blockEntity.isHeated(level, blockPos));
                blockEntity.inventoryChanged();
                return;
            }
        }

        detectLit(level, blockPos, blockState, false);
    }

    @Override
    public ItemStackHandler getInventory() {
        return inventory;
    }
}
