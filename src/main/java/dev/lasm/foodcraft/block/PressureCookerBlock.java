package dev.lasm.foodcraft.block;

import com.mojang.serialization.MapCodec;
import dev.lasm.foodcraft.block.entity.PressureCookerBlockEntity;
import dev.lasm.foodcraft.init.ModBlockEntityTypes;
import dev.lasm.foodcraft.util.FluidHelper;
import dev.lasm.foodcraft.util.VoxelShapeHelper;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class PressureCookerBlock extends BaseMachineBlock {
    public static final MapCodec<PressureCookerBlock> CODEC = simpleCodec(PressureCookerBlock::new);

    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;

    public PressureCookerBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(OPEN, true));
    }

    @Override
    protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(OPEN);
    }

    @Override
    protected boolean useShapeForLightOcclusion(BlockState state) {
        return true;
    }

    public static final VoxelShape[] CLOSED_SHAPES = VoxelShapeHelper.make2DShapes(makeClosedShape());
    public static final VoxelShape[] OPEN_SHAPES = VoxelShapeHelper.make2DShapes(makeOpenShape());

    private static VoxelShape makeClosedShape() {
        VoxelShape shape = Shapes.empty();
        shape = Shapes.join(shape, VoxelShapeHelper.box(2.2, 0.0, 2.2, 13.8, 1.0, 13.8), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(1.5, 1.0, 1.5, 14.5, 11.5, 14.5), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(1.2, 11.5, 1.2, 14.8, 12.2, 14.8), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(1.8, 12.2, 1.8, 14.2, 13.7, 14.2), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(3.0, 13.7, 3.0, 13.0, 14.3, 13.0), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(0.0, 9.8, 5.5, 1.5, 11.2, 10.5), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(14.5, 9.8, 5.5, 16.0, 11.2, 10.5), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(1.3, 12.2, 7.2, 1.8, 15.0, 8.8), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(14.2, 12.2, 7.2, 14.7, 15.0, 8.8), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(1.8, 14.3, 7.2, 14.2, 15.0, 8.8), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(7.1, 14.3, 7.1, 8.9, 16.0, 8.9), BooleanOp.OR);

        return shape;
    }

    private static VoxelShape makeOpenShape() {
        VoxelShape shape = Shapes.empty();
        shape = Shapes.join(shape, VoxelShapeHelper.box(2.2, 0.0, 2.2, 13.8, 1.0, 13.8), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(1.5, 1.0, 1.5, 14.5, 2.0, 14.5), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(1.5, 2.0, 1.5, 14.5, 11.5, 2.5), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(1.5, 2.0, 13.5, 14.5, 11.5, 14.5), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(1.5, 2.0, 2.5, 2.5, 11.5, 13.5), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(13.5, 2.0, 2.5, 14.5, 11.5, 13.5), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(0.0, 9.8, 5.5, 1.5, 11.2, 10.5), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(14.5, 9.8, 5.5, 16.0, 11.2, 10.5), BooleanOp.OR);

        return shape;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos,
        CollisionContext context) {
        return (state.getValue(OPEN) ? OPEN_SHAPES : CLOSED_SHAPES)[state.getValue(FACING).get2DDataValue()];
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return ModBlockEntityTypes.PRESSURE_COOKER.get().create(blockPos, blockState);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,
        BlockState state, BlockEntityType<T> blockEntityType) {
        return !level.isClientSide ? createTickerHelper(blockEntityType,
            ModBlockEntityTypes.PRESSURE_COOKER.get(),
            PressureCookerBlockEntity::tick) : null;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
        Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (level.getBlockEntity(pos) instanceof PressureCookerBlockEntity cooker) {
            if (!cooker.lidClosed && cooker.inventory.getStackInSlot(3).isEmpty()) {
                if (!level.isClientSide) {
                    if (FluidHelper.interactWithFluidTank(level, pos, player, hand, stack, cooker.fluidTank, true)) {
                        tryAutoCloseLid(level, pos, cooker);
                        return ItemInteractionResult.SUCCESS;
                    }

                    if (!stack.isEmpty()) {
                        for (int i = 0; i < 3; i++) {
                            if (cooker.inventory.getStackInSlot(i).isEmpty()) {
                                cooker.inventory.setStackInSlot(i, stack.copyWithCount(1));
                                if (!player.getAbilities().instabuild) {
                                    stack.shrink(1);
                                }
                                level.playSound(null, pos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.7F, 1.15F);
                                tryAutoCloseLid(level, pos, cooker);
                                return ItemInteractionResult.SUCCESS;
                            }
                        }
                    }
                } else {
                    if (FluidHelper.interactWithFluidTank(level, pos, player, hand, stack.copy(), cooker.fluidTank, true)) {
                        return ItemInteractionResult.SUCCESS;
                    }
                    for (int i = 0; i < 3; i++) {
                        if (cooker.inventory.getStackInSlot(i).isEmpty()) {
                            return ItemInteractionResult.SUCCESS;
                        }
                    }
                }
            }
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    private static void tryAutoCloseLid(Level level, BlockPos pos, PressureCookerBlockEntity cooker) {
        if (cooker.hasMatchingRecipe(level) && cooker.hasAvailableHeat(level, pos)) {
            cooker.setLidClosed(true);
            level.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.8F, 1.1F);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
        Player player, BlockHitResult hitResult) {
        if (level.getBlockEntity(pos) instanceof PressureCookerBlockEntity cooker) {
            if (!level.isClientSide) {
                if (!cooker.inventory.getStackInSlot(3).isEmpty()) {
                    FluidHelper.giveOrDropItem(player, cooker.inventory.extractItem(3, 64, false));
                    cooker.setLidClosed(false);
                    level.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, 0.8F, 1.1F);
                    level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.7F, 1.0F);
                } else if (cooker.lidClosed) {
                    if (player.isShiftKeyDown()) {
                        boolean wasCooking = cooker.getActiveRecipe() != null;
                        if (wasCooking) {
                            cooker.cancelCooking();
                            if (level instanceof ServerLevel serverLevel) {
                                serverLevel.sendParticles(ParticleTypes.CLOUD, pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5, 10, 0.12, 0.12, 0.12, 0.05);
                            }
                            level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.6F, 1.6F);
                        }
                        cooker.setLidClosed(false);
                        level.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, 0.8F, 1.1F);
                    } else if (cooker.getActiveRecipe() != null) {
                        int pct = cooker.maxCookingTime > 0
                            ? Math.min(100, Math.round((cooker.maxCookingTime - cooker.cookingTime) * 100.0F / cooker.maxCookingTime))
                            : 0;
                        if (cooker.isHeated(level, pos)) {
                            player.displayClientMessage(Component.translatable("message.foodcraft.pressure_cooking", pct).withStyle(ChatFormatting.GOLD), true);
                        } else {
                            player.displayClientMessage(Component.translatable("message.foodcraft.need_heat").withStyle(ChatFormatting.RED), true);
                        }
                    } else {
                        player.displayClientMessage(Component.translatable("message.foodcraft.need_heat").withStyle(ChatFormatting.RED), true);
                    }
                } else {
                    if (player.isShiftKeyDown()) {
                        for (int i = 2; i >= 0; i--) {
                            if (!cooker.inventory.getStackInSlot(i).isEmpty()) {
                                FluidHelper.giveOrDropItem(player, cooker.inventory.extractItem(i, 1, false));
                                level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.7F, 1.0F);
                                break;
                            }
                        }
                    } else if (cooker.hasMatchingRecipe(level)) {
                        cooker.setLidClosed(true);
                        level.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.8F, 1.1F);
                    } else {
                        player.displayClientMessage(
                            Component.translatable("message.foodcraft.pressure_status", cooker.fluidTank.getFluidAmount(), cooker.getIngredientCount())
                                .withStyle(ChatFormatting.YELLOW),
                            true
                        );
                    }
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        return InteractionResult.PASS;
    }
}
