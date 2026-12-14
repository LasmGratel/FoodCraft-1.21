package dev.lasm.foodcraft.block;

import com.mojang.serialization.MapCodec;
import dev.lasm.foodcraft.block.entity.FryingPanBlockEntity;
import dev.lasm.foodcraft.init.ModBlockEntityTypes;
import dev.lasm.foodcraft.util.FluidHelper;
import dev.lasm.foodcraft.util.VoxelShapeHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class FryingPanBlock extends BaseMachineBlock {
    public static final MapCodec<FryingPanBlock> CODEC = simpleCodec(FryingPanBlock::new);

    public FryingPanBlock(Properties properties) {
        super(properties);
    }

    public static final VoxelShape[] SHAPES = VoxelShapeHelper.make2DShapes(makeShape());

    private static VoxelShape makeShape() {
        VoxelShape shape = Shapes.empty();
        shape = Shapes.join(shape, VoxelShapeHelper.box(0.0, 0.0, 0.0, 16.0, 12.5, 16.0), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(0.0, 12.5, 0.0, 16.0, 16.0, 1.5), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(0.0, 12.5, 14.5, 16.0, 16.0, 16.0), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(0.0, 12.5, 1.5, 1.5, 16.0, 14.5), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(14.5, 12.5, 1.5, 16.0, 16.0, 14.5), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(1.5, 12.5, 1.5, 14.5, 14.8, 14.5), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(5.6, 15.4, 14.3, 10.4, 16.0, 15.7), BooleanOp.OR);

        return shape;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos,
        CollisionContext context) {
        return SHAPES[state.getValue(FACING).get2DDataValue()];
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return ModBlockEntityTypes.FRYING_PAN.get().create(blockPos, blockState);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,
        BlockState state, BlockEntityType<T> blockEntityType) {
        return !level.isClientSide ? createTickerHelper(blockEntityType,
            ModBlockEntityTypes.FRYING_PAN.get(),
            FryingPanBlockEntity::tick) : null;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(LIT) && random.nextInt(3) == 0) {
            level.addParticle(
                ParticleTypes.CAMPFIRE_COSY_SMOKE,
                pos.getX() + 0.25 + random.nextDouble() * 0.5,
                pos.getY() + 0.96,
                pos.getZ() + 0.25 + random.nextDouble() * 0.5,
                0.0, 0.03, 0.0
            );
        }
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
        Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (level.getBlockEntity(pos) instanceof FryingPanBlockEntity fryer) {
            if (!level.isClientSide) {
                if (FluidHelper.interactWithFluidTank(level, pos, player, hand, stack, fryer.fluidTank, false)) {
                    return ItemInteractionResult.SUCCESS;
                }

                if (fryer.isFryableItem(level, stack)) {
                    int placed = 0;
                    int limit = player.isShiftKeyDown() ? 4 : 1;
                    for (int i = 1; i <= FryingPanBlockEntity.SLOT_COUNT && placed < limit && !stack.isEmpty(); i++) {
                        if (fryer.inventory.getStackInSlot(i).isEmpty()) {
                            fryer.inventory.setStackInSlot(i, stack.copyWithCount(1));
                            if (!player.getAbilities().instabuild) {
                                stack.shrink(1);
                            }
                            placed++;
                        }
                    }
                    if (placed > 0) {
                        level.playSound(
                            null, pos,
                            fryer.fluidTank.getFluidAmount() >= FryingPanBlockEntity.OIL_PER_FRY ? SoundEvents.GENERIC_SPLASH : SoundEvents.WOOD_PLACE,
                            SoundSource.BLOCKS, 0.5F, 1.2F
                        );
                        return ItemInteractionResult.SUCCESS;
                    }
                }

                if (stack.getBurnTime(RecipeType.SMELTING) > 0) {
                    if (FluidHelper.insertFuelOrConsumeBucket(
                        level, pos, player, hand, stack, fryer.inventory, 0,
                        burn -> {
                            fryer.burnTime += burn;
                            fryer.maxBurnTime = Math.max(fryer.maxBurnTime, fryer.burnTime);
                            fryer.inventoryChanged();
                        },
                        player.isShiftKeyDown()
                    )) {
                        return ItemInteractionResult.SUCCESS;
                    }
                }
            } else {
                if (FluidHelper.interactWithFluidTank(level, pos, player, hand, stack.copy(), fryer.fluidTank, false)
                    || fryer.isFryableItem(level, stack)
                    || stack.getBurnTime(RecipeType.SMELTING) > 0) {
                    return ItemInteractionResult.SUCCESS;
                }
            }
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
        Player player, BlockHitResult hitResult) {
        if (level.getBlockEntity(pos) instanceof FryingPanBlockEntity fryer) {
            if (!level.isClientSide) {
                boolean hitLower = (hitResult.getLocation().y - pos.getY()) < 12.5 / 16.0;
                if (player.isShiftKeyDown()) {
                    if (hitLower) {
                        ItemStack fuel = fryer.inventory.extractItem(0, 64, false);
                        if (!fuel.isEmpty()) {
                            FluidHelper.giveOrDropItem(player, fuel);
                            level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.7F, 1.0F);
                        }
                    } else {
                        for (int i = FryingPanBlockEntity.SLOT_COUNT; i >= 1; i--) {
                            if (!fryer.inventory.getStackInSlot(i).isEmpty()) {
                                ItemStack popped = fryer.inventory.extractItem(i, 1, false);
                                fryer.cookingTime[i - 1] = 0;
                                FluidHelper.giveOrDropItem(player, popped);
                                fryer.inventoryChanged();
                                level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.7F, 1.0F);
                                break;
                            }
                        }
                    }
                } else {
                    int oilMb = fryer.fluidTank.getFluidAmount();
                    int remainingFries = oilMb / FryingPanBlockEntity.OIL_PER_FRY;
                    int fuelCount = fryer.inventory.getStackInSlot(0).getCount();
                    player.displayClientMessage(
                        Component.translatable("message.foodcraft.fryer_status", oilMb, remainingFries, fuelCount)
                            .withStyle(oilMb >= FryingPanBlockEntity.OIL_PER_FRY ? ChatFormatting.GOLD : ChatFormatting.YELLOW),
                        true
                    );
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        return InteractionResult.PASS;
    }
}
