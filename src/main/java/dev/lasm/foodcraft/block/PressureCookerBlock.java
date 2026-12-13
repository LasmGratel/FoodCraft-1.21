package dev.lasm.foodcraft.block;

import com.mojang.serialization.MapCodec;
import dev.lasm.foodcraft.block.entity.PressureCookerBlockEntity;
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
public class PressureCookerBlock extends BaseMachineBlock {
    public static final MapCodec<PressureCookerBlock> CODEC = simpleCodec(PressureCookerBlock::new);

    public PressureCookerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected boolean useShapeForLightOcclusion(BlockState state) {
        return true;
    }

    public static final VoxelShape[] SHAPES = VoxelShapeHelper.make2DShapes(makeShape());

    private static VoxelShape makeShape() {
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
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
        Player player, BlockHitResult hitResult) {
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer && level.getBlockEntity(pos) instanceof PressureCookerBlockEntity blockEntity) {
            serverPlayer.openMenu(blockEntity, pos);
        }

        return InteractionResult.SUCCESS;
    }
}
