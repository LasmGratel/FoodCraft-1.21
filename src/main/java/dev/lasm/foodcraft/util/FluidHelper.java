package dev.lasm.foodcraft.util;

import dev.lasm.foodcraft.init.ModFluids;
import dev.lasm.foodcraft.init.ModTags;
import java.util.function.IntConsumer;
import net.darkhax.bookshelf.common.api.data.codecs.map.MapCodecHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities.FluidHandler;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.InvWrapper;

public class FluidHelper {
    public static final MapCodecHelper<FluidStack> FLUID_STACK = new MapCodecHelper<>(FluidStack.CODEC);

    /**
     * Handle fluid slot per tick
     */
    public static void handleFluidSlot(IItemHandlerModifiable itemHandler, int slot, IFluidHandler fluidTank) {
        var item = itemHandler.getStackInSlot(slot);
        if (item.getCapability(FluidHandler.ITEM) != null) {
            var fluidActionResult = FluidUtil.tryEmptyContainerAndStow(item, fluidTank, itemHandler, Integer.MAX_VALUE, null, true);

            if (fluidActionResult.isSuccess()) {
                itemHandler.setStackInSlot(slot, fluidActionResult.getResult());
            }
        } else if (item.is(ModTags.COOKING_OIL)) {
            if (fillIfWhole(fluidTank, new FluidStack(ModFluids.COOKING_OIL.get(), 1000))) {
                itemHandler.extractItem(slot, 1, false);
            }
        } else if (item.is(ModTags.WATER)) {
            ItemStack remainder = item.getCraftingRemainingItem();
            if ((remainder.isEmpty() || item.getCount() == 1)
                && fillIfWhole(fluidTank, new FluidStack(Fluids.WATER, 1000))) {
                itemHandler.extractItem(slot, 1, false);
                if (!remainder.isEmpty()) {
                    itemHandler.setStackInSlot(slot, remainder);
                }
            }
        } else if (item.is(ModTags.MILK)) {
            ItemStack remainder = item.getCraftingRemainingItem();
            if ((remainder.isEmpty() || item.getCount() == 1)
                && fillIfWhole(fluidTank, new FluidStack(NeoForgeMod.MILK.get(), 1000))) {
                itemHandler.extractItem(slot, 1, false);
                if (!remainder.isEmpty()) {
                    itemHandler.setStackInSlot(slot, remainder);
                }
            }
        }
    }

    public static boolean fillIfWhole(IFluidHandler fluidTank, FluidStack fluidStack) {
        if (fluidTank.fill(fluidStack, FluidAction.SIMULATE) == fluidStack.getAmount()) {
            fluidTank.fill(fluidStack, FluidAction.EXECUTE);
            return true;
        } else {
            return false;
        }
    }

    public static boolean interactWithFluidTank(
        Level level,
        BlockPos pos,
        Player player,
        InteractionHand hand,
        ItemStack stack,
        IFluidHandler tank,
        boolean allowShiftBucketClear
    ) {
        if (allowShiftBucketClear && player.isShiftKeyDown() && stack.is(Items.BUCKET) && !tank.getFluidInTank(0).isEmpty()) {
            if (tank.getFluidInTank(0).getAmount() >= 1000) {
                if (FluidUtil.interactWithFluidHandler(player, hand, tank)) {
                    level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 0.8F, 1.0F);
                    return true;
                }
            }
            tank.drain(tank.getFluidInTank(0).getAmount(), FluidAction.EXECUTE);
            level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 0.8F, 1.0F);
            return true;
        }

        if (stack.is(ModTags.COOKING_OIL)) {
            if (fillIfWhole(tank, new FluidStack(ModFluids.COOKING_OIL.get(), 1000))) {
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.8F, 1.0F);
                return true;
            }
            return false;
        }

        if (stack.is(ModTags.WATER)) {
            if (fillIfWhole(tank, new FluidStack(Fluids.WATER, 1000))) {
                consumeFilledContainer(player, hand, stack);
                level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.8F, 1.0F);
                return true;
            }
            return false;
        }

        if (stack.is(ModTags.MILK)) {
            if (fillIfWhole(tank, new FluidStack(NeoForgeMod.MILK.get(), 1000))) {
                consumeFilledContainer(player, hand, stack);
                level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.8F, 1.0F);
                return true;
            }
            return false;
        }

        if (stack.is(Items.POTION) && stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).is(Potions.WATER)) {
            if (fillIfWhole(tank, new FluidStack(Fluids.WATER, 1000))) {
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                    ItemStack bottle = new ItemStack(Items.GLASS_BOTTLE);
                    if (stack.isEmpty()) {
                        player.setItemInHand(hand, bottle);
                    } else if (!player.getInventory().add(bottle)) {
                        player.drop(bottle, false);
                    }
                }
                level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.8F, 1.0F);
                return true;
            }
            return false;
        }

        if (stack.getCapability(FluidHandler.ITEM) != null && FluidUtil.getFluidContained(stack).isPresent()) {
            var res = FluidUtil.tryEmptyContainerAndStow(stack, tank, new InvWrapper(player.getInventory()), Integer.MAX_VALUE, player, true);
            if (res.isSuccess()) {
                if (!player.getAbilities().instabuild) {
                    player.setItemInHand(hand, res.getResult());
                }
                level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.8F, 1.0F);
                return true;
            }
        }

        return false;
    }

    public static boolean insertFuelOrConsumeBucket(
        Level level,
        BlockPos pos,
        Player player,
        InteractionHand hand,
        ItemStack stack,
        ItemStackHandler inv,
        int fuelSlot,
        IntConsumer addBurnTime,
        boolean shiftBulk
    ) {
        int burn = stack.getBurnTime(RecipeType.SMELTING);
        if (burn <= 0) {
            return false;
        }

        if (stack.hasCraftingRemainingItem()) {
            addBurnTime.accept(burn);
            if (!player.getAbilities().instabuild) {
                ItemStack remainder = stack.getCraftingRemainingItem();
                stack.shrink(1);
                if (stack.isEmpty()) {
                    player.setItemInHand(hand, remainder);
                } else if (!player.getInventory().add(remainder)) {
                    player.drop(remainder, false);
                }
            }
            level.playSound(null, pos, SoundEvents.BUCKET_EMPTY_LAVA, SoundSource.BLOCKS, 0.8F, 1.0F);
            return true;
        }

        int count = shiftBulk ? stack.getCount() : 1;
        ItemStack toInsert = stack.copyWithCount(count);
        ItemStack leftover = inv.insertItem(fuelSlot, toInsert, false);
        int inserted = count - leftover.getCount();
        if (inserted > 0) {
            if (!player.getAbilities().instabuild) {
                stack.shrink(inserted);
            }
            level.playSound(null, pos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.7F, 0.9F);
            return true;
        }
        return false;
    }

    private static void consumeFilledContainer(Player player, InteractionHand hand, ItemStack stack) {
        if (player.getAbilities().instabuild) {
            return;
        }
        ItemStack remainder = stack.getCraftingRemainingItem();
        stack.shrink(1);
        if (remainder.isEmpty()) {
            return;
        }
        if (stack.isEmpty()) {
            player.setItemInHand(hand, remainder);
        } else if (!player.getInventory().add(remainder)) {
            player.drop(remainder, false);
        }
    }

    public static void giveOrDropItem(Player player, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }
}
