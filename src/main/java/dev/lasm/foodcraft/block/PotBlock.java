package dev.lasm.foodcraft.block;

import com.mojang.serialization.MapCodec;
import dev.lasm.foodcraft.block.entity.PotBlockEntity;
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

public class PotBlock extends BaseMachineBlock {
    public static final MapCodec<PotBlock> CODEC = simpleCodec(PotBlock::new);

    public PotBlock(Properties properties) {
        super(properties);
    }

    public static final VoxelShape[] SHAPES = VoxelShapeHelper.make2DShapes(makeShape());

    private static VoxelShape makeShape() {
        VoxelShape shape = Shapes.empty();
        shape = Shapes.join(shape, VoxelShapeHelper.box(2.4, 0.0, 2.4, 13.6, 1.0, 13.6), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(1.5, 1.0, 1.5, 14.5, 3.6, 2.6), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(1.5, 1.0, 13.4, 14.5, 3.6, 14.5), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(1.5, 1.0, 2.6, 2.6, 3.6, 13.4), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(13.4, 1.0, 2.6, 14.5, 3.6, 13.4), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(1.0, 3.6, 1.0, 15.0, 6.8, 2.0), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(1.0, 3.6, 14.0, 15.0, 6.8, 15.0), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(1.0, 3.6, 2.0, 2.0, 6.8, 14.0), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(14.0, 3.6, 2.0, 15.0, 6.8, 14.0), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(0.0, 5.4, 5.0, 1.0, 6.6, 11.0), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(15.0, 5.4, 5.0, 16.0, 6.6, 11.0), BooleanOp.OR);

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
        return ModBlockEntityTypes.POT.get().create(blockPos, blockState);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,
        BlockState state, BlockEntityType<T> blockEntityType) {
        return createTickerHelper(
            blockEntityType,
            ModBlockEntityTypes.POT.get(),
            level.isClientSide ? PotBlockEntity::clientTick : PotBlockEntity::serverTick
        );
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(LIT) && random.nextInt(3) == 0) {
            level.addParticle(
                ParticleTypes.CAMPFIRE_COSY_SMOKE,
                pos.getX() + 0.35 + random.nextDouble() * 0.3,
                pos.getY() + 0.5,
                pos.getZ() + 0.35 + random.nextDouble() * 0.3,
                0.0, 0.03, 0.0
            );
        }
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
        Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (level.getBlockEntity(pos) instanceof PotBlockEntity pot) {
            if (ModTags.isSpatula(stack)) {
                if (!level.isClientSide) {
                    pot.interactWithSpatula(level, pos, state, player);
                }
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }

            if (pot.getActiveRecipe() == null
                && pot.inventory.getStackInSlot(12).isEmpty()
                && pot.inventory.getStackInSlot(13).isEmpty()
                && !stack.isEmpty()) {
                for (int i = 0; i < 12; i++) {
                    if (pot.inventory.getStackInSlot(i).isEmpty()) {
                        if (!level.isClientSide) {
                            pot.inventory.setStackInSlot(i, stack.copyWithCount(1));
                            if (!player.getAbilities().instabuild) {
                                stack.shrink(1);
                            }
                            level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.7F, 1.15F);
                            player.displayClientMessage(
                                Component.translatable("message.foodcraft.pot_ingredient_added", pot.getIngredientCount(), 12).withStyle(ChatFormatting.YELLOW),
                                true
                            );
                        }
                        return ItemInteractionResult.sidedSuccess(level.isClientSide);
                    }
                }
            }
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
        Player player, BlockHitResult hitResult) {
        if (level.getBlockEntity(pos) instanceof PotBlockEntity pot) {
            if (!level.isClientSide) {
                ItemStack out = pot.inventory.getStackInSlot(12);
                if (out.isEmpty()) {
                    out = pot.inventory.getStackInSlot(13);
                }
                if (!out.isEmpty()) {
                    int slot = !pot.inventory.getStackInSlot(12).isEmpty() ? 12 : 13;
                    FluidHelper.giveOrDropItem(player, pot.inventory.extractItem(slot, 64, false));
                    pot.reset();
                    PotBlockEntity.detectLit(level, pos, state, false);
                    pot.inventoryChanged();
                    level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.8F, 1.0F);
                } else if (pot.getActiveRecipe() == null) {
                    if (pot.getIngredientCount() > 0) {
                        if (player.isShiftKeyDown()) {
                            for (int i = 11; i >= 0; i--) {
                                if (!pot.inventory.getStackInSlot(i).isEmpty()) {
                                    FluidHelper.giveOrDropItem(player, pot.inventory.extractItem(i, 1, false));
                                }
                            }
                        } else {
                            for (int i = 11; i >= 0; i--) {
                                if (!pot.inventory.getStackInSlot(i).isEmpty()) {
                                    FluidHelper.giveOrDropItem(player, pot.inventory.extractItem(i, 1, false));
                                    break;
                                }
                            }
                        }
                        level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.7F, 1.0F);
                    } else {
                        player.displayClientMessage(Component.translatable("message.foodcraft.pot_empty").withStyle(ChatFormatting.GRAY), true);
                    }
                } else {
                    int pct = Math.min(100, Math.round(pot.cookingTime * 100.0F / Math.max(1, pot.minCookingTime)));
                    player.displayClientMessage(Component.translatable("message.foodcraft.cooking_progress", pct).withStyle(ChatFormatting.YELLOW), true);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        return InteractionResult.PASS;
    }
}
