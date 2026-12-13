package dev.lasm.foodcraft.init;

import dev.lasm.foodcraft.FoodCraft;
import dev.lasm.foodcraft.effect.FullnessEffect;
import dev.lasm.foodcraft.effect.SpicinessEffect;
import dev.lasm.foodcraft.effect.TipsyEffect;
import dev.lasm.foodcraft.effect.WarmthEffect;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEffects {
    public static final DeferredRegister<MobEffect> MOB_EFFECTS =
        DeferredRegister.create(Registries.MOB_EFFECT, FoodCraft.MOD_ID);

    public static final DeferredHolder<MobEffect, MobEffect> FULLNESS =
        MOB_EFFECTS.register("fullness", FullnessEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> WARMTH =
        MOB_EFFECTS.register("warmth", WarmthEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> SPICINESS =
        MOB_EFFECTS.register("spiciness", SpicinessEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> TIPSY =
        MOB_EFFECTS.register("tipsy", TipsyEffect::new);
}
