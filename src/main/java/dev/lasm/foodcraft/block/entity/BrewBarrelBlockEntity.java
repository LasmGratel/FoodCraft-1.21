package dev.lasm.foodcraft.block.entity;

import dev.lasm.foodcraft.api.FluidAttachedRecipeInput;
import dev.lasm.foodcraft.api.FluidRecipeWrapper;
import dev.lasm.foodcraft.api.ItemHandlerProvider;
import dev.lasm.foodcraft.init.ModBlockEntityTypes;
import dev.lasm.foodcraft.init.ModRecipeTypes;
import dev.lasm.foodcraft.network.SyncFluidTank;
import dev.lasm.foodcraft.recipe.BrewingRecipe;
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
import org.jetbrains.annotations.Nullable;

public class BrewBarrelBlockEntity extends BaseBlockEntity implements ItemHandlerProvider {
    public static final int WORK_TIME = 8000;

    // Slots 0..2: 3 ingredients (1 each), Slot 3: output (64), Slot 4: visual hint
    public ItemStackHandler inventory;
    public SyncFluidTank fluidTank;

    public int cookingTime = 0;
    public int maxCookingTime = 0;

    @Nullable
    private RecipeHolder<BrewingRecipe> lastRecipe = null;
    @Nullable
    private ResourceLocation pendingRecipeId = null;

    private final CachedCheck<FluidAttachedRecipeInput, BrewingRecipe> quickCheck;

    public BrewBarrelBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntityTypes.BREW_BARREL.get(), pos, blockState);
        this.inventory = new ItemStackHandler(5) {
            @Override
            public int getSlotLimit(int slot) {
                return slot <= 2 ? 1 : super.getSlotLimit(slot);
            }

            @Override
            protected void onContentsChanged(int slot) {
                inventoryChanged();
            }
        };
        this.fluidTank = new SyncFluidTank(4000);
        fluidTank.setValidator(fluidStack -> fluidStack.getFluid().isSame(Fluids.WATER));
        fluidTank.setOnContentsChanged(this::inventoryChanged);
        this.quickCheck = RecipeManager.createCheck(ModRecipeTypes.BREWING.get());
    }

    @Nullable
    public RecipeHolder<BrewingRecipe> getActiveRecipe() {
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

    @Override
    protected void loadAdditional(CompoundTag tag, Provider registries) {
        super.loadAdditional(tag, registries);
        fluidTank.readFromNBT(registries, tag);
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
                    if (old.getSlots() > i + 1 && !old.getStackInSlot(i + 1).isEmpty()) {
                        inventory.setStackInSlot(i, old.getStackInSlot(i + 1).copy());
                    }
                }
                if (old.getSlots() > 4) {
                    inventory.setStackInSlot(3, old.getStackInSlot(4));
                }
                if (old.getSlots() > 5) {
                    inventory.setStackInSlot(4, old.getStackInSlot(5));
                }
            }
        }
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
            lastRecipe = (RecipeHolder<BrewingRecipe>) serverLevel.getRecipeManager().byKey(pendingRecipeId).orElse(null);
            pendingRecipeId = null;
        }
    }

    public static void tick(Level level, BlockPos blockPos, BlockState blockState, BrewBarrelBlockEntity blockEntity) {
        blockEntity.resolvePendingRecipe(level);

        if (blockEntity.lastRecipe != null) {
            if (blockEntity.cookingTime > 0) {
                blockEntity.cookingTime--;
                if (level instanceof ServerLevel serverLevel && blockEntity.cookingTime % 40 == 0) {
                    serverLevel.sendParticles(
                        ParticleTypes.BUBBLE_POP,
                        blockPos.getX() + 0.5, blockPos.getY() + 1.04, blockPos.getZ() + 0.5,
                        1, 0.08, 0.02, 0.08, 0.01
                    );
                }
            }
            blockEntity.setChanged();

            if (blockEntity.cookingTime <= 0) {
                ItemStack result = blockEntity.lastRecipe.value().getResultItem(level.registryAccess()).copy();
                if (blockEntity.inventory.insertItem(3, result, true).isEmpty()) {
                    blockEntity.inventory.insertItem(3, result, false);
                    blockEntity.inventory.setStackInSlot(4, ItemStack.EMPTY);
                    blockEntity.lastRecipe = null;
                    blockEntity.pendingRecipeId = null;
                    blockEntity.maxCookingTime = 0;
                    detectLit(level, blockPos, blockState, false);
                    level.playSound(null, blockPos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.8F, 1.0F);
                    blockEntity.inventoryChanged();
                }
            }
            return;
        }

        if (blockEntity.lastRecipe == null && blockEntity.inventory.getStackInSlot(3).isEmpty()) {
            var recipe = blockEntity.quickCheck.getRecipeFor(blockEntity.recipeWrapperLazy.get(), level).orElse(null);
            if (recipe != null) {
                ItemStack result = recipe.value().getResultItem(level.registryAccess());
                if (blockEntity.inventory.insertItem(3, result, true).isEmpty()) {
                    blockEntity.lastRecipe = recipe;
                    blockEntity.pendingRecipeId = null;
                    blockEntity.cookingTime = WORK_TIME;
                    blockEntity.maxCookingTime = WORK_TIME;
                    blockEntity.inventory.extractItem(0, 1, false);
                    blockEntity.inventory.extractItem(1, 1, false);
                    blockEntity.inventory.extractItem(2, 1, false);
                    blockEntity.fluidTank.drain(recipe.value().getFluidInput(), FluidAction.EXECUTE);
                    blockEntity.inventory.setStackInSlot(4, result.copyWithCount(1));
                    detectLit(level, blockPos, blockState, true);
                    level.playSound(null, blockPos, SoundEvents.WOODEN_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.7F, 0.9F);
                    blockEntity.inventoryChanged();
                    return;
                }
            }
        }

        detectLit(level, blockPos, blockState, blockEntity.lastRecipe != null);
    }

    @Override
    public ItemStackHandler getInventory() {
        return inventory;
    }
}
