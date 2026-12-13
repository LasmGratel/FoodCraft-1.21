package dev.lasm.foodcraft.item;

import dev.lasm.foodcraft.block.FeastBlock;
import dev.lasm.foodcraft.init.ModDataComponents;
import dev.lasm.foodcraft.init.ModDataComponents.FeastEatingData;
import dev.lasm.foodcraft.init.ModItems;
import dev.lasm.foodcraft.init.ModTags;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class ChopsticksItem extends Item {
    public static final int NORMAL_USE_TICKS = 24;
    public static final int RICE_COMPANION_USE_TICKS = 52;
    private static final double MAX_INTERACT_DIST_SQR = 30.25; // 5.5 blocks

    public ChopsticksItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    public ItemInteractionResult startEatingFeast(
        Level level,
        BlockPos pos,
        BlockState state,
        FeastBlock feast,
        Player player,
        InteractionHand hand,
        ItemStack stack
    ) {
        int servings = state.getValue(feast.getServingsProperty());
        if (servings <= 0) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!player.canEat(feast.canAlwaysEat())) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.translatable("message.foodcraft.already_full").withStyle(ChatFormatting.YELLOW), true);
            }
            return ItemInteractionResult.FAIL;
        }
        InteractionHand otherHand = hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        boolean withStaple = feast.isRiceCompanion() && player.getItemInHand(otherHand).is(ModTags.STAPLE_FOODS);

        stack.set(ModDataComponents.FEAST_EATING.get(), new FeastEatingData(pos.immutable(), withStaple));
        player.startUsingItem(hand);
        return ItemInteractionResult.CONSUME;
    }

    @Override
    public @NotNull UseAnim getUseAnimation(@NotNull ItemStack stack) {
        return stack.has(ModDataComponents.FEAST_EATING.get()) ? UseAnim.EAT : UseAnim.NONE;
    }

    @Override
    public int getUseDuration(@NotNull ItemStack stack, @NotNull LivingEntity entity) {
        FeastEatingData data = stack.get(ModDataComponents.FEAST_EATING.get());
        if (data != null && data.withStaple()) {
            return RICE_COMPANION_USE_TICKS;
        }
        return NORMAL_USE_TICKS;
    }

    @Override
    public void onUseTick(@NotNull Level level, @NotNull LivingEntity livingEntity, @NotNull ItemStack stack, int remainingUseDuration) {
        FeastEatingData data = stack.get(ModDataComponents.FEAST_EATING.get());
        if (data == null || !(livingEntity instanceof Player player)) {
            stack.remove(ModDataComponents.FEAST_EATING.get());
            livingEntity.stopUsingItem();
            return;
        }

        BlockPos pos = data.pos();
        BlockState state = level.getBlockState(pos);
        if (pos.distToCenterSqr(player.position()) > MAX_INTERACT_DIST_SQR
            || !(state.getBlock() instanceof FeastBlock feast)
            || state.getValue(feast.getServingsProperty()) <= 0) {
            stack.remove(ModDataComponents.FEAST_EATING.get());
            player.stopUsingItem();
            return;
        }

        InteractionHand activeHand = player.getUsedItemHand();
        InteractionHand otherHand = activeHand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        if (data.withStaple() && !player.getItemInHand(otherHand).is(ModTags.STAPLE_FOODS)) {
            stack.remove(ModDataComponents.FEAST_EATING.get());
            player.stopUsingItem();
            return;
        }

        int totalTicks = getUseDuration(stack, livingEntity);
        int elapsed = totalTicks - remainingUseDuration;
        if (elapsed > 0 && elapsed % 4 == 0) {
            if (level.isClientSide) {
                ItemStack dishIcon = feast.getDisplayItemStack();
                for (int i = 0; i < 3; i++) {
                    double dx = (level.random.nextDouble() - 0.5) * 0.15;
                    double dy = level.random.nextDouble() * 0.1 + 0.05;
                    double dz = (level.random.nextDouble() - 0.5) * 0.15;
                    level.addParticle(
                        new ItemParticleOption(ParticleTypes.ITEM, dishIcon),
                        player.getX() + player.getLookAngle().x * 0.4,
                        player.getEyeY() - 0.15,
                        player.getZ() + player.getLookAngle().z * 0.4,
                        dx, dy, dz
                    );
                }
                if (data.withStaple()) {
                    ItemStack riceIcon = player.getItemInHand(otherHand);
                    if (riceIcon.isEmpty()) {
                        riceIcon = new ItemStack(ModItems.COOKED_RICE.get());
                    }
                    level.addParticle(
                        new ItemParticleOption(ParticleTypes.ITEM, riceIcon),
                        player.getX() + player.getLookAngle().x * 0.4,
                        player.getEyeY() - 0.15,
                        player.getZ() + player.getLookAngle().z * 0.4,
                        (level.random.nextDouble() - 0.5) * 0.15,
                        level.random.nextDouble() * 0.1 + 0.05,
                        (level.random.nextDouble() - 0.5) * 0.15
                    );
                }
            } else {
                level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EAT, SoundSource.PLAYERS, 0.5F, 0.9F + level.random.nextFloat() * 0.2F);
            }
        }
    }

    @Override
    public @NotNull ItemStack finishUsingItem(@NotNull ItemStack stack, @NotNull Level level, @NotNull LivingEntity livingEntity) {
        FeastEatingData data = stack.remove(ModDataComponents.FEAST_EATING.get());
        if (!level.isClientSide && data != null && livingEntity instanceof Player player) {
            BlockPos pos = data.pos();
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof FeastBlock feast && state.getValue(feast.getServingsProperty()) > 0) {
                InteractionHand usedHand = player.getUsedItemHand();
                feast.consumeWithChopsticks(level, pos, state, player, usedHand, data.withStaple());
            }
        }
        return stack;
    }

    @Override
    public void releaseUsing(@NotNull ItemStack stack, @NotNull Level level, @NotNull LivingEntity livingEntity, int timeCharged) {
        stack.remove(ModDataComponents.FEAST_EATING.get());
    }

    @Override
    public void inventoryTick(@NotNull ItemStack stack, @NotNull Level level, @NotNull Entity entity, int slotId, boolean isSelected) {
        if (!level.isClientSide && stack.has(ModDataComponents.FEAST_EATING.get())) {
            if (!(entity instanceof LivingEntity living) || !living.isUsingItem() || living.getUseItem() != stack) {
                stack.remove(ModDataComponents.FEAST_EATING.get());
            }
        }
    }

    @Override
    public boolean shouldCauseReequipAnimation(@NotNull ItemStack oldStack, @NotNull ItemStack newStack, boolean slotChanged) {
        return slotChanged || !ItemStack.isSameItem(oldStack, newStack);
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context, @NotNull List<Component> tooltipComponents, @NotNull TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
        tooltipComponents.add(Component.translatable("tooltip.foodcraft.chopsticks.desc").withStyle(ChatFormatting.GRAY));
        tooltipComponents.add(Component.translatable("tooltip.foodcraft.chopsticks.rice_combo").withStyle(ChatFormatting.GOLD));
    }
}
