package dev.lasm.foodcraft.block.entity;

import dev.lasm.foodcraft.api.ItemHandlerProvider;
import dev.lasm.foodcraft.init.ModBlockEntityTypes;
import dev.lasm.foodcraft.init.ModRecipeTypes;
import dev.lasm.foodcraft.recipe.ChoppingRecipe;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.common.util.RecipeMatcher;
import net.neoforged.neoforge.items.ItemStackHandler;

public class ChoppingBoardBlockEntity extends BaseBlockEntity implements ItemHandlerProvider {
    public final ItemStackHandler inventory = new ItemStackHandler(3) {
        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        protected void onContentsChanged(int slot) {
            inventoryChanged();
        }
    };

    public ChoppingBoardBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntityTypes.CHOPPING_BOARD.get(), pos, blockState);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Inventory")) {
            loadInventoryFixedSize(inventory, tag.getCompound("Inventory"), registries);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("FoodCraftVersion", CURRENT_DATA_VERSION);
        tag.put("Inventory", inventory.serializeNBT(registries));
    }

    @Override
    public ItemStackHandler getInventory() {
        return inventory;
    }

    public boolean hasItems() {
        for (int i = 0; i < inventory.getSlots(); i++) {
            if (!inventory.getStackInSlot(i).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    public boolean addItem(ItemStack held, boolean creative) {
        if (held.isEmpty()) {
            return false;
        }
        for (int i = 0; i < inventory.getSlots(); i++) {
            if (inventory.getStackInSlot(i).isEmpty()) {
                ItemStack single = held.copyWithCount(1);
                inventory.setStackInSlot(i, single);
                if (!creative) {
                    held.shrink(1);
                }
                return true;
            }
        }
        return false;
    }

    public ItemStack removeLastItem() {
        for (int i = inventory.getSlots() - 1; i >= 0; i--) {
            if (!inventory.getStackInSlot(i).isEmpty()) {
                return inventory.extractItem(i, 1, false);
            }
        }
        return ItemStack.EMPTY;
    }

    public boolean tryChop(ServerLevel level, Player player, ItemStack knife) {
        List<ItemStack> boardItems = new ArrayList<>();
        for (int i = 0; i < inventory.getSlots(); i++) {
            ItemStack s = inventory.getStackInSlot(i);
            if (!s.isEmpty()) {
                boardItems.add(s);
            }
        }
        if (boardItems.isEmpty()) {
            return false;
        }

        for (RecipeHolder<ChoppingRecipe> holder : level.getRecipeManager().getAllRecipesFor(ModRecipeTypes.CHOPPING.get())) {
            ChoppingRecipe recipe = holder.value();
            List<Ingredient> required = new ArrayList<>();
            for (Ingredient ing : recipe.getIngredients()) {
                if (!ing.isEmpty()) {
                    required.add(ing);
                }
            }
            if (!required.isEmpty() && required.size() == boardItems.size() && RecipeMatcher.findMatches(boardItems, required) != null) {
                ItemStack particleSample = boardItems.get(0).copy();
                ItemStack result = recipe.getResultItem(level.registryAccess()).copy();

                for (int i = 0; i < inventory.getSlots(); i++) {
                    inventory.setStackInSlot(i, ItemStack.EMPTY);
                }

                if (!player.getAbilities().instabuild && knife.isDamageableItem()) {
                    knife.hurtAndBreak(1, level, player, item -> {});
                }

                Direction facing = getBlockState().hasProperty(BlockStateProperties.HORIZONTAL_FACING)
                    ? getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING)
                    : Direction.NORTH;
                double vx = facing.getStepX() * 0.05 + (level.random.nextDouble() - 0.5) * 0.04;
                double vz = facing.getStepZ() * 0.05 + (level.random.nextDouble() - 0.5) * 0.04;
                ItemEntity drop = new ItemEntity(
                    level,
                    worldPosition.getX() + 0.5,
                    worldPosition.getY() + 0.22,
                    worldPosition.getZ() + 0.5,
                    result,
                    vx, 0.16, vz
                );
                drop.setDefaultPickUpDelay();
                level.addFreshEntity(drop);

                level.playSound(null, worldPosition, SoundEvents.WOOD_BREAK, SoundSource.BLOCKS, 0.8F, 1.35F);
                level.sendParticles(
                    new ItemParticleOption(ParticleTypes.ITEM, particleSample),
                    worldPosition.getX() + 0.5, worldPosition.getY() + 0.15, worldPosition.getZ() + 0.5,
                    10, 0.18, 0.08, 0.18, 0.05
                );
                return true;
            }
        }
        return false;
    }
}
