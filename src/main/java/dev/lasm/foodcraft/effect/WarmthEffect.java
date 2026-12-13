package dev.lasm.foodcraft.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * Warmth (温补): prevents powder snow freezing and gently heals 0.5 hearts every 4 seconds
 * when saturation is depleted and Regeneration is not active.
 */
public class WarmthEffect extends MobEffect {
    public WarmthEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xE87A48);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.getTicksFrozen() > 0) {
            entity.setTicksFrozen(0);
        }
        if (!entity.level().isClientSide && entity.tickCount % 80 == 0) {
            if (!entity.hasEffect(MobEffects.REGENERATION) && entity.getHealth() < entity.getMaxHealth()) {
                if (entity instanceof Player player) {
                    if (player.getFoodData().getSaturationLevel() <= 0.0F) {
                        player.heal(1.0F);
                    }
                } else {
                    entity.heal(1.0F);
                }
            }
        }
        return true;
    }
}
