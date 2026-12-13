package dev.lasm.foodcraft.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * Fullness (满腹): prevents hunger exhaustion drain from movement/mining/combat
 * when the player is not actively regenerating health.
 */
public class FullnessEffect extends MobEffect {
    public FullnessEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xF2B84B);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (!entity.level().isClientSide && entity instanceof Player player) {
            if (player.getHealth() >= player.getMaxHealth() && player.getFoodData().getExhaustionLevel() > 0.0F) {
                player.getFoodData().setExhaustion(0.0F);
            }
        }
        return true;
    }
}
