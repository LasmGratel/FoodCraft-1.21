package dev.lasm.foodcraft.api;

import dev.lasm.foodcraft.block.entity.StoveBlockEntity;
import dev.lasm.foodcraft.compat.ForeignModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public interface HeatableBlockEntity {

    default boolean isHeated(Level level, BlockPos pos) {
        BlockState stateBelow = level.getBlockState(pos.below());
        if (stateBelow.is(ForeignModTags.HEAT_SOURCES)) {
            return !stateBelow.hasProperty(BlockStateProperties.LIT) || stateBelow.getValue(
                BlockStateProperties.LIT);
        } else {
            if (!this.requiresDirectHeat() && stateBelow.is(ForeignModTags.HEAT_CONDUCTORS)) {
                BlockState stateFurtherBelow = level.getBlockState(pos.below(2));
                if (stateFurtherBelow.is(ForeignModTags.HEAT_SOURCES)) {
                    if (stateFurtherBelow.hasProperty(BlockStateProperties.LIT)) {
                        return stateFurtherBelow.getValue(BlockStateProperties.LIT);
                    }
                    return true;
                }
            }
            return false;
        }
    }

    default boolean needsHeat(Level level, BlockPos pos) {
        return false;
    }

    default boolean hasAvailableHeat(Level level, BlockPos pos) {
        if (isHeated(level, pos)) {
            return true;
        }
        BlockPos below = pos.below();
        if (level.getBlockEntity(below) instanceof StoveBlockEntity stove && stove.hasFuelAvailable()) {
            return true;
        }
        if (!this.requiresDirectHeat() && level.getBlockState(below).is(ForeignModTags.HEAT_CONDUCTORS)) {
            if (level.getBlockEntity(pos.below(2)) instanceof StoveBlockEntity stove && stove.hasFuelAvailable()) {
                return true;
            }
        }
        return false;
    }

    default boolean requiresDirectHeat() {
        return false;
    }
}
