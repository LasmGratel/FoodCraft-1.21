package dev.lasm.foodcraft.block;

import com.mojang.serialization.MapCodec;
import dev.lasm.foodcraft.api.ItemHandlerProvider;
import dev.lasm.foodcraft.block.entity.BrewBarrelBlockEntity;
import dev.lasm.foodcraft.init.ModBlockEntityTypes;
import dev.lasm.foodcraft.util.FluidHelper;
import dev.lasm.foodcraft.util.VoxelShapeHelper;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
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

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class BrewBarrelBlock extends BaseMachineBlock {
    public static final MapCodec<BrewBarrelBlock> CODEC = simpleCodec(BrewBarrelBlock::new);

    public BrewBarrelBlock(Properties properties) {
        super(properties);
    }

    public static final VoxelShape[] SHAPES = VoxelShapeHelper.make2DShapes(makeShape());

    private static VoxelShape makeShape() {
        VoxelShape shape = Shapes.empty();
        shape = Shapes.join(shape, VoxelShapeHelper.box(1.8, 0.0, 1.8, 14.2, 2.0, 14.2), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(1.0, 2.0, 1.0, 15.0, 13.8, 15.0), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(1.8, 13.8, 1.8, 14.2, 15.4, 14.2), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(6.5, 15.4, 6.5, 9.5, 16.0, 9.5), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(7.3, 3.0, 0.0, 8.7, 5.2, 1.0), BooleanOp.OR);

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
        return ModBlockEntityTypes.BREW_BARREL.get().create(blockPos, blockState);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,
        BlockState state, BlockEntityType<T> blockEntityType) {
        return !level.isClientSide ? createTickerHelper(blockEntityType,
            ModBlockEntityTypes.BREW_BARREL.get(),
            BrewBarrelBlockEntity::tick) : null;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(8) == 0 && level.getBlockEntity(pos) instanceof BrewBarrelBlockEntity barrel && !barrel.inventory.getStackInSlot(3).isEmpty()) {
            Direction facing = state.getValue(FACING);
            double x = pos.getX() + 0.5 + facing.getStepX() * 0.48;
            double z = pos.getZ() + 0.5 + facing.getStepZ() * 0.48;
            level.addParticle(ParticleTypes.DRIPPING_HONEY, x, pos.getY() + 0.18, z, 0.0, 0.0, 0.0);
        }
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
        Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (level.getBlockEntity(pos) instanceof BrewBarrelBlockEntity barrel) {
            if (!level.isClientSide) {
                if (FluidHelper.interactWithFluidTank(level, pos, player, hand, stack, barrel.fluidTank, true)) {
                    return ItemInteractionResult.SUCCESS;
                }

                if (barrel.getActiveRecipe() == null && barrel.inventory.getStackInSlot(3).isEmpty() && !stack.isEmpty()) {
                    for (int i = 0; i < 3; i++) {
                        if (barrel.inventory.getStackInSlot(i).isEmpty()) {
                            barrel.inventory.setStackInSlot(i, stack.copyWithCount(1));
                            if (!player.getAbilities().instabuild) {
                                stack.shrink(1);
                            }
                            level.playSound(null, pos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.7F, 1.15F);
                            return ItemInteractionResult.SUCCESS;
                        }
                    }
                }
            } else {
                if (FluidHelper.interactWithFluidTank(level, pos, player, hand, stack.copy(), barrel.fluidTank, true)) {
                    return ItemInteractionResult.SUCCESS;
                }
                if (barrel.getActiveRecipe() == null && barrel.inventory.getStackInSlot(3).isEmpty() && !stack.isEmpty()) {
                    for (int i = 0; i < 3; i++) {
                        if (barrel.inventory.getStackInSlot(i).isEmpty()) {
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
        if (level.getBlockEntity(pos) instanceof BrewBarrelBlockEntity barrel) {
            if (!level.isClientSide) {
                if (!barrel.inventory.getStackInSlot(3).isEmpty()) {
                    ItemStack out = barrel.inventory.extractItem(3, 64, false);
                    FluidHelper.giveOrDropItem(player, out);
                    barrel.inventoryChanged();
                    level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.8F, 1.0F);
                } else if (barrel.getActiveRecipe() != null) {
                    int pct = barrel.maxCookingTime > 0
                        ? Math.min(99, Math.round((barrel.maxCookingTime - barrel.cookingTime) * 100.0F / barrel.maxCookingTime))
                        : 0;
                    int remSec = Math.max(0, barrel.cookingTime / 20);
                    String timeStr = String.format("%d:%02d", remSec / 60, remSec % 60);
                    ItemStack hint = barrel.inventory.getStackInSlot(4);
                    Component name = hint.isEmpty() ? Component.translatable("block.foodcraft.brew_barrel") : hint.getHoverName();
                    player.displayClientMessage(
                        Component.translatable("message.foodcraft.brew_progress", name, pct, timeStr).withStyle(ChatFormatting.GOLD),
                        true
                    );
                } else if (player.isShiftKeyDown()) {
                    for (int i = 2; i >= 0; i--) {
                        if (!barrel.inventory.getStackInSlot(i).isEmpty()) {
                            FluidHelper.giveOrDropItem(player, barrel.inventory.extractItem(i, 1, false));
                            level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.7F, 1.0F);
                            break;
                        }
                    }
                } else {
                    player.displayClientMessage(
                        Component.translatable("message.foodcraft.brew_status", barrel.fluidTank.getFluidAmount(), barrel.getIngredientCount())
                            .withStyle(ChatFormatting.YELLOW),
                        true
                    );
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        return InteractionResult.PASS;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (state.getBlock() != newState.getBlock()) {
            BlockEntity tileEntity = level.getBlockEntity(pos);
            if (tileEntity instanceof ItemHandlerProvider provider) {
                var list = NonNullList.<ItemStack>create();
                for (int i = 0; i < 4; i++) { // Skip visual hint slot 4
                    list.add(provider.getInventory().getStackInSlot(i));
                }
                Containers.dropContents(level, pos, list);
                level.updateNeighbourForOutputSignal(pos, this);
            }
            if (tileEntity != null) {
                level.removeBlockEntity(pos);
            }
        }
    }
}
