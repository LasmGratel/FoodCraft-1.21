package dev.lasm.foodcraft.block.entity;

import dev.lasm.foodcraft.api.HeatableBlockEntity;
import dev.lasm.foodcraft.api.ItemHandlerProvider;
import dev.lasm.foodcraft.init.ModBlockEntityTypes;
import dev.lasm.foodcraft.init.ModItems;
import dev.lasm.foodcraft.init.ModRecipeTypes;
import dev.lasm.foodcraft.recipe.PanRecipe;
import dev.lasm.foodcraft.util.FluidHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.util.Lazy;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.RangedWrapper;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;
import org.jetbrains.annotations.Nullable;

public class PanBlockEntity extends BaseBlockEntity implements HeatableBlockEntity, ItemHandlerProvider {
    public static final int MAX_OIL_CHARGES = 8;
    public static final int OIL_PER_BOTTLE = 4;

    // Slot 0: raw ingredient (1), Slot 1: cooked / overcooked output (1)
    public ItemStackHandler inventory;
    public int oilCharges = 0;
    public int cookingTime = 0;

    @Nullable
    private RecipeHolder<PanRecipe> lastRecipe = null;
    @Nullable
    private ResourceLocation pendingRecipeId = null;

    private final RecipeManager.CachedCheck<RecipeWrapper, PanRecipe> quickCheck;

    public int minCookingTime;
    public int maxCookingTime;
    public int maxTime;
    public int proficiency;

    public ItemStack cookingDisplay = ItemStack.EMPTY;
    public int flipAnimTicks = 0;

    public boolean cooked;
    public boolean overcooked;

