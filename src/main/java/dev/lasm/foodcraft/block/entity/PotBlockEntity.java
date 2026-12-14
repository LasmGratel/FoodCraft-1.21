package dev.lasm.foodcraft.block.entity;

import dev.lasm.foodcraft.api.HeatableBlockEntity;
import dev.lasm.foodcraft.api.ItemHandlerProvider;
import dev.lasm.foodcraft.init.ModBlockEntityTypes;
import dev.lasm.foodcraft.init.ModItems;
import dev.lasm.foodcraft.init.ModRecipeTypes;
import dev.lasm.foodcraft.recipe.PotRecipe;
import dev.lasm.foodcraft.util.FluidHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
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

public class PotBlockEntity extends BaseBlockEntity implements HeatableBlockEntity, ItemHandlerProvider {

    // Slots 0..11: unified ingredient pool, Slot 12: cooked output, Slot 13: burnt output
    public ItemStackHandler inventory;
    public int cookingTime = 0;

    @Nullable
    private RecipeHolder<PotRecipe> lastRecipe = null;
    @Nullable
    private ResourceLocation pendingRecipeId = null;

    private final RecipeManager.CachedCheck<RecipeWrapper, PotRecipe> quickCheck;

    public int minCookingTime;
    public int maxCookingTime;
    public int maxTime;
    public int proficiency;

    public final NonNullList<ItemStack> cookingVisuals = NonNullList.create();
    public int stirAnimTicks = 0;

    public boolean cooked;
    public boolean overcooked;

