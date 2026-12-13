package dev.lasm.foodcraft.init;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.lasm.foodcraft.FoodCraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModDataComponents {
    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
        DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, FoodCraft.MOD_ID);

    public record FeastEatingData(BlockPos pos, boolean withStaple) {
        public static final Codec<FeastEatingData> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                BlockPos.CODEC.fieldOf("pos").forGetter(FeastEatingData::pos),
                Codec.BOOL.fieldOf("with_staple").forGetter(FeastEatingData::withStaple)
            ).apply(instance, FeastEatingData::new)
        );

        public static final StreamCodec<RegistryFriendlyByteBuf, FeastEatingData> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, FeastEatingData::pos,
            ByteBufCodecs.BOOL, FeastEatingData::withStaple,
            FeastEatingData::new
        );
    }

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<FeastEatingData>> FEAST_EATING =
        DATA_COMPONENTS.registerComponentType("feast_eating", builder ->
            builder.persistent(FeastEatingData.CODEC).networkSynchronized(FeastEatingData.STREAM_CODEC)
        );
}
