package dev.lasm.foodcraft.block.entity;

import dev.lasm.foodcraft.api.FluidAttachedRecipeInput;
import dev.lasm.foodcraft.api.FluidRecipeWrapper;
import dev.lasm.foodcraft.api.ItemHandlerProvider;
import dev.lasm.foodcraft.block.BaseMachineBlock;
import dev.lasm.foodcraft.init.ModBlockEntityTypes;
import dev.lasm.foodcraft.init.ModRecipeTypes;
import dev.lasm.foodcraft.init.ModTags;
import dev.lasm.foodcraft.network.SyncFluidTank;
import dev.lasm.foodcraft.recipe.BeverageMakingRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeManager.CachedCheck;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.common.util.Lazy;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.RangedWrapper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class BeverageMakingBlockEntity extends BaseBlockEntity implements ItemHandlerProvider {
    public static final int WORK_TIME = 200;

    // Slot 0: fuel, Slot 1: coolant, Slot 2: ingredient, Slot 3: output cup (1), Slot 4: visual hint
    public ItemStackHandler inventory;
    public SyncFluidTank fluidTank;

    public int cookingTime = 0;
    public int burnTime = 0;
    public int maxCookingTime = 0;
    public int maxBurnTime = 0;
    public boolean isCooling = false;

    @Nullable
    private RecipeHolder<BeverageMakingRecipe> lastRecipe;
    @Nullable
    private ResourceLocation pendingRecipeId = null;

    private final CachedCheck<FluidAttachedRecipeInput, BeverageMakingRecipe> quickCheck;

    public BeverageMakingBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntityTypes.BEVERAGE_MAKING.get(), pos, blockState);
        this.inventory = new ItemStackHandler(5) {
            @Override
            public int getSlotLimit(int slot) {
                return slot >= 3 ? 1 : super.getSlotLimit(slot);
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return switch (slot) {
                    case 0 -> stack.getBurnTime(RecipeType.SMELTING) > 0;
                    case 1 -> stack.is(ModTags.COOLANTS);
                    default -> true;
                };
            }

            @Override
            protected void onContentsChanged(int slot) {
                inventoryChanged();
            }
        };

        this.fluidTank = new SyncFluidTank(8000);
        this.fluidTank.setValidator(fluidStack ->
            fluidStack.getFluid().isSame(Fluids.WATER) || fluidStack.getFluid().isSame(NeoForgeMod.MILK.get()));
        this.fluidTank.setOnContentsChanged(this::inventoryChanged);
        this.quickCheck = RecipeManager.createCheck(ModRecipeTypes.BEVERAGE_MAKING.get());
    }

    @Nullable
    public RecipeHolder<BeverageMakingRecipe> getActiveRecipe() {
        return lastRecipe;
    }

    public boolean hasActiveRecipe() {
        return lastRecipe != null || pendingRecipeId != null;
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
                if (old.getSlots() > 0) {
                    inventory.setStackInSlot(0, old.getStackInSlot(0));
                }
                if (old.getSlots() > 1) {
                    inventory.setStackInSlot(1, old.getStackInSlot(1));
                }
                if (old.getSlots() > 3) {
                    inventory.setStackInSlot(2, old.getStackInSlot(3));
                }
                if (old.getSlots() > 4 && !old.getStackInSlot(4).isEmpty()) {
                    inventory.setStackInSlot(3, old.getStackInSlot(4).copy());
                }
            }
        }
        cookingTime = tag.getInt("CookingTime");
        burnTime = tag.getInt("BurnTime");
        maxCookingTime = tag.getInt("MaxCookingTime");
        maxBurnTime = tag.getInt("MaxBurnTime");
        isCooling = tag.getBoolean("IsCooling");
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
        tag.putInt("BurnTime", burnTime);
        tag.putInt("MaxCookingTime", maxCookingTime);
        tag.putInt("MaxBurnTime", maxBurnTime);
        tag.putBoolean("IsCooling", isCooling);
        if (lastRecipe != null) {
            tag.putString("LastRecipe", lastRecipe.id().toString());
        } else if (pendingRecipeId != null) {
            tag.putString("LastRecipe", pendingRecipeId.toString());
        }
    }

    private final Lazy<FluidRecipeWrapper> recipeWrapperLazy = Lazy.of(() -> new FluidRecipeWrapper(new RangedWrapper(inventory, 2, 3), fluidTank));

    @SuppressWarnings("unchecked")
    private void resolvePendingRecipe(Level level) {
        if (lastRecipe == null && pendingRecipeId != null && level instanceof ServerLevel serverLevel) {
            lastRecipe = (RecipeHolder<BeverageMakingRecipe>) serverLevel.getRecipeManager().byKey(pendingRecipeId).orElse(null);
            pendingRecipeId = null;
        }
    }

    public boolean isValidBeverageIngredient(Level level, ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        for (RecipeHolder<BeverageMakingRecipe> holder : level.getRecipeManager().getAllRecipesFor(ModRecipeTypes.BEVERAGE_MAKING.get())) {
            if (!holder.value().getIngredients().isEmpty() && holder.value().getIngredients().get(0).test(stack)) {
                return true;
            }
        }
        return false;
    }

    public static void tick(Level level, BlockPos blockPos, BlockState blockState, @NotNull BeverageMakingBlockEntity blockEntity) {
        blockEntity.resolvePendingRecipe(level);

        if (blockEntity.lastRecipe != null) {
            boolean working = false;
            if (blockEntity.cookingTime > 0 && blockEntity.burnTime > 0) {
                blockEntity.burnTime--;
                blockEntity.cookingTime--;
                working = true;
                blockEntity.setChanged();
            } else if (blockEntity.cookingTime > 0) {
                int energy = 0;
                if (blockEntity.isCooling) {
                    ItemStack coolant = blockEntity.inventory.extractItem(1, 1, true);
                    if (coolant.is(ModTags.COOLANTS_LOW)) {
                        energy = 100;
                    } else if (coolant.is(ModTags.COOLANTS_MEDIUM)) {
                        energy = 200;
                    } else if (coolant.is(ModTags.COOLANTS_HIGH)) {
                        energy = 400;
                    }
                    if (energy > 0) {
                        blockEntity.inventory.extractItem(1, 1, false);
                    }
                } else {
                    ItemStack fuelStack = blockEntity.inventory.getStackInSlot(0);
                    energy = fuelStack.getBurnTime(RecipeType.SMELTING);
                    if (energy > 0) {
                        ItemStack remainder = fuelStack.getCraftingRemainingItem();
                        blockEntity.inventory.extractItem(0, 1, false);
                        if (!remainder.isEmpty()) {
                            level.addFreshEntity(new ItemEntity(level, blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5, remainder));
                        }
                    }
                }

                if (energy > 0) {
                    blockEntity.burnTime += energy;
                    blockEntity.maxBurnTime = energy;
                    blockEntity.burnTime--;
                    blockEntity.cookingTime--;
                    working = true;
                    blockEntity.inventoryChanged();
                }
            }

            detectLit(level, blockPos, blockState, working);
            if (working && level instanceof ServerLevel serverLevel && blockEntity.cookingTime % 5 == 0) {
                blockEntity.inventoryChanged();
                Direction facing = blockState.hasProperty(BaseMachineBlock.FACING)
                    ? blockState.getValue(BaseMachineBlock.FACING)
                    : Direction.NORTH;
                double px = blockPos.getX() + 0.5 + facing.getStepX() * 0.42;
                double pz = blockPos.getZ() + 0.5 + facing.getStepZ() * 0.42;
                serverLevel.sendParticles(
                    blockEntity.isCooling ? ParticleTypes.SNOWFLAKE : ParticleTypes.CAMPFIRE_COSY_SMOKE,
                    px, blockPos.getY() + 0.48, pz,
                    1, 0.04, 0.03, 0.04, 0.01
                );
            }

            if (blockEntity.cookingTime <= 0) {
                ItemStack result = blockEntity.lastRecipe.value().getResultItem(level.registryAccess()).copy();
                if (blockEntity.inventory.insertItem(3, result, true).isEmpty()) {
                    blockEntity.inventory.insertItem(3, result, false);
                    blockEntity.inventory.setStackInSlot(4, ItemStack.EMPTY);
                    blockEntity.lastRecipe = null;
                    blockEntity.pendingRecipeId = null;
                    blockEntity.maxCookingTime = 0;
                    detectLit(level, blockPos, blockState, false);
                    level.playSound(null, blockPos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.8F, 1.15F);
                    blockEntity.inventoryChanged();
                }
            }
            return;
        }

        // Pause energy consumption when idle or output tray is occupied
        if (blockEntity.lastRecipe == null && blockEntity.inventory.getStackInSlot(3).isEmpty()) {
            var recipe = blockEntity.quickCheck.getRecipeFor(blockEntity.recipeWrapperLazy.get(), level).orElse(null);
            if (recipe != null) {
                boolean needCool = recipe.value().isCool();
                boolean hasEnergy = (blockEntity.burnTime > 0 && blockEntity.isCooling == needCool)
                    || (needCool ? !blockEntity.inventory.getStackInSlot(1).isEmpty() : !blockEntity.inventory.getStackInSlot(0).isEmpty());
                ItemStack result = recipe.value().getResultItem(level.registryAccess());
                if (hasEnergy && blockEntity.inventory.insertItem(3, result, true).isEmpty()) {
                    if (blockEntity.isCooling != needCool) {
                        blockEntity.burnTime = 0;
                        blockEntity.maxBurnTime = 0;
                    }
                    blockEntity.lastRecipe = recipe;
                    blockEntity.pendingRecipeId = null;
                    blockEntity.isCooling = needCool;
                    blockEntity.cookingTime = WORK_TIME;
                    blockEntity.maxCookingTime = WORK_TIME;
                    blockEntity.inventory.extractItem(2, 1, false);
                    blockEntity.fluidTank.drain(recipe.value().getFluidInput(), FluidAction.EXECUTE);
                    blockEntity.inventory.setStackInSlot(4, result.copyWithCount(1));
                    detectLit(level, blockPos, blockState, true);
                    blockEntity.inventoryChanged();
                    return;
                }
            }
        }

        detectLit(level, blockPos, blockState, false);
    }

    @Override
    public ItemStackHandler getInventory() {
        return inventory;
    }
}
