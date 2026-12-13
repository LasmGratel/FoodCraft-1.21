package dev.lasm.foodcraft.block;

import com.mojang.serialization.MapCodec;
import dev.lasm.foodcraft.block.entity.StoveBlockEntity;
import dev.lasm.foodcraft.init.ModBlockEntityTypes;
import dev.lasm.foodcraft.util.FluidHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class StoveBlock extends BaseMachineBlock {
    public static final MapCodec<StoveBlock> CODEC = simpleCodec(StoveBlock::new);

    public StoveBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return ModBlockEntityTypes.STOVE.get().create(blockPos, blockState);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,
        BlockState state, BlockEntityType<T> blockEntityType) {
        return !level.isClientSide ? createTickerHelper(blockEntityType,
            ModBlockEntityTypes.STOVE.get(),
            StoveBlockEntity::tick) : null;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) {
            return;
        }
        double x = pos.getX() + 0.5;
        double y = pos.getY();
        double z = pos.getZ() + 0.5;
        if (random.nextDouble() < 0.1) {
            level.playLocalSound(x, y, z, SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 1.0F, 1.0F, false);
        }
        Direction facing = state.getValue(FACING);
        Direction.Axis axis = facing.getAxis();
        double offset = random.nextDouble() * 0.6 - 0.3;
        double dx = axis == Direction.Axis.X ? facing.getStepX() * 0.52 : offset;
        double dy = random.nextDouble() * 0.35 + 0.15;
        double dz = axis == Direction.Axis.Z ? facing.getStepZ() * 0.52 : offset;
        level.addParticle(ParticleTypes.SMOKE, x + dx, y + dy, z + dz, 0.0, 0.0, 0.0);
        level.addParticle(ParticleTypes.FLAME, x + dx, y + dy, z + dz, 0.0, 0.0, 0.0);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
        Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (level.getBlockEntity(pos) instanceof StoveBlockEntity stove) {
            if (!level.isClientSide) {
                if (FluidHelper.insertFuelOrConsumeBucket(
                    level, pos, player, hand, stack, stove.inventory, 0,
                    burn -> {
                        stove.burnTime += burn * 2;
                        stove.maxBurnTime = Math.max(stove.maxBurnTime, stove.burnTime);
                        stove.inventoryChanged();
                    },
                    player.isShiftKeyDown()
                )) {
                    return ItemInteractionResult.SUCCESS;
                }
            } else if (stack.getBurnTime(RecipeType.SMELTING) > 0) {
                return ItemInteractionResult.SUCCESS;
            }
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
        Player player, BlockHitResult hitResult) {
        if (level.getBlockEntity(pos) instanceof StoveBlockEntity stove) {
            if (!level.isClientSide) {
                if (player.isShiftKeyDown() && !stove.inventory.getStackInSlot(0).isEmpty()) {
                    ItemStack extracted = stove.inventory.extractItem(0, 64, false);
                    FluidHelper.giveOrDropItem(player, extracted);
                    level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.7F, 1.0F);
                } else {
                    int fuelCount = stove.inventory.getStackInSlot(0).getCount();
                    int burnSec = Math.round(stove.burnTime / 20.0F);
                    boolean active = state.getValue(LIT);
                    if (active) {
                        player.displayClientMessage(Component.translatable("message.foodcraft.stove_burning", burnSec, fuelCount).withStyle(ChatFormatting.GOLD), true);
                    } else if (stove.hasFuelAvailable()) {
                        player.displayClientMessage(Component.translatable("message.foodcraft.stove_standby", burnSec, fuelCount).withStyle(ChatFormatting.YELLOW), true);
                    } else {
                        player.displayClientMessage(Component.translatable("message.foodcraft.stove_empty").withStyle(ChatFormatting.GRAY), true);
                    }
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }
}
