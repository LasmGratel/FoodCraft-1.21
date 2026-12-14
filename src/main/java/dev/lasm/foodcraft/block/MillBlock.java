package dev.lasm.foodcraft.block;

import com.mojang.serialization.MapCodec;
import dev.lasm.foodcraft.block.entity.MillBlockEntity;
import dev.lasm.foodcraft.init.ModBlockEntityTypes;
import dev.lasm.foodcraft.util.FluidHelper;
import dev.lasm.foodcraft.util.VoxelShapeHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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

public class MillBlock extends BaseMachineBlock {
    public static final MapCodec<MillBlock> CODEC = simpleCodec(MillBlock::new);

    public MillBlock(Properties properties) {
        super(properties);
    }

    public static final VoxelShape[] SHAPES = VoxelShapeHelper.make2DShapes(makeShape());

    private static VoxelShape makeShape() {
        VoxelShape shape = Shapes.empty();
        shape = Shapes.join(shape, VoxelShapeHelper.box(0.0, 0.0, 0.0, 16.0, 11.0, 16.0), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(2.5, 11.0, 2.5, 13.5, 15.0, 13.5), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(1.5, 11.0, 4.5, 2.5, 15.0, 11.5), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(13.5, 11.0, 4.5, 14.5, 15.0, 11.5), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(4.5, 11.0, 1.5, 11.5, 15.0, 2.5), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(4.5, 11.0, 13.5, 11.5, 15.0, 14.5), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(11.6, 15.0, 7.3, 12.9, 16.0, 8.7), BooleanOp.OR);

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
        return ModBlockEntityTypes.MILL.get().create(blockPos, blockState);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,
        BlockState state, BlockEntityType<T> blockEntityType) {
        return createTickerHelper(
            blockEntityType,
            ModBlockEntityTypes.MILL.get(),
            level.isClientSide ? MillBlockEntity::clientTick : MillBlockEntity::serverTick
        );
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
        Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (level.getBlockEntity(pos) instanceof MillBlockEntity mill) {
            boolean hitUpper = (hitResult.getLocation().y - pos.getY()) >= 11.0 / 16.0;
            boolean isIng = mill.isValidIngredient(level, stack);
            boolean isFuel = stack.getBurnTime(RecipeType.SMELTING) > 0;

            if (isIng && (!isFuel || hitUpper)) {
                if (!level.isClientSide) {
                    int count = player.isShiftKeyDown() ? stack.getCount() : 1;
                    ItemStack toInsert = stack.copyWithCount(count);
                    ItemStack leftover = mill.inventory.insertItem(1, toInsert, false);
                    int inserted = count - leftover.getCount();
                    if (inserted > 0) {
                        if (!player.getAbilities().instabuild) {
                            stack.shrink(inserted);
                        }
                        level.playSound(null, pos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.7F, 1.1F);
                        return ItemInteractionResult.SUCCESS;
                    }
                } else {
                    ItemStack sim = mill.inventory.insertItem(1, stack.copyWithCount(1), true);
                    if (sim.isEmpty()) {
                        return ItemInteractionResult.SUCCESS;
                    }
                }
            }

            if (isFuel && (!isIng || !hitUpper)) {
                if (!level.isClientSide) {
                    if (FluidHelper.insertFuelOrConsumeBucket(
                        level, pos, player, hand, stack, mill.inventory, 0,
                        burn -> {
                            mill.burnTime += burn;
                            mill.maxBurnTime = Math.max(mill.maxBurnTime, mill.burnTime);
                            mill.inventoryChanged();
                        },
                        player.isShiftKeyDown()
                    )) {
                        return ItemInteractionResult.SUCCESS;
                    }
                } else {
                    return ItemInteractionResult.SUCCESS;
                }
            }
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
        Player player, BlockHitResult hitResult) {
        if (level.getBlockEntity(pos) instanceof MillBlockEntity mill) {
            boolean hitUpper = (hitResult.getLocation().y - pos.getY()) >= 11.0 / 16.0;
            if (!level.isClientSide) {
                if (player.isShiftKeyDown()) {
                    if (hitUpper) {
                        ItemStack out = mill.inventory.extractItem(2, 64, false);
                        if (out.isEmpty()) {
                            out = mill.inventory.extractItem(1, 64, false);
                            if (!out.isEmpty()) {
                                mill.cookingTime = 0;
                                mill.manualSpinTicks = 0;
                                mill.inventoryChanged();
                            }
                        }
                        if (!out.isEmpty()) {
                            FluidHelper.giveOrDropItem(player, out);
                            level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.7F, 1.0F);
                        }
                    } else {
                        ItemStack fuel = mill.inventory.extractItem(0, 64, false);
                        if (!fuel.isEmpty()) {
                            FluidHelper.giveOrDropItem(player, fuel);
                            level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.7F, 1.0F);
                        }
                    }
                } else {
                    ItemStack buffered = mill.inventory.extractItem(2, 64, false);
                    if (!buffered.isEmpty()) {
                        FluidHelper.giveOrDropItem(player, buffered);
                        level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.7F, 1.0F);
                    } else if (mill.hasValidIngredient(level)) {
                        mill.crankManual();
                        level.playSound(null, pos, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 0.45F, 1.0F);
                    } else {
                        int fuelCount = mill.inventory.getStackInSlot(0).getCount();
                        player.displayClientMessage(Component.translatable("message.foodcraft.mill_need_ingredient", fuelCount).withStyle(ChatFormatting.YELLOW), true);
                    }
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        return InteractionResult.PASS;
    }
}
