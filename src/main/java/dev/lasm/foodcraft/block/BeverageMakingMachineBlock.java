package dev.lasm.foodcraft.block;

import com.mojang.serialization.MapCodec;
import dev.lasm.foodcraft.api.ItemHandlerProvider;
import dev.lasm.foodcraft.block.entity.BeverageMakingBlockEntity;
import dev.lasm.foodcraft.init.ModBlockEntityTypes;
import dev.lasm.foodcraft.init.ModTags;
import dev.lasm.foodcraft.util.FluidHelper;
import dev.lasm.foodcraft.util.VoxelShapeHelper;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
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
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class BeverageMakingMachineBlock extends BaseMachineBlock {
    public static final MapCodec<BeverageMakingMachineBlock> CODEC = simpleCodec(BeverageMakingMachineBlock::new);

    public BeverageMakingMachineBlock(Properties properties) {
        super(properties);
    }

    public static final VoxelShape[] SHAPES = VoxelShapeHelper.make2DShapes(makeShape());

    private static VoxelShape makeShape() {
        VoxelShape shape = Shapes.empty();
        shape = Shapes.join(shape, VoxelShapeHelper.box(0.0, 0.0, 0.0, 16.0, 5.0, 16.0), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(0.0, 5.0, 2.5, 16.0, 16.0, 16.0), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(0.0, 5.0, 0.0, 2.0, 16.0, 2.5), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(14.0, 5.0, 0.0, 16.0, 16.0, 2.5), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(2.0, 14.2, 0.0, 14.0, 16.0, 2.5), BooleanOp.OR);
        shape = Shapes.join(shape, VoxelShapeHelper.box(7.3, 6.0, 1.0, 8.7, 7.8, 2.5), BooleanOp.OR);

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
        return ModBlockEntityTypes.BEVERAGE_MAKING.get().create(blockPos, blockState);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,
        BlockState state, BlockEntityType<T> blockEntityType) {
        return !level.isClientSide ? createTickerHelper(blockEntityType,
            ModBlockEntityTypes.BEVERAGE_MAKING.get(),
            BeverageMakingBlockEntity::tick) : null;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
        Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (level.getBlockEntity(pos) instanceof BeverageMakingBlockEntity bev) {
            if (stack.getBurnTime(RecipeType.SMELTING) > 0 && bev.isCooling && bev.hasActiveRecipe()) {
                return ItemInteractionResult.FAIL;
            }
            if (!level.isClientSide) {
                if (FluidHelper.interactWithFluidTank(level, pos, player, hand, stack, bev.fluidTank, true)) {
                    return ItemInteractionResult.SUCCESS;
                }

                if (stack.is(ModTags.COOLANTS)) {
                    int count = player.isShiftKeyDown() ? stack.getCount() : 1;
                    ItemStack leftover = bev.inventory.insertItem(1, stack.copyWithCount(count), false);
                    int inserted = count - leftover.getCount();
                    if (inserted > 0) {
                        if (!player.getAbilities().instabuild) {
                            stack.shrink(inserted);
                        }
                        level.playSound(null, pos, SoundEvents.GLASS_PLACE, SoundSource.BLOCKS, 0.7F, 1.3F);
                        if (level instanceof ServerLevel serverLevel) {
                            serverLevel.sendParticles(ParticleTypes.SNOWFLAKE, pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, 4, 0.2, 0.1, 0.2, 0.02);
                        }
                        return ItemInteractionResult.SUCCESS;
                    }
                }

                if (bev.isValidBeverageIngredient(level, stack)) {
                    int count = player.isShiftKeyDown() ? stack.getCount() : 1;
                    ItemStack leftover = bev.inventory.insertItem(2, stack.copyWithCount(count), false);
                    int inserted = count - leftover.getCount();
                    if (inserted > 0) {
                        if (!player.getAbilities().instabuild) {
                            stack.shrink(inserted);
                        }
                        level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.7F, 1.15F);
                        return ItemInteractionResult.SUCCESS;
                    }
                }

                if (stack.getBurnTime(RecipeType.SMELTING) > 0) {
                    if (FluidHelper.insertFuelOrConsumeBucket(
                        level, pos, player, hand, stack, bev.inventory, 0,
                        burn -> {
                            if (bev.isCooling) {
                                bev.burnTime = 0;
                                bev.isCooling = false;
                            }
                            bev.burnTime += burn;
                            bev.maxBurnTime = Math.max(bev.maxBurnTime, bev.burnTime);
                            bev.inventoryChanged();
                        },
                        player.isShiftKeyDown()
                    )) {
                        return ItemInteractionResult.SUCCESS;
                    }
                }
            } else {
                if (FluidHelper.interactWithFluidTank(level, pos, player, hand, stack.copy(), bev.fluidTank, true)
                    || stack.is(ModTags.COOLANTS)
                    || bev.isValidBeverageIngredient(level, stack)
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
        if (level.getBlockEntity(pos) instanceof BeverageMakingBlockEntity bev) {
            if (!level.isClientSide) {
                if (!bev.inventory.getStackInSlot(3).isEmpty()) {
                    ItemStack cup = bev.inventory.extractItem(3, 64, false);
                    FluidHelper.giveOrDropItem(player, cup);
                    bev.inventoryChanged();
                    level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.8F, 1.1F);
                } else if (player.isShiftKeyDown()) {
                    ItemStack extracted = bev.inventory.extractItem(2, 64, false);
                    if (extracted.isEmpty()) {
                        extracted = bev.inventory.extractItem(1, 64, false);
                    }
                    if (extracted.isEmpty()) {
                        extracted = bev.inventory.extractItem(0, 64, false);
                    }
                    if (!extracted.isEmpty()) {
                        FluidHelper.giveOrDropItem(player, extracted);
                        level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.7F, 1.0F);
                    }
                } else {
                    FluidStack fluid = bev.fluidTank.getFluid();
                    Component fluidName = fluid.isEmpty()
                        ? Component.translatable("message.foodcraft.fluid_empty")
                        : fluid.getHoverName();
                    int fluidMb = fluid.getAmount();
                    int coolants = bev.inventory.getStackInSlot(1).getCount();
                    int fuel = bev.inventory.getStackInSlot(0).getCount();
                    if (bev.getActiveRecipe() != null) {
                        int pct = bev.maxCookingTime > 0
                            ? Math.min(100, Math.round((bev.maxCookingTime - bev.cookingTime) * 100.0F / bev.maxCookingTime))
                            : 0;
                        player.displayClientMessage(
                            Component.translatable("message.foodcraft.beverage_making", bev.inventory.getStackInSlot(4).getHoverName(), pct)
                                .withStyle(ChatFormatting.AQUA),
                            true
                        );
                    } else {
                        player.displayClientMessage(
                            Component.translatable("message.foodcraft.beverage_status", fluidName, fluidMb, coolants, fuel, bev.inventory.getStackInSlot(2).getCount())
                                .withStyle(ChatFormatting.GOLD),
                            true
                        );
                    }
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
