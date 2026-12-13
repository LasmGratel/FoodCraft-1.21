package dev.lasm.foodcraft.effect;

import dev.lasm.foodcraft.FoodCraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * Tipsy (微醺): levels I-II boost melee damage and mob XP drops;
 * level III+ induces drunkenness (Nausea + Slowness).
 */
public class TipsyEffect extends MobEffect {
    public TipsyEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xA64B7A);
        addAttributeModifier(
            Attributes.ATTACK_DAMAGE,
            ResourceLocation.fromNamespaceAndPath(FoodCraft.MOD_ID, "tipsy_attack_damage"),
            0.10,
            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        );
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return amplifier >= 2 && duration % 40 == 0;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (!entity.level().isClientSide && amplifier >= 2) {
            entity.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 0, false, false, true));
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0, false, false, true));
        }
        return true;
    }
}
