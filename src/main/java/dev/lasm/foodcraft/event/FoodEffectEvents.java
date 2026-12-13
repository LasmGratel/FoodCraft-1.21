package dev.lasm.foodcraft.event;

import dev.lasm.foodcraft.FoodCraft;
import dev.lasm.foodcraft.init.ModEffects;
import dev.lasm.foodcraft.init.ModTags;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;

@EventBusSubscriber(modid = FoodCraft.MOD_ID)
public class FoodEffectEvents {

    @SubscribeEvent
    public static void onItemUseFinish(LivingEntityUseItemEvent.Finish event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide) {
            return;
        }
        ItemStack stack = event.getItem();
        applyFoodSynergies(entity, stack);
    }

    /**
     * Applies dietary synergy interactions (cooling spiciness, sobering up, bar snack extension,
     * and ice cream fire extinguishing). Shared by item eating and chopstick feast eating.
     */
    public static void applyFoodSynergies(LivingEntity entity, ItemStack stack) {
        if (entity.level().isClientSide || stack.isEmpty()) {
            return;
        }

        // Ice creams extinguish fire
        if (stack.is(ModTags.ICE_CREAMS) && entity.isOnFire()) {
            entity.clearFire();
        }

        // Cooling drinks relieve 1 level of Spiciness, heal 2 HP, and grant Haste I for 20s
        if (stack.is(ModTags.COOLING_DRINKS)) {
            MobEffectInstance spice = entity.getEffect(ModEffects.SPICINESS);
            if (spice != null) {
                entity.removeEffect(ModEffects.SPICINESS);
                if (spice.getAmplifier() > 0) {
                    entity.addEffect(new MobEffectInstance(
                        ModEffects.SPICINESS,
                        spice.getDuration(),
                        spice.getAmplifier() - 1,
                        spice.isAmbient(),
                        spice.isVisible(),
                        spice.showIcon()
                    ));
                }
                entity.heal(2.0F);
                entity.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 400, 0));
                if (entity.level() instanceof ServerLevel serverLevel) {
                    serverLevel.playSound(null, entity.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.45F, 1.4F);
                    serverLevel.sendParticles(ParticleTypes.SPLASH, entity.getX(), entity.getEyeY() - 0.2, entity.getZ(), 8, 0.25, 0.15, 0.25, 0.05);
                }
                if (entity instanceof Player player) {
                    player.displayClientMessage(Component.translatable("message.foodcraft.spice_relieved").withStyle(ChatFormatting.AQUA), true);
                }
            }
        }

        // Sobering drinks clear Tipsy and Nausea
        if (stack.is(ModTags.SOBERING_DRINKS)) {
            boolean hadTipsy = entity.hasEffect(ModEffects.TIPSY);
            boolean hadConfusion = entity.hasEffect(MobEffects.CONFUSION);
            if (hadTipsy || hadConfusion) {
                entity.removeEffect(ModEffects.TIPSY);
                entity.removeEffect(MobEffects.CONFUSION);
                if (entity instanceof Player player) {
                    player.displayClientMessage(Component.translatable("message.foodcraft.sobered_up").withStyle(ChatFormatting.GREEN), true);
                }
            }
        }

        // Bar snacks extend Tipsy I-II without increasing drunkenness
        if (stack.is(ModTags.BAR_SNACKS)) {
            MobEffectInstance tipsy = entity.getEffect(ModEffects.TIPSY);
            if (tipsy != null && tipsy.getAmplifier() <= 1) {
                int newDuration = Math.min(6000, tipsy.getDuration() + 600);
                entity.addEffect(new MobEffectInstance(
                    ModEffects.TIPSY,
                    newDuration,
                    tipsy.getAmplifier(),
                    tipsy.isAmbient(),
                    tipsy.isVisible(),
                    tipsy.showIcon()
                ));
                if (entity instanceof Player player) {
                    player.displayClientMessage(Component.translatable("message.foodcraft.bar_snack_bonus").withStyle(ChatFormatting.GOLD), true);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onExperienceDrop(LivingExperienceDropEvent event) {
        Player attacker = event.getAttackingPlayer();
        if (attacker == null) {
            return;
        }
        MobEffectInstance tipsy = attacker.getEffect(ModEffects.TIPSY);
        if (tipsy != null && tipsy.getAmplifier() <= 1) {
            double multiplier = 1.0 + 0.2 * (tipsy.getAmplifier() + 1);
            event.setDroppedExperience((int) Math.round(event.getDroppedExperience() * multiplier));
        }
    }
}