    public PanBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntityTypes.PAN.get(), pos, blockState);
        this.inventory = new ItemStackHandler(2) {
            @Override
            public int getSlotLimit(int slot) {
                return 1;
            }

            @Override
            protected void onContentsChanged(int slot) {
                if (slot == 1 && getStackInSlot(slot).isEmpty() && (cooked || overcooked)) {
                    reset();
                }
                inventoryChanged();
            }
        };
        this.quickCheck = RecipeManager.createCheck(ModRecipeTypes.PAN.get());
    }

    @Nullable
    public RecipeHolder<PanRecipe> getActiveRecipe() {
        return lastRecipe;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, Provider registries) {
        super.loadAdditional(tag, registries);
        oilCharges = tag.getInt("OilCharges");
        if (tag.contains("Inventory")) {
            int version = tag.getInt("FoodCraftVersion");
            if (version >= CURRENT_DATA_VERSION) {
                loadInventoryFixedSize(inventory, tag.getCompound("Inventory"), registries);
            } else {
                ItemStackHandler old = readRawInventory(tag.getCompound("Inventory"), registries);
                for (int i = 0; i < inventory.getSlots(); i++) {
                    inventory.setStackInSlot(i, ItemStack.EMPTY);
                }
                if (old.getSlots() > 0 && !old.getStackInSlot(0).isEmpty()) {
                    oilCharges = Math.min(MAX_OIL_CHARGES, oilCharges + old.getStackInSlot(0).getCount() * OIL_PER_BOTTLE);
                }
                if (old.getSlots() > 1 && !old.getStackInSlot(1).isEmpty()) {
                    inventory.setStackInSlot(0, old.getStackInSlot(1).copyWithCount(1));
                }
                ItemStack oldOut = old.getSlots() > 2 && !old.getStackInSlot(2).isEmpty()
                    ? old.getStackInSlot(2)
                    : (old.getSlots() > 3 ? old.getStackInSlot(3) : ItemStack.EMPTY);
                if (!oldOut.isEmpty()) {
                    inventory.setStackInSlot(1, oldOut.copyWithCount(1));
                }
            }
        }
        cookingTime = tag.getInt("CookingTime");
        minCookingTime = tag.getInt("MinCookingTime");
        maxCookingTime = tag.getInt("MaxCookingTime");
        maxTime = tag.getInt("MaxTime");
        cooked = tag.getBoolean("Cooked");
        overcooked = tag.getBoolean("Overcooked");
        flipAnimTicks = tag.getInt("FlipAnimTicks");
        if (tag.contains("CookingDisplay")) {
            cookingDisplay = ItemStack.parseOptional(registries, tag.getCompound("CookingDisplay"));
        } else {
            cookingDisplay = ItemStack.EMPTY;
        }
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
        tag.put("Inventory", inventory.serializeNBT(registries));
        tag.putInt("OilCharges", oilCharges);
        tag.putInt("CookingTime", cookingTime);
        tag.putInt("MinCookingTime", minCookingTime);
        tag.putInt("MaxCookingTime", maxCookingTime);
        tag.putInt("MaxTime", maxTime);
        tag.putBoolean("Cooked", cooked);
        tag.putBoolean("Overcooked", overcooked);
        tag.putInt("FlipAnimTicks", flipAnimTicks);
        if (!cookingDisplay.isEmpty()) {
            tag.put("CookingDisplay", cookingDisplay.save(registries));
        }
        if (lastRecipe != null) {
            tag.putString("LastRecipe", lastRecipe.id().toString());
        } else if (pendingRecipeId != null) {
            tag.putString("LastRecipe", pendingRecipeId.toString());
        }
    }

    private final Lazy<RecipeWrapper> recipeWrapperLazy = Lazy.of(() -> new RecipeWrapper(new RangedWrapper(inventory, 0, 1)));

    @SuppressWarnings("unchecked")
    private void resolvePendingRecipe(Level level) {
        if (lastRecipe == null && pendingRecipeId != null && level instanceof ServerLevel serverLevel) {
            lastRecipe = (RecipeHolder<PanRecipe>) serverLevel.getRecipeManager().byKey(pendingRecipeId).orElse(null);
            pendingRecipeId = null;
        }
    }

    public boolean isValidIngredient(Level level, ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return quickCheck.getRecipeFor(new RecipeWrapper(new ItemStackHandler(1) {{
            setStackInSlot(0, stack.copyWithCount(1));
        }}), level).isPresent();
    }

    @Override
    public boolean needsHeat(Level level, BlockPos pos) {
        if (lastRecipe != null && !overcooked) {
            return true;
        }
        return lastRecipe == null
            && oilCharges > 0
            && inventory.getStackInSlot(1).isEmpty()
            && quickCheck.getRecipeFor(recipeWrapperLazy.get(), level).isPresent();
    }

    public static void clientTick(Level level, BlockPos blockPos, BlockState blockState, PanBlockEntity blockEntity) {
        if (blockEntity.flipAnimTicks > 0) {
            blockEntity.flipAnimTicks--;
        }
    }

    public static void serverTick(Level level, BlockPos blockPos, BlockState blockState, PanBlockEntity blockEntity) {
        blockEntity.resolvePendingRecipe(level);

        if (blockEntity.flipAnimTicks > 0) {
            blockEntity.flipAnimTicks--;
            blockEntity.setChanged();
        }

        if (blockEntity.lastRecipe != null) {
            if (blockEntity.overcooked) {
                detectLit(level, blockPos, blockState, false);
                return;
            }

            if (blockEntity.cookingTime >= blockEntity.minCookingTime) {
                if (blockEntity.cookingTime >= blockEntity.maxCookingTime) {
                    if (!blockEntity.overcooked) {
                        blockEntity.cooked = false;
                        blockEntity.overcooked = true;
                        blockEntity.cookingDisplay = ItemStack.EMPTY;
                        blockEntity.inventory.setStackInSlot(1, new ItemStack(ModItems.OVERCOOKED_FOOD.get()));
                        level.playSound(null, blockPos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1.0f, 1.0f);
                        detectLit(level, blockPos, blockState, false);
                        blockEntity.inventoryChanged();
                        return;
                    }
                } else {
                    if (!blockEntity.cooked) {
                        blockEntity.cooked = true;
                        blockEntity.cookingDisplay = ItemStack.EMPTY;
                        blockEntity.inventory.setStackInSlot(1, blockEntity.lastRecipe.value().getResultItem(level.registryAccess()).copy());
                        level.playSound(null, blockPos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 1.0f, 1.0f);
                        blockEntity.inventoryChanged();
                    } else if (blockEntity.cookingTime >= blockEntity.minCookingTime + Math.max(1, (blockEntity.maxCookingTime - blockEntity.minCookingTime) * 3 / 4)) {
                        if (level instanceof ServerLevel serverLevel && level.getGameTime() % 10 == 0) {
                            serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, blockPos.getX() + 0.5, blockPos.getY() + 0.35, blockPos.getZ() + 0.5, 2, 0.15, 0.05, 0.15, 0.02);
                            serverLevel.playSound(null, blockPos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.25f, 1.4f);
                        }
                    }
                }
            }

            boolean heated = blockEntity.isHeated(level, blockPos);
            detectLit(level, blockPos, blockState, heated);
            if (heated) {
                blockEntity.cookingTime += blockEntity.proficiency + 1;
                blockEntity.setChanged();
            }
            return;
        }

        if (blockEntity.inventory.getStackInSlot(1).isEmpty() && blockEntity.oilCharges > 0 && blockEntity.isHeated(level, blockPos)) {
            var recipe = blockEntity.quickCheck.getRecipeFor(blockEntity.recipeWrapperLazy.get(), level).orElse(null);
            if (recipe != null) {
                blockEntity.oilCharges--;
                blockEntity.cookingDisplay = blockEntity.inventory.getStackInSlot(0).copyWithCount(1);
                blockEntity.toCraft(recipe);
                detectLit(level, blockPos, blockState, true);
                blockEntity.inventoryChanged();
                return;
            }
        }
        detectLit(level, blockPos, blockState, false);
    }

    public void reset() {
        lastRecipe = null;
        pendingRecipeId = null;
        cookingTime = 0;
        minCookingTime = 0;
        maxCookingTime = 0;
        maxTime = 0;
        cooked = false;
        overcooked = false;
        cookingDisplay = ItemStack.EMPTY;
        flipAnimTicks = 0;
    }

    public void toCraft(RecipeHolder<PanRecipe> recipe) {
        lastRecipe = recipe;
        pendingRecipeId = null;
        cookingTime = 0;
        minCookingTime = recipe.value().getMinTime();
        maxCookingTime = recipe.value().getMaxTime();
        maxTime = recipe.value().getMaxTime() + 50;
        cooked = false;
        overcooked = false;

        inventory.extractItem(0, 1, false);
        setChanged();
    }

    public void interactWithSpatula(Level level, BlockPos pos, BlockState state, Player player) {
        if (!inventory.getStackInSlot(1).isEmpty()) {
            ItemStack out = inventory.extractItem(1, 64, false);
            FluidHelper.giveOrDropItem(player, out);
            reset();
            detectLit(level, pos, state, false);
            inventoryChanged();
            level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.8f, 1.0f);
            player.displayClientMessage(Component.translatable("message.foodcraft.spatula_scooped").withStyle(ChatFormatting.GREEN), true);
            return;
        }
        if (lastRecipe == null) {
            player.displayClientMessage(Component.translatable("message.foodcraft.spatula_idle").withStyle(ChatFormatting.GRAY), true);
            return;
        }
        if (overcooked) {
            player.displayClientMessage(Component.translatable("message.foodcraft.cooking_burnt").withStyle(ChatFormatting.RED), true);
            return;
        }
        flipAnimTicks = 8;
        if (cookingTime >= minCookingTime) {
            cookingTime = minCookingTime;
            inventoryChanged();
            level.playSound(null, pos, SoundEvents.WOOD_HIT, SoundSource.BLOCKS, 0.6f, 1.2f);
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, pos.getX() + 0.5, pos.getY() + 0.35, pos.getZ() + 0.5, 4, 0.12, 0.08, 0.12, 0.02);
            }
            player.displayClientMessage(Component.translatable("message.foodcraft.cooking_ready").withStyle(ChatFormatting.GOLD), true);
        } else {
            if (isHeated(level, pos)) {
                cookingTime = Math.min(Math.max(0, minCookingTime - 1), cookingTime + 15);
            }
            inventoryChanged();
            level.playSound(null, pos, SoundEvents.WOOD_HIT, SoundSource.BLOCKS, 0.5f, 1.1f);
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, pos.getX() + 0.5, pos.getY() + 0.35, pos.getZ() + 0.5, 3, 0.12, 0.08, 0.12, 0.02);
            }
            int pct = Math.min(99, Math.round(cookingTime * 100.0f / Math.max(1, minCookingTime)));
            player.displayClientMessage(Component.translatable("message.foodcraft.cooking_progress", pct).withStyle(ChatFormatting.YELLOW), true);
        }
    }

    @Override
    public ItemStackHandler getInventory() {
        return inventory;
    }
}
