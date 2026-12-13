package dev.lasm.foodcraft.item;

import dev.lasm.foodcraft.init.ModEffects;
import dev.lasm.foodcraft.init.ModTags;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class DrinkItem extends Item {
    public DrinkItem(Properties properties) {
        super(properties);
    }

    @Override
    public @NotNull UseAnim getUseAnimation(@NotNull ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public int getUseDuration(@NotNull ItemStack stack, @NotNull LivingEntity entity) {
        return 24;
    }

    @Override
    public @NotNull SoundEvent getDrinkingSound() {
        return SoundEvents.GENERIC_DRINK;
    }

    @Override
    public @NotNull SoundEvent getEatingSound() {
        return SoundEvents.GENERIC_DRINK;
    }

    @Override
    public @NotNull ItemStack finishUsingItem(@NotNull ItemStack stack, @NotNull Level level, @NotNull LivingEntity livingEntity) {
        MobEffectInstance previousTipsy = null;
        if (!level.isClientSide && stack.is(ModTags.ALCOHOLIC_DRINKS)) {
            previousTipsy = livingEntity.getEffect(ModEffects.TIPSY);
        }

        ItemStack result = super.finishUsingItem(stack, level, livingEntity);

        if (!level.isClientSide && previousTipsy != null && stack.is(ModTags.ALCOHOLIC_DRINKS)) {
            int nextAmplifier = Math.min(2, previousTipsy.getAmplifier() + 1);
            int nextDuration = Math.min(6000, Math.max(previousTipsy.getDuration(), 2400) + 1200);
            livingEntity.addEffect(new MobEffectInstance(
                ModEffects.TIPSY,
                nextDuration,
                nextAmplifier,
                false,
                true,
                true
            ));
        }
        return result;
    }
}