    public PotBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntityTypes.POT.get(), pos, blockState);
        this.inventory = new ItemStackHandler(14) {
            @Override
            public int getSlotLimit(int slot) {
                return 1;
            }

            @Override
            protected void onContentsChanged(int slot) {
                if ((slot == 12 || slot == 13)
                    && getStackInSlot(12).isEmpty()
                    && getStackInSlot(13).isEmpty()
                    && (cooked || overcooked)) {
                    reset();
                }
                inventoryChanged();
            }
        };
        this.quickCheck = RecipeManager.createCheck(ModRecipeTypes.POT.get());
    }

    @Nullable
    public RecipeHolder<PotRecipe> getActiveRecipe() {
        return lastRecipe;
    }

    public int getIngredientCount() {
        int count = 0;
        for (int i = 0; i < 12; i++) {
            if (!inventory.getStackInSlot(i).isEmpty()) {
                count++;
            }
        }
        return count;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Inventory")) {
            loadInventoryFixedSize(inventory, tag.getCompound("Inventory"), registries);
        }
        cookingTime = tag.getInt("CookingTime");
        minCookingTime = tag.getInt("MinCookingTime");
        maxCookingTime = tag.getInt("MaxCookingTime");
        maxTime = tag.getInt("MaxTime");
        cooked = tag.getBoolean("Cooked");
        overcooked = tag.getBoolean("Overcooked");
        stirAnimTicks = tag.getInt("StirAnimTicks");

        cookingVisuals.clear();
        if (tag.contains("CookingVisuals", Tag.TAG_LIST)) {
            ListTag list = tag.getList("CookingVisuals", Tag.TAG_COMPOUND);
            for (int i = 0; i < list.size(); i++) {
                ItemStack stack = ItemStack.parseOptional(registries, list.getCompound(i));
                if (!stack.isEmpty()) {
                    cookingVisuals.add(stack);
                }
            }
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
        tag.putInt("CookingTime", cookingTime);
        tag.putInt("MinCookingTime", minCookingTime);
        tag.putInt("MaxCookingTime", maxCookingTime);
        tag.putInt("MaxTime", maxTime);
        tag.putBoolean("Cooked", cooked);
        tag.putBoolean("Overcooked", overcooked);
        tag.putInt("StirAnimTicks", stirAnimTicks);

        ListTag visualsList = new ListTag();
        for (ItemStack stack : cookingVisuals) {
            if (!stack.isEmpty()) {
                visualsList.add(stack.save(registries));
            }
        }
        tag.put("CookingVisuals", visualsList);

        if (lastRecipe != null) {
            tag.putString("LastRecipe", lastRecipe.id().toString());
        } else if (pendingRecipeId != null) {
            tag.putString("LastRecipe", pendingRecipeId.toString());
        }
    }

    private final Lazy<RecipeWrapper> recipeWrapperLazy = Lazy.of(() -> new RecipeWrapper(new RangedWrapper(inventory, 0, 12)));

    @SuppressWarnings("unchecked")
    private void resolvePendingRecipe(Level level) {
        if (lastRecipe == null && pendingRecipeId != null && level instanceof ServerLevel serverLevel) {
            lastRecipe = (RecipeHolder<PotRecipe>) serverLevel.getRecipeManager().byKey(pendingRecipeId).orElse(null);
            pendingRecipeId = null;
        }
    }

    @Override
    public boolean needsHeat(Level level, BlockPos pos) {
        return lastRecipe != null && !overcooked;
    }

    public static void clientTick(Level level, BlockPos blockPos, BlockState blockState, PotBlockEntity blockEntity) {
        if (blockEntity.stirAnimTicks > 0) {
            blockEntity.stirAnimTicks--;
        }
    }

    public static void serverTick(Level level, BlockPos blockPos, BlockState blockState, PotBlockEntity blockEntity) {
        blockEntity.resolvePendingRecipe(level);

        if (blockEntity.stirAnimTicks > 0) {
            blockEntity.stirAnimTicks--;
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
                        blockEntity.cookingVisuals.clear();
                        blockEntity.inventory.setStackInSlot(13, new ItemStack(ModItems.OVERCOOKED_FOOD.get()));
                        blockEntity.inventory.setStackInSlot(12, ItemStack.EMPTY);
                        level.playSound(null, blockPos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1.0f, 1.0f);
                        detectLit(level, blockPos, blockState, false);
                        blockEntity.inventoryChanged();
                        return;
                    }
                } else {
                    if (!blockEntity.cooked) {
                        blockEntity.cooked = true;
                        blockEntity.cookingVisuals.clear();
                        blockEntity.inventory.setStackInSlot(12, blockEntity.lastRecipe.value().getResultItem(level.registryAccess()).copy());
                        level.playSound(null, blockPos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 1.0f, 1.0f);
                        blockEntity.inventoryChanged();
                    } else if (blockEntity.cookingTime >= blockEntity.minCookingTime + Math.max(1, (blockEntity.maxCookingTime - blockEntity.minCookingTime) * 3 / 4)) {
                        if (level instanceof ServerLevel serverLevel && level.getGameTime() % 10 == 0) {
                            serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, blockPos.getX() + 0.5, blockPos.getY() + 0.55, blockPos.getZ() + 0.5, 2, 0.15, 0.05, 0.15, 0.02);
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
        cookingVisuals.clear();
        stirAnimTicks = 0;
    }

    public void toCraft(RecipeHolder<PotRecipe> recipe) {
        lastRecipe = recipe;
        pendingRecipeId = null;
        cookingTime = 0;
        minCookingTime = recipe.value().getMinTime();
        maxCookingTime = recipe.value().getMaxTime();
        maxTime = recipe.value().getMaxTime() + 50;
        cooked = false;
        overcooked = false;

        cookingVisuals.clear();
        for (int i = 0; i < 12; i++) {
            ItemStack s = inventory.getStackInSlot(i);
            if (!s.isEmpty()) {
                cookingVisuals.add(s.copyWithCount(1));
                inventory.extractItem(i, 1, false);
            }
        }
        setChanged();
    }

    public void interactWithSpatula(Level level, BlockPos pos, BlockState state, Player player) {
        if (!inventory.getStackInSlot(12).isEmpty() || !inventory.getStackInSlot(13).isEmpty()) {
            int slot = !inventory.getStackInSlot(12).isEmpty() ? 12 : 13;
            ItemStack out = inventory.extractItem(slot, 64, false);
            FluidHelper.giveOrDropItem(player, out);
            reset();
            detectLit(level, pos, state, false);
            inventoryChanged();
            level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.8f, 1.0f);
            player.displayClientMessage(Component.translatable("message.foodcraft.spatula_scooped").withStyle(ChatFormatting.GREEN), true);
            return;
        }

        if (lastRecipe == null) {
            RecipeHolder<PotRecipe> recipe = quickCheck.getRecipeFor(recipeWrapperLazy.get(), level).orElse(null);
            if (recipe == null) {
                player.displayClientMessage(Component.translatable("message.foodcraft.pot_no_recipe").withStyle(ChatFormatting.YELLOW), true);
                return;
            }
            if (!hasAvailableHeat(level, pos)) {
                player.displayClientMessage(Component.translatable("message.foodcraft.need_heat").withStyle(ChatFormatting.RED), true);
                return;
            }
            toCraft(recipe);
            stirAnimTicks = 10;
            detectLit(level, pos, state, true);
            inventoryChanged();
            level.playSound(null, pos, SoundEvents.WOOD_HIT, SoundSource.BLOCKS, 0.6f, 1.15f);
            level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.35f, 1.5f);
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 5, 0.16, 0.08, 0.16, 0.02);
            }
            player.displayClientMessage(Component.translatable("message.foodcraft.pot_started", recipe.value().getResultItem(level.registryAccess()).getHoverName()).withStyle(ChatFormatting.GREEN), true);
            return;
        }

        if (overcooked) {
            player.displayClientMessage(Component.translatable("message.foodcraft.cooking_burnt").withStyle(ChatFormatting.RED), true);
            return;
        }

        stirAnimTicks = 10;
        if (cookingTime >= minCookingTime) {
            cookingTime = minCookingTime;
            inventoryChanged();
            level.playSound(null, pos, SoundEvents.WOOD_HIT, SoundSource.BLOCKS, 0.6f, 1.2f);
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, pos.getX() + 0.5, pos.getY() + 0.55, pos.getZ() + 0.5, 4, 0.12, 0.08, 0.12, 0.02);
            }
            player.displayClientMessage(Component.translatable("message.foodcraft.cooking_ready").withStyle(ChatFormatting.GOLD), true);
        } else {
            if (isHeated(level, pos)) {
                cookingTime = Math.min(Math.max(0, minCookingTime - 1), cookingTime + 20);
            }
            inventoryChanged();
            level.playSound(null, pos, SoundEvents.WOOD_HIT, SoundSource.BLOCKS, 0.5f, 1.1f);
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, pos.getX() + 0.5, pos.getY() + 0.55, pos.getZ() + 0.5, 3, 0.12, 0.08, 0.12, 0.02);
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
