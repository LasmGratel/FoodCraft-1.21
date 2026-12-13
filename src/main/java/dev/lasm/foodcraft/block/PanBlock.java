package dev.lasm.foodcraft.block;

import com.mojang.serialization.MapCodec;
import dev.lasm.foodcraft.block.entity.PanBlockEntity;
import dev.lasm.foodcraft.init.ModBlockEntityTypes;
import dev.lasm.foodcraft.init.ModTags;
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
import net.minecraft.world.item.context.BlockPlaceContext;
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

public class PanBlock extends BaseMachineBlock {
    public static final MapCodec<PanBlock> CODEC = simpleCodec(PanBlock::new);

    public PanBlock(Properties properties) {
        super(properties);
    }

    public static final VoxelShape[] SHAPES = VoxelShapeHelper.make2DShapes(makeShape());

    private static VoxelShape makeShape() {
        VoxelShape shape = Shapes.empty();
        shape = Shapes.join(shape, VoxelShapeHelper.box(2.5, 0.0, 2.5, 13.5, 0.9, 13.5), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(2.5, 0.9, 1.5, 13.5, 2.5, 2.5), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(2.5, 0.9, 13.5, 13.5, 2.5, 14.5), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(1.5, 0.9, 2.5, 2.5, 2.5, 13.5), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(13.5, 0.9, 2.5, 14.5, 2.5, 13.5), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(6.9, 1.25, 14.5, 9.1, 2.45, 21.5), BooleanOp.OR);

        return shape;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos,
        CollisionContext context) {
        return SHAPES[state.getValue(FACING).get2DDataValue()];
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection());
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return ModBlockEntityTypes.PAN.get().create(blockPos, blockState);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,
        BlockState state, BlockEntityType<T> blockEntityType) {
        return createTickerHelper(
            blockEntityType,
            ModBlockEntityTypes.PAN.get(),
            level.isClientSide ? PanBlockEntity::clientTick : PanBlockEntity::serverTick
        );
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(LIT) && random.nextInt(3) == 0) {
            level.addParticle(
                ParticleTypes.CAMPFIRE_COSY_SMOKE,
                pos.getX() + 0.35 + random.nextDouble() * 0.3,
                pos.getY() + 0.25,
                pos.getZ() + 0.35 + random.nextDouble() * 0.3,
                0.0, 0.03, 0.0
            );
        }
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
        Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (level.getBlockEntity(pos) instanceof PanBlockEntity pan) {
            if (ModTags.isSpatula(stack)) {
                if (!level.isClientSide) {
                    pan.interactWithSpatula(level, pos, state, player);
                }
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }

            if (stack.is(ModTags.COOKING_OIL)) {
                if (!level.isClientSide) {
                    if (pan.oilCharges <= PanBlockEntity.MAX_OIL_CHARGES - PanBlockEntity.OIL_PER_BOTTLE) {
                        pan.oilCharges += PanBlockEntity.OIL_PER_BOTTLE;
                        if (!player.getAbilities().instabuild) {
                            stack.shrink(1);
                        }
                        level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.8F, 1.1F);
                        pan.inventoryChanged();
                    } else {
                        player.displayClientMessage(Component.translatable("message.foodcraft.pan_oil_full", pan.oilCharges).withStyle(ChatFormatting.YELLOW), true);
                    }
                }
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }

            if (pan.isValidIngredient(level, stack)) {
                if (pan.getActiveRecipe() == null
                    && pan.inventory.getStackInSlot(0).isEmpty()
                    && pan.inventory.getStackInSlot(1).isEmpty()) {
                    if (!level.isClientSide) {
                        pan.inventory.setStackInSlot(0, stack.copyWithCount(1));
                        if (!player.getAbilities().instabuild) {
                            stack.shrink(1);
                        }
                        level.playSound(null, pos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.7F, 1.1F);
                        pan.inventoryChanged();
                    }
                    return ItemInteractionResult.sidedSuccess(level.isClientSide);
                }
            }
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
        Player player, BlockHitResult hitResult) {
        if (level.getBlockEntity(pos) instanceof PanBlockEntity pan) {
            if (!level.isClientSide) {
                ItemStack out = pan.inventory.getStackInSlot(1);
                if (!out.isEmpty()) {
                    ItemStack extracted = pan.inventory.extractItem(1, 64, false);
                    FluidHelper.giveOrDropItem(player, extracted);
                    pan.reset();
                    PanBlockEntity.detectLit(level, pos, state, false);
                    pan.inventoryChanged();
                    level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.8F, 1.0F);
                } else if (player.isShiftKeyDown() && !pan.inventory.getStackInSlot(0).isEmpty() && pan.getActiveRecipe() == null) {
                    ItemStack raw = pan.inventory.extractItem(0, 64, false);
                    FluidHelper.giveOrDropItem(player, raw);
                    pan.inventoryChanged();
                    level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.7F, 1.0F);
                } else if (pan.getActiveRecipe() != null) {
                    int pct = Math.min(100, Math.round(pan.cookingTime * 100.0F / Math.max(1, pan.minCookingTime)));
                    player.displayClientMessage(Component.translatable("message.foodcraft.cooking_progress", pct).withStyle(ChatFormatting.YELLOW), true);
                } else {
                    boolean heated = pan.hasAvailableHeat(level, pos);
                    player.displayClientMessage(
                        Component.translatable("message.foodcraft.pan_status", pan.oilCharges,
                            Component.translatable(heated ? "message.foodcraft.heat_yes" : "message.foodcraft.heat_no"))
                            .withStyle(ChatFormatting.GOLD),
                        true
                    );
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        return InteractionResult.PASS;
    }
}
