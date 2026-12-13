package dev.lasm.foodcraft.block;

import com.mojang.serialization.MapCodec;
import dev.lasm.foodcraft.block.entity.BeverageMakingBlockEntity;
import dev.lasm.foodcraft.init.ModBlockEntityTypes;
import dev.lasm.foodcraft.util.VoxelShapeHelper;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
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
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
        Player player, BlockHitResult hitResult) {
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer && level.getBlockEntity(pos) instanceof BeverageMakingBlockEntity blockEntity) {
            serverPlayer.openMenu(blockEntity, pos);
        }

        return InteractionResult.SUCCESS;
    }
}
