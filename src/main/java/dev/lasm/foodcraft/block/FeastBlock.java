package dev.lasm.foodcraft.block;

import dev.lasm.foodcraft.event.FoodEffectEvents;
import dev.lasm.foodcraft.init.ModTags;
import dev.lasm.foodcraft.item.ChopsticksItem;
import dev.lasm.foodcraft.util.VoxelShapeHelper;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class FeastBlock extends Block {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final IntegerProperty SERVINGS = IntegerProperty.create("servings", 0, 4);

    public enum FeastShape {
        ROUND_PLATE(
            Block.box(2, 0, 2, 14, 1.5, 14),
            Block.box(2, 0, 2, 14, 3.5, 14)
        ),
        OVAL_PLATE(
            Block.box(1, 0, 3, 15, 1.5, 13),
            Block.box(1, 0, 3, 15, 3.5, 13)
        ),
        BASIN(
            Block.box(2, 0, 2, 14, 4.5, 14),
            Block.box(2, 0, 2, 14, 6.0, 14)
        ),
        SOUP_POT(
            Block.box(2, 0, 2, 14, 5.5, 14),
            Block.box(2, 0, 2, 14, 7.0, 14)
        ),
        PIZZA(
            Block.box(1, 0, 1, 15, 2.0, 15),
            Block.box(1, 0, 1, 15, 2.0, 15)
        );

        private final VoxelShape[] emptyShapes;
        private final VoxelShape[] fullShapes;

        FeastShape(VoxelShape emptyShape, VoxelShape fullShape) {
            this.emptyShapes = VoxelShapeHelper.make2DShapes(emptyShape);
            this.fullShapes = VoxelShapeHelper.make2DShapes(fullShape);
        }

        public VoxelShape getShape(Direction facing, boolean empty) {
            int idx = facing.get2DDataValue();
            return empty ? emptyShapes[idx] : fullShapes[idx];
        }
    }

    private final Supplier<FoodProperties> servingFood;
    @Nullable
    private final Supplier<Item> servingItem;
    @Nullable
    private final Supplier<Item> particleItem;
    private final boolean riceCompanion;
    private final boolean allowsHandEating;
    private final boolean allowsKnifeSlicing;
    private final FeastShape shapeStyle;

    public FeastBlock(
        Properties properties,
        Supplier<FoodProperties> servingFood,
        @Nullable Supplier<Item> servingItem,
        @Nullable Supplier<Item> particleItem,
        boolean riceCompanion,
        boolean allowsHandEating,
        boolean allowsKnifeSlicing,
        FeastShape shapeStyle
    ) {
        super(properties);
        this.servingFood = servingFood;
        this.servingItem = servingItem;
        this.particleItem = particleItem;
        this.riceCompanion = riceCompanion;
        this.allowsHandEating = allowsHandEating;
        this.allowsKnifeSlicing = allowsKnifeSlicing;
        this.shapeStyle = shapeStyle;
        this.registerDefaultState(
            this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(getServingsProperty(), getMaxServings())
        );
    }

    public IntegerProperty getServingsProperty() {
        return SERVINGS;
    }

    public int getMaxServings() {
        return 4;
    }

    public boolean isRiceCompanion() {
        return riceCompanion;
    }

    public boolean allowsHandEating() {
        return allowsHandEating;
    }

    public boolean allowsKnifeSlicing() {
        return allowsKnifeSlicing;
    }

    public boolean hasBowlScoop() {
        return servingItem != null && !allowsKnifeSlicing;
    }

    public boolean canAlwaysEat() {
        return false;
    }

    public FoodProperties getServingFood() {
        return servingFood.get();
    }

    public ItemStack getDisplayItemStack() {
        if (servingItem != null) {
            return new ItemStack(servingItem.get());
        }
        if (particleItem != null) {
            return new ItemStack(particleItem.get());
        }
        return new ItemStack(this.asItem());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, getServingsProperty());
    }

    @Override
    public @NotNull BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected @NotNull BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected @NotNull BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
    }

    @Override
    protected @NotNull VoxelShape getShape(BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull CollisionContext context) {
        int servings = state.getValue(getServingsProperty());
        return shapeStyle.getShape(state.getValue(FACING), servings == 0);
    }

    @Override
    protected boolean canSurvive(@NotNull BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        return Block.canSupportCenter(level, below, Direction.UP);
    }

    @Override
    protected @NotNull BlockState updateShape(BlockState state, @NotNull Direction direction, @NotNull BlockState neighborState, @NotNull LevelAccessor level, @NotNull BlockPos pos, @NotNull BlockPos neighborPos) {
        if (direction == Direction.DOWN && !state.canSurvive(level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    protected boolean hasAnalogOutputSignal(@NotNull BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, @NotNull Level level, @NotNull BlockPos pos) {
        return state.getValue(getServingsProperty());
    }

    @Override
    protected @NotNull ItemInteractionResult useItemOn(
        ItemStack stack,
        BlockState state,
        @NotNull Level level,
        @NotNull BlockPos pos,
        @NotNull Player player,
        @NotNull InteractionHand hand,
        @NotNull BlockHitResult hitResult
    ) {
        int servings = state.getValue(getServingsProperty());

        if (servings <= 0) {
            clearEmptyContainer(level, pos, player);
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        // 1. Chopsticks eating
        if (ModTags.isChopsticks(stack) && !allowsKnifeSlicing) {
            if (stack.getItem() instanceof ChopsticksItem chopsticks) {
                return chopsticks.startEatingFeast(level, pos, state, this, player, hand, stack);
            }
            if (!player.canEat(canAlwaysEat())) {
                if (!level.isClientSide) {
                    player.displayClientMessage(Component.translatable("message.foodcraft.already_full").withStyle(ChatFormatting.YELLOW), true);
                }
                return ItemInteractionResult.FAIL;
            }
            if (!level.isClientSide) {
                InteractionHand otherHand = hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
                boolean withStaple = riceCompanion && player.getItemInHand(otherHand).is(ModTags.STAPLE_FOODS);
                consumeWithChopsticks(level, pos, state, player, hand, withStaple);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        // 2. Knife slicing (Pizza)
        if (allowsKnifeSlicing && ModTags.isKnife(stack) && servingItem != null) {
            if (!level.isClientSide) {
                ItemStack slice = new ItemStack(servingItem.get());
                giveOrDrop(player, slice);
                if (!player.getAbilities().instabuild && stack.isDamageableItem() && level instanceof ServerLevel serverLevel) {
                    stack.hurtAndBreak(1, serverLevel, player, item -> {});
                }
                decrementServings(level, pos, state);
                level.playSound(null, pos, SoundEvents.WOOL_BREAK, SoundSource.PLAYERS, 0.8F, 1.2F);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        // 3. Bowl scooping (Chinese feasts)
        if (stack.is(Items.BOWL) && servingItem != null && !allowsKnifeSlicing) {
            if (!level.isClientSide) {
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                giveOrDrop(player, new ItemStack(servingItem.get()));
                decrementServings(level, pos, state);
                level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.8F, 1.0F);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        // 4. Direct hand eating (Dumpling Platter / Pizza)
        if (allowsHandEating) {
            if (!player.canEat(canAlwaysEat())) {
                if (!level.isClientSide) {
                    player.displayClientMessage(Component.translatable("message.foodcraft.already_full").withStyle(ChatFormatting.YELLOW), true);
                }
                return ItemInteractionResult.FAIL;
            }
            if (!level.isClientSide) {
                consumeByHand(level, pos, state, player);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        // 5. Wrong item or bare hand on Chinese plate/basin/pot feasts
        if (!level.isClientSide) {
            player.displayClientMessage(
                Component.translatable("message.foodcraft.feast_requires_chopsticks_or_bowl").withStyle(ChatFormatting.YELLOW),
                true
            );
        }
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected @NotNull InteractionResult useWithoutItem(
        BlockState state,
        @NotNull Level level,
        @NotNull BlockPos pos,
        @NotNull Player player,
        @NotNull BlockHitResult hitResult
    ) {
        int servings = state.getValue(getServingsProperty());
        if (servings <= 0) {
            clearEmptyContainer(level, pos, player);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (allowsHandEating) {
            if (!player.canEat(canAlwaysEat())) {
                if (!level.isClientSide) {
                    player.displayClientMessage(Component.translatable("message.foodcraft.already_full").withStyle(ChatFormatting.YELLOW), true);
                }
                return InteractionResult.FAIL;
            }
            if (!level.isClientSide) {
                consumeByHand(level, pos, state, player);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!level.isClientSide) {
            player.displayClientMessage(
                Component.translatable("message.foodcraft.feast_requires_chopsticks_or_bowl").withStyle(ChatFormatting.YELLOW),
                true
            );
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    protected void clearEmptyContainer(Level level, BlockPos pos, Player player) {
        if (!level.isClientSide) {
            if (shouldDropEmptyBowl()) {
                giveOrDrop(player, new ItemStack(Items.BOWL));
            }
            level.removeBlock(pos, false);
            level.playSound(null, pos, SoundEvents.WOOD_BREAK, SoundSource.BLOCKS, 0.8F, 1.0F);
        }
    }

    protected boolean shouldDropEmptyBowl() {
        return !allowsKnifeSlicing;
    }

    protected boolean removeWhenZero() {
        return false;
    }

    protected void decrementServings(Level level, BlockPos pos, BlockState state) {
        int next = state.getValue(getServingsProperty()) - 1;
        if (next <= 0 && removeWhenZero()) {
            level.removeBlock(pos, false);
        } else {
            level.setBlock(pos, state.setValue(getServingsProperty(), Math.max(0, next)), Block.UPDATE_ALL);
        }
    }

    public boolean consumeWithChopsticks(Level level, BlockPos pos, BlockState state, Player player, InteractionHand hand, boolean withStaple) {
        int servings = state.getValue(getServingsProperty());
        if (servings <= 0) {
            return false;
        }
        FoodProperties food = servingFood.get();
        int companions = FeastGatheringTracker.countNearbyDiners(level, pos, player);
        float durationMult = 1.0F + (withStaple ? 0.30F : 0.0F) + 0.15F * companions;

        InteractionHand otherHand = hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        ItemStack stapleStack = player.getItemInHand(otherHand);
        boolean consumedStaple = false;
        if (withStaple && riceCompanion && stapleStack.is(ModTags.STAPLE_FOODS)) {
            if (!player.getAbilities().instabuild) {
                stapleStack.shrink(1);
            }
            consumedStaple = true;
        }

        player.getFoodData().eat(food);
        if (consumedStaple) {
            player.getFoodData().eat(4, 0.7F);
        }
        applyScaledEffects(player, food, durationMult);

        ItemStack dishStack = getDisplayItemStack();
        FoodEffectEvents.applyFoodSynergies(player, dishStack);
        FeastGatheringTracker.recordDiner(level, pos, player);

        decrementServings(level, pos, state);

        if (level instanceof ServerLevel serverLevel) {
            serverLevel.playSound(null, pos, SoundEvents.GENERIC_EAT, SoundSource.PLAYERS, 0.85F, 1.0F);
            serverLevel.sendParticles(
                new ItemParticleOption(ParticleTypes.ITEM, dishStack),
                pos.getX() + 0.5, pos.getY() + 0.35, pos.getZ() + 0.5,
                10, 0.2, 0.15, 0.2, 0.04
            );
            if (consumedStaple) {
                serverLevel.playSound(null, player.blockPosition(), SoundEvents.PLAYER_BURP, SoundSource.PLAYERS, 0.5F, 1.1F);
            }
        }

        if (consumedStaple && companions > 0) {
            player.displayClientMessage(
                Component.translatable("message.foodcraft.rice_and_gathering", companions).withStyle(ChatFormatting.GOLD),
                true
            );
        } else if (consumedStaple) {
            player.displayClientMessage(
                Component.translatable("message.foodcraft.rice_companion").withStyle(ChatFormatting.GOLD),
                true
            );
        } else if (companions > 0) {
            player.displayClientMessage(
                Component.translatable("message.foodcraft.feast_together", companions).withStyle(ChatFormatting.GREEN),
                true
            );
        }
        return true;
    }

    protected void consumeByHand(Level level, BlockPos pos, BlockState state, Player player) {
        FoodProperties food = servingFood.get();
        int companions = FeastGatheringTracker.countNearbyDiners(level, pos, player);
        float durationMult = 1.0F + 0.15F * companions;

        player.getFoodData().eat(food);
        applyScaledEffects(player, food, durationMult);

        ItemStack dishStack = getDisplayItemStack();
        FoodEffectEvents.applyFoodSynergies(player, dishStack);
        FeastGatheringTracker.recordDiner(level, pos, player);
        decrementServings(level, pos, state);

        if (level instanceof ServerLevel serverLevel) {
            serverLevel.playSound(null, pos, SoundEvents.GENERIC_EAT, SoundSource.PLAYERS, 0.8F, 1.0F);
            serverLevel.sendParticles(
                new ItemParticleOption(ParticleTypes.ITEM, dishStack),
                pos.getX() + 0.5, pos.getY() + 0.35, pos.getZ() + 0.5,
                8, 0.2, 0.15, 0.2, 0.04
            );
        }

        if (companions > 0) {
            player.displayClientMessage(
                Component.translatable("message.foodcraft.feast_together", companions).withStyle(ChatFormatting.GREEN),
                true
            );
        }
    }

    protected static void applyScaledEffects(Player player, FoodProperties food, float durationMultiplier) {
        for (FoodProperties.PossibleEffect possible : food.effects()) {
            if (player.getRandom().nextFloat() < possible.probability()) {
                MobEffectInstance base = possible.effect();
                int scaledDuration = Math.max(1, Math.round(base.getDuration() * durationMultiplier));
                player.addEffect(new MobEffectInstance(
                    base.getEffect(),
                    scaledDuration,
                    base.getAmplifier(),
                    base.isAmbient(),
                    base.isVisible(),
                    base.showIcon()
                ));
            }
        }
    }

    protected static void giveOrDrop(Player player, ItemStack stack) {
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }
}
