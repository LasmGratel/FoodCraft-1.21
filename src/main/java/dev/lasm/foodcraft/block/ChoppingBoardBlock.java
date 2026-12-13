package dev.lasm.foodcraft.block;

import com.mojang.serialization.MapCodec;
import dev.lasm.foodcraft.block.entity.ChoppingBoardBlockEntity;
import dev.lasm.foodcraft.container.ChoppingBoardMenu;
import dev.lasm.foodcraft.init.ModBlockEntityTypes;
import dev.lasm.foodcraft.init.ModTags;
import dev.lasm.foodcraft.util.VoxelShapeHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class ChoppingBoardBlock extends BaseMachineBlock {
    public static final MapCodec<ChoppingBoardBlock> CODEC = simpleCodec(ChoppingBoardBlock::new);


    public ChoppingBoardBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    public static final VoxelShape[] SHAPES = VoxelShapeHelper.make2DShapes(makeShape());

    private static VoxelShape makeShape() {
        VoxelShape shape = Shapes.empty();
        shape = Shapes.join(shape, Shapes.box(0, 0, 0.15625, 1, 0.05, 0.84375), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0.6875, 0.046875, 0.3125, 0.84375, 0.0625, 0.53125), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0.7619903776322987, 0.046875, 0.5646529309734643, 0.8010528776322987, 0.0625, 0.7052779309734643), BooleanOp.OR);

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
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
        Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (player.isShiftKeyDown()) {
            openChoppingMenu(level, pos, player);
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        if (level.getBlockEntity(pos) instanceof ChoppingBoardBlockEntity board) {
            if (ModTags.isKnife(stack)) {
                if (board.hasItems()) {
                    if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
                        if (!board.tryChop(serverLevel, player, stack)) {
                            player.displayClientMessage(Component.translatable("message.foodcraft.chopping_no_recipe").withStyle(ChatFormatting.YELLOW), true);
                        }
                    }
                    return ItemInteractionResult.sidedSuccess(level.isClientSide);
                }
            } else if (!stack.isEmpty()) {
                if (!level.isClientSide) {
                    if (board.addItem(stack, player.getAbilities().instabuild)) {
                        level.playSound(null, pos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.7F, 1.2F);
                        return ItemInteractionResult.SUCCESS;
                    }
                } else {
                    for (int i = 0; i < board.inventory.getSlots(); i++) {
                        if (board.inventory.getStackInSlot(i).isEmpty()) {
                            return ItemInteractionResult.SUCCESS;
                        }
                    }
                }
            }
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
        Player player, BlockHitResult hitResult) {
        if (!player.isShiftKeyDown() && level.getBlockEntity(pos) instanceof ChoppingBoardBlockEntity board && board.hasItems()) {
            if (!level.isClientSide) {
                ItemStack popped = board.removeLastItem();
                if (!popped.isEmpty()) {
                    if (!player.getInventory().add(popped)) {
                        player.drop(popped, false);
                    }
                    level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.7F, 1.1F);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        openChoppingMenu(level, pos, player);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static void openChoppingMenu(Level level, BlockPos pos, Player player) {
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            serverPlayer.openMenu(new MenuProvider() {
                @Override
                public Component getDisplayName() {
                    return Component.translatable("block.foodcraft.chopping_board");
                }

                @Override
                public @Nullable AbstractContainerMenu createMenu(int containerId,
                    Inventory playerInventory, Player p) {
                    return new ChoppingBoardMenu(containerId, playerInventory, level, pos);
                }
            }, pos);
        }
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return ModBlockEntityTypes.CHOPPING_BOARD.get().create(blockPos, blockState);
    }
}
