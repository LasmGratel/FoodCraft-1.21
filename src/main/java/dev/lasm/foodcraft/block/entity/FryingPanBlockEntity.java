package dev.lasm.foodcraft.block.entity;

import dev.lasm.foodcraft.api.FluidAttachedRecipeInput;
import dev.lasm.foodcraft.api.FluidRecipeWrapper;
import dev.lasm.foodcraft.api.ItemHandlerProvider;
import dev.lasm.foodcraft.block.BaseMachineBlock;
import dev.lasm.foodcraft.init.ModBlockEntityTypes;
import dev.lasm.foodcraft.init.ModFluids;
import dev.lasm.foodcraft.init.ModRecipeTypes;
import dev.lasm.foodcraft.network.SyncFluidTank;
import dev.lasm.foodcraft.recipe.FryingRecipe;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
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
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.RangedWrapper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class FryingPanBlockEntity extends BaseBlockEntity implements ItemHandlerProvider {
    public static final int WORK_TIME = 200;
    public static final int SLOT_COUNT = 4;
    public static final int OIL_PER_FRY = 250;

    // Slot 0: fuel, Slots 1..4: up to 4 fryable items
    public ItemStackHandler inventory;
    public SyncFluidTank fluidTank;

    public final int[] cookingTime = new int[SLOT_COUNT];
    public int burnTime = 0;
    public int maxBurnTime = 0;

    private final List<ItemStack> legacyRecovery = new ArrayList<>();
    @Nullable
    private ResourceLocation pendingLegacyRecipeId;

    private final CachedCheck<FluidAttachedRecipeInput, FryingRecipe> quickCheck;

    public FryingPanBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntityTypes.FRYING_PAN.get(), pos, blockState);
        this.inventory = new ItemStackHandler(1 + SLOT_COUNT) {
            @Override
            public int getSlotLimit(int slot) {
                return slot >= 1 ? 1 : super.getSlotLimit(slot);
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return switch (slot) {
                    case 0 -> stack.getBurnTime(RecipeType.SMELTING) > 0;
                    default -> true;
                };
            }

            @Override
            protected void onContentsChanged(int slot) {
                if (slot >= 1 && slot <= SLOT_COUNT && getStackInSlot(slot).isEmpty()) {
                    cookingTime[slot - 1] = 0;
                }
                inventoryChanged();
            }
        };

        this.fluidTank = new SyncFluidTank(4000);
        fluidTank.setValidator(fluidStack -> fluidStack.getFluid().isSame(ModFluids.COOKING_OIL.get()));
        fluidTank.setOnContentsChanged(this::inventoryChanged);
        this.quickCheck = RecipeManager.createCheck(ModRecipeTypes.FRYING.get());
    }

    @SuppressWarnings("unchecked")
    private void releaseLegacyRecovery(Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        if (pendingLegacyRecipeId != null) {
            RecipeHolder<FryingRecipe> recipe = (RecipeHolder<FryingRecipe>) serverLevel.getRecipeManager()
                .byKey(pendingLegacyRecipeId)
                .orElse(null);
            if (recipe != null) {
                legacyRecovery.add(recipe.value().getResultItem(level.registryAccess()).copy());
                pendingLegacyRecipeId = null;
                setChanged();
            }
        }
        for (int i = legacyRecovery.size() - 1; i >= 0; i--) {
            ItemStack stack = legacyRecovery.get(i);
            ItemEntity drop = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, stack.copy());
            drop.setDefaultPickUpDelay();
            if (level.addFreshEntity(drop)) {
                legacyRecovery.remove(i);
                setChanged();
            }
        }
    }

    @SuppressWarnings("unchecked")
    public List<ItemStack> drainLegacyRecovery(Level level) {
        if (pendingLegacyRecipeId != null && level instanceof ServerLevel serverLevel) {
            RecipeHolder<FryingRecipe> recipe = (RecipeHolder<FryingRecipe>) serverLevel.getRecipeManager()
                .byKey(pendingLegacyRecipeId)
                .orElse(null);
            if (recipe != null) {
                legacyRecovery.add(recipe.value().getResultItem(level.registryAccess()).copy());
                pendingLegacyRecipeId = null;
            }
        }
        List<ItemStack> recovered = new ArrayList<>(legacyRecovery);
        legacyRecovery.clear();
        return recovered;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, Provider registries) {
        super.loadAdditional(tag, registries);
        fluidTank.readFromNBT(registries, tag);
        legacyRecovery.clear();
        if (tag.contains("LegacyRecovery", Tag.TAG_LIST)) {
            ListTag recovery = tag.getList("LegacyRecovery", Tag.TAG_COMPOUND);
            for (int i = 0; i < recovery.size(); i++) {
                ItemStack stack = ItemStack.parseOptional(registries, recovery.getCompound(i));
                if (!stack.isEmpty()) {
                    legacyRecovery.add(stack);
                }
            }
        }
        pendingLegacyRecipeId = ResourceLocation.tryParse(tag.getString("LegacyRecipe"));
        if (tag.contains("Inventory")) {
            int version = tag.getInt("FoodCraftVersion");
            if (version >= CURRENT_DATA_VERSION) {
                loadInventoryFixedSize(inventory, tag.getCompound("Inventory"), registries);
            } else {
                ItemStackHandler old = readRawInventory(tag.getCompound("Inventory"), registries);
                for (int i = 0; i < inventory.getSlots(); i++) {
                    inventory.setStackInSlot(i, ItemStack.EMPTY);
                }
                if (old.getSlots() > 1) {
                    inventory.setStackInSlot(0, old.getStackInSlot(1));
                }
                if (old.getSlots() > 2 && !old.getStackInSlot(2).isEmpty()) {
                    ItemStack oldIn = old.getStackInSlot(2);
                    int count = Math.min(SLOT_COUNT, oldIn.getCount());
                    for (int i = 0; i < count; i++) {
                        inventory.setStackInSlot(1 + i, oldIn.copyWithCount(1));
                    }
                    if (oldIn.getCount() > count) {
                        legacyRecovery.add(oldIn.copyWithCount(oldIn.getCount() - count));
                    }
                }
                if (old.getSlots() > 3 && !old.getStackInSlot(3).isEmpty()) {
                    legacyRecovery.add(old.getStackInSlot(3).copy());
                }
                pendingLegacyRecipeId = ResourceLocation.tryParse(tag.getString("LastRecipe"));
                if (pendingLegacyRecipeId != null) {
                    for (int i = 0; i < SLOT_COUNT; i++) {
                        cookingTime[i] = 0;
                    }
                }
            }
        }
        int[] times = tag.getIntArray("CookingTimes");
        for (int i = 0; i < SLOT_COUNT; i++) {
            cookingTime[i] = i < times.length ? times[i] : 0;
        }
        burnTime = tag.getInt("BurnTime");
        maxBurnTime = tag.getInt("MaxBurnTime");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("FoodCraftVersion", CURRENT_DATA_VERSION);
        fluidTank.writeToNBT(registries, tag);
        tag.put("Inventory", inventory.serializeNBT(registries));
        tag.putIntArray("CookingTimes", cookingTime);
        tag.putInt("BurnTime", burnTime);
        tag.putInt("MaxBurnTime", maxBurnTime);
        ListTag recovery = new ListTag();
        for (ItemStack stack : legacyRecovery) {
            if (!stack.isEmpty()) {
                recovery.add(stack.save(registries));
            }
        }
        tag.put("LegacyRecovery", recovery);
        if (pendingLegacyRecipeId != null) {
            tag.putString("LegacyRecipe", pendingLegacyRecipeId.toString());
        }
    }

    private FluidAttachedRecipeInput singleSlotInput(int slotIndex) {
        return new FluidRecipeWrapper(new RangedWrapper(inventory, slotIndex, slotIndex + 1), fluidTank);
    }

    public boolean isFryableItem(Level level, ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        for (RecipeHolder<FryingRecipe> holder : level.getRecipeManager().getAllRecipesFor(ModRecipeTypes.FRYING.get())) {
            if (!holder.value().getIngredients().isEmpty() && holder.value().getIngredients().get(0).test(stack)) {
                return true;
            }
        }
        return false;
    }

    public static void tick(Level level, BlockPos blockPos, BlockState blockState, @NotNull FryingPanBlockEntity blockEntity) {
        blockEntity.releaseLegacyRecovery(level, blockPos);
        @SuppressWarnings("unchecked")
        RecipeHolder<FryingRecipe>[] matched = new RecipeHolder[SLOT_COUNT];
        boolean anyCanFry = false;

        for (int i = 0; i < SLOT_COUNT; i++) {
            ItemStack item = blockEntity.inventory.getStackInSlot(i + 1);
            if (!item.isEmpty()) {
                RecipeHolder<FryingRecipe> recipe = blockEntity.quickCheck.getRecipeFor(blockEntity.singleSlotInput(i + 1), level).orElse(null);
                matched[i] = recipe;
                if (recipe != null) {
                    anyCanFry = true;
                }
            } else {
                blockEntity.cookingTime[i] = 0;
            }
        }

        if (!anyCanFry) {
            detectLit(level, blockPos, blockState, false);
            return;
        }

        boolean heated = false;
        if (blockEntity.burnTime > 0) {
            blockEntity.burnTime--;
            heated = true;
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
                heated = true;
                blockEntity.inventoryChanged();
            }
        }

        detectLit(level, blockPos, blockState, heated);
        if (!heated) {
            return;
        }

        boolean changed = false;
        Direction facing = blockState.hasProperty(BaseMachineBlock.FACING)
            ? blockState.getValue(BaseMachineBlock.FACING)
            : Direction.NORTH;

        for (int i = 0; i < SLOT_COUNT; i++) {
            RecipeHolder<FryingRecipe> recipe = matched[i];
            if (recipe == null) {
                continue;
            }

            FluidStack oilCost = recipe.value().getFluidInput();
            if (blockEntity.fluidTank.getFluidAmount() < oilCost.getAmount()) {
                continue;
            }

            blockEntity.cookingTime[i]++;
            changed = true;

            if (level instanceof ServerLevel serverLevel && blockEntity.cookingTime[i] % 10 == 0) {
                double[] worldOffset = slotWorldOffset(i, facing);
                serverLevel.sendParticles(
                    ParticleTypes.SMOKE,
                    blockPos.getX() + worldOffset[0],
                    blockPos.getY() + 0.94,
                    blockPos.getZ() + worldOffset[1],
                    1, 0.04, 0.02, 0.04, 0.01
                );
            }

            if (blockEntity.cookingTime[i] >= WORK_TIME) {
                blockEntity.fluidTank.drain(oilCost, FluidAction.EXECUTE);
                blockEntity.inventory.extractItem(i + 1, 1, false);
                blockEntity.cookingTime[i] = 0;

                ItemStack result = recipe.value().getResultItem(level.registryAccess()).copy();
                double[] worldOffset = slotWorldOffset(i, facing);
                ItemEntity drop = new ItemEntity(
                    level,
                    blockPos.getX() + worldOffset[0],
                    blockPos.getY() + 0.98,
                    blockPos.getZ() + worldOffset[1],
                    result,
                    (level.random.nextDouble() - 0.5) * 0.04,
                    0.22,
                    (level.random.nextDouble() - 0.5) * 0.04
                );
                drop.setDefaultPickUpDelay();
                level.addFreshEntity(drop);

                level.playSound(null, blockPos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.6F, 1.15F);
                level.playSound(null, blockPos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.25F, 1.6F);
                blockEntity.inventoryChanged();
            }
        }

        if (changed) {
            blockEntity.setChanged();
        }
    }

    public static double[] slotWorldOffset(int slotIndex, Direction facing) {
        double lx = (slotIndex % 2 == 0) ? 4.8 / 16.0 : 11.2 / 16.0;
        double lz = (slotIndex < 2) ? 4.4 / 16.0 : 10.2 / 16.0;
        double dx = lx - 0.5;
        double dz = lz - 0.5;
        return switch (facing) {
            case EAST -> new double[]{0.5 - dz, 0.5 + dx};
            case SOUTH -> new double[]{0.5 - dx, 0.5 - dz};
            case WEST -> new double[]{0.5 + dz, 0.5 - dx};
            default -> new double[]{0.5 + dx, 0.5 + dz};
        };
    }

    @Override
    public ItemStackHandler getInventory() {
        return inventory;
    }
}
