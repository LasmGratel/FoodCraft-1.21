package dev.lasm.foodcraft.block.entity;

import dev.lasm.foodcraft.api.ItemHandlerProvider;
import dev.lasm.foodcraft.block.BaseMachineBlock;
import dev.lasm.foodcraft.init.ModBlockEntityTypes;
import dev.lasm.foodcraft.init.ModRecipeTypes;
import dev.lasm.foodcraft.recipe.MillingRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeManager.CachedCheck;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.util.Lazy;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.RangedWrapper;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class MillBlockEntity extends BaseBlockEntity implements ItemHandlerProvider {
    public static final int WORK_TIME = 40;
    public static final float DEGREES_PER_TICK = 18.0F;

    public ItemStackHandler inventory;

    public int cookingTime = 0;
    public int burnTime = 0;
    public int maxBurnTime = 0;
    public int manualSpinTicks = 0;
    public boolean spinning = false;

    public float rotationAngle = 0.0F;
    public float prevRotationAngle = 0.0F;

    @Nullable
    private RecipeHolder<MillingRecipe> lastRecipe;
    @Nullable
    private ResourceLocation pendingRecipeId;
    private boolean legacyRecipeActive;

    private final CachedCheck<RecipeInput, MillingRecipe> quickCheck;

    public MillBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntityTypes.MILL.get(), pos, blockState);
        this.inventory = new ItemStackHandler(3) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return switch (slot) {
                    case 0 -> stack.getBurnTime(RecipeType.SMELTING) > 0;
                    default -> true;
                };
            }

            @Override
            protected void onContentsChanged(int slot) {
                inventoryChanged();
            }
        };

        this.quickCheck = RecipeManager.createCheck(ModRecipeTypes.MILLING.get());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Inventory")) {
            loadInventoryFixedSize(inventory, tag.getCompound("Inventory"), registries);
        }
        int dataVersion = tag.getInt("FoodCraftVersion");
        cookingTime = tag.getInt("CookingTime");
        burnTime = tag.getInt("BurnTime");
        maxBurnTime = tag.getInt("MaxBurnTime");
        manualSpinTicks = tag.getInt("ManualSpinTicks");
        spinning = tag.getBoolean("Spinning");
        pendingRecipeId = ResourceLocation.tryParse(tag.getString("LastRecipe"));
        legacyRecipeActive = tag.getBoolean("LegacyRecipeActive")
            || (dataVersion < CURRENT_DATA_VERSION && pendingRecipeId != null);
        if (dataVersion < CURRENT_DATA_VERSION && pendingRecipeId != null) {
            int oldMaxCookingTime = tag.getInt("MaxCookingTime");
            int remainingTime = tag.getInt("CookingTime");
            cookingTime = oldMaxCookingTime > 0
                ? Math.round((oldMaxCookingTime - remainingTime) * (float) WORK_TIME / oldMaxCookingTime)
                : 0;
            cookingTime = Math.max(0, Math.min(WORK_TIME, cookingTime));
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("FoodCraftVersion", CURRENT_DATA_VERSION);
        tag.put("Inventory", inventory.serializeNBT(registries));
        tag.putInt("CookingTime", cookingTime);
        tag.putInt("BurnTime", burnTime);
        tag.putInt("MaxBurnTime", maxBurnTime);
        tag.putInt("ManualSpinTicks", manualSpinTicks);
        tag.putBoolean("Spinning", spinning);
        tag.putBoolean("LegacyRecipeActive", legacyRecipeActive);
        if (lastRecipe != null) {
            tag.putString("LastRecipe", lastRecipe.id().toString());
        } else if (pendingRecipeId != null) {
            tag.putString("LastRecipe", pendingRecipeId.toString());
        }
    }

    private final Lazy<RecipeWrapper> recipeWrapperLazy = Lazy.of(() -> new RecipeWrapper(new RangedWrapper(inventory, 1, 2)));

    @SuppressWarnings("unchecked")
    private void resolvePendingRecipe(Level level) {
        if (lastRecipe == null && pendingRecipeId != null && level instanceof ServerLevel serverLevel) {
            lastRecipe = (RecipeHolder<MillingRecipe>) serverLevel.getRecipeManager().byKey(pendingRecipeId).orElse(null);
            if (lastRecipe != null) {
                pendingRecipeId = null;
            }
        }
    }

    public boolean isValidIngredient(Level level, ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return quickCheck.getRecipeFor(new SingleRecipeInput(stack.copyWithCount(1)), level).isPresent();
    }

    public boolean hasValidIngredient(Level level) {
        return quickCheck.getRecipeFor(recipeWrapperLazy.get(), level).isPresent();
    }

    public void crankManual() {
        this.manualSpinTicks = 20;
        this.spinning = true;
        inventoryChanged();
    }

    public static void clientTick(Level level, BlockPos blockPos, BlockState blockState, @NotNull MillBlockEntity blockEntity) {
        blockEntity.prevRotationAngle = blockEntity.rotationAngle;
        if (blockEntity.spinning) {
            blockEntity.rotationAngle = (blockEntity.rotationAngle + DEGREES_PER_TICK) % 360.0F;
        }
    }

    public static void serverTick(Level level, BlockPos blockPos, BlockState blockState, @NotNull MillBlockEntity blockEntity) {
        blockEntity.resolvePendingRecipe(level);
        RecipeHolder<MillingRecipe> recipe = blockEntity.lastRecipe != null
            ? blockEntity.lastRecipe
            : blockEntity.quickCheck.getRecipeFor(blockEntity.recipeWrapperLazy.get(), level).orElse(null);
        if (recipe == null) {
            if (blockEntity.pendingRecipeId != null) {
                return;
            }
            boolean syncNeeded = blockEntity.spinning || blockEntity.cookingTime != 0 || blockEntity.manualSpinTicks != 0;
            blockEntity.cookingTime = 0;
            blockEntity.manualSpinTicks = 0;
            blockEntity.spinning = false;
            detectLit(level, blockPos, blockState, false);
            if (syncNeeded) {
                blockEntity.inventoryChanged();
            }
            return;
        }

        boolean hasHopperBelow = level.getCapability(Capabilities.ItemHandler.BLOCK, blockPos.below(), Direction.UP) != null;
        ItemStack previewResult = recipe.value().getResultItem(level.registryAccess());
        if (hasHopperBelow && !blockEntity.inventory.insertItem(2, previewResult, true).isEmpty()) {
            boolean syncNeeded = blockEntity.spinning;
            blockEntity.spinning = false;
            detectLit(level, blockPos, blockState, false);
            if (syncNeeded) {
                blockEntity.inventoryChanged();
            }
            return;
        }

        boolean byFuel = false;
        boolean byManual = false;
        boolean syncFuel = false;

        if (blockEntity.burnTime > 0) {
            blockEntity.burnTime--;
            byFuel = true;
            blockEntity.setChanged();
        } else if (!blockEntity.inventory.getStackInSlot(0).isEmpty()) {
            ItemStack fuelStack = blockEntity.inventory.getStackInSlot(0);
            int fuel = fuelStack.getBurnTime(RecipeType.SMELTING);
            if (fuel > 0) {
                ItemStack remainder = fuelStack.getCraftingRemainingItem();
                blockEntity.inventory.extractItem(0, 1, false);
                if (!remainder.isEmpty()) {
                    level.addFreshEntity(new ItemEntity(level, blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5, remainder));
                }
                blockEntity.burnTime += fuel;
                blockEntity.maxBurnTime = fuel;
                blockEntity.burnTime--;
                byFuel = true;
                syncFuel = true;
            }
        }

        if (!byFuel && blockEntity.manualSpinTicks > 0) {
            blockEntity.manualSpinTicks--;
            byManual = true;
            blockEntity.setChanged();
        }

        boolean nowSpinning = byFuel || byManual;
        detectLit(level, blockPos, blockState, byFuel);

        boolean completed = false;
        if (nowSpinning) {
            blockEntity.cookingTime++;
            if (level instanceof ServerLevel serverLevel && blockEntity.cookingTime % 5 == 0) {
                ItemStack sample = blockEntity.inventory.getStackInSlot(1);
                if (!sample.isEmpty()) {
                    serverLevel.sendParticles(
                        new ItemParticleOption(ParticleTypes.ITEM, sample.copy()),
                        blockPos.getX() + 0.5, blockPos.getY() + 0.72, blockPos.getZ() + 0.5,
                        3, 0.25, 0.03, 0.25, 0.03
                    );
                }
            }
            if (blockEntity.cookingTime % 10 == 0) {
                level.playSound(null, blockPos, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 0.28F, 0.95F);
            }
            if (blockEntity.cookingTime >= WORK_TIME) {
                blockEntity.cookingTime = 0;
                if (!blockEntity.legacyRecipeActive) {
                    blockEntity.inventory.extractItem(1, 1, false);
                }
                ItemStack result = previewResult.copy();
                if (hasHopperBelow && blockEntity.inventory.insertItem(2, result, true).isEmpty()) {
                    blockEntity.inventory.insertItem(2, result, false);
                } else {
                    Direction facing = blockState.hasProperty(BaseMachineBlock.FACING)
                        ? blockState.getValue(BaseMachineBlock.FACING)
                        : Direction.NORTH;
                    double vx = facing.getStepX() * 0.06 + (level.random.nextDouble() - 0.5) * 0.03;
                    double vz = facing.getStepZ() * 0.06 + (level.random.nextDouble() - 0.5) * 0.03;
                    ItemEntity drop = new ItemEntity(
                        level,
                        blockPos.getX() + 0.5 + facing.getStepX() * 0.35,
                        blockPos.getY() + 0.85,
                        blockPos.getZ() + 0.5 + facing.getStepZ() * 0.35,
                        result,
                        vx, 0.14, vz
                    );
                    drop.setDefaultPickUpDelay();
                    level.addFreshEntity(drop);
                }
                level.playSound(null, blockPos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.6F, 1.1F);
                blockEntity.lastRecipe = null;
                blockEntity.legacyRecipeActive = false;
                completed = true;
            }
        }

        if (nowSpinning != blockEntity.spinning || syncFuel || completed) {
            blockEntity.spinning = nowSpinning;
            blockEntity.inventoryChanged();
        }
    }

    @Override
    public ItemStackHandler getInventory() {
        return inventory;
    }
}
