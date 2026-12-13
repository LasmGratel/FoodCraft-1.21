package dev.lasm.foodcraft.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.lasm.foodcraft.block.BaseMachineBlock;
import dev.lasm.foodcraft.block.entity.BeverageMakingBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class BeverageMakingBlockEntityRenderer implements BlockEntityRenderer<BeverageMakingBlockEntity> {
    private final ItemRenderer itemRenderer;

    public BeverageMakingBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(
        BeverageMakingBlockEntity blockEntity,
        float partialTick,
        @NotNull PoseStack poseStack,
        @NotNull MultiBufferSource bufferSource,
        int packedLight,
        int packedOverlay
    ) {
        ItemStack outputCup = blockEntity.inventory.getStackInSlot(3);
        ItemStack brewingHint = blockEntity.inventory.getStackInSlot(4);
        ItemStack cup = !outputCup.isEmpty() ? outputCup : brewingHint;
        if (cup.isEmpty()) {
            return;
        }

        BlockState state = blockEntity.getBlockState();
        Direction facing = state.hasProperty(BaseMachineBlock.FACING)
            ? state.getValue(BaseMachineBlock.FACING)
            : Direction.NORTH;

        float scale = 0.56F;
        if (outputCup.isEmpty() && blockEntity.maxCookingTime > 0) {
            float progress = Mth.clamp(
                (float) (blockEntity.maxCookingTime - blockEntity.cookingTime) / blockEntity.maxCookingTime,
                0.0F, 1.0F
            );
            scale = Mth.lerp(progress, 0.38F, 0.56F);
        }

        poseStack.pushPose();
        poseStack.translate(0.5, 0.0, 0.5);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - facing.toYRot()));
        poseStack.translate(-0.5, 0.0, -0.5);

        poseStack.translate(0.5, 5.0F / 16.0F + scale * 0.5F, 1.35F / 16.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        poseStack.scale(scale, scale, scale);

        itemRenderer.renderStatic(
            cup,
            ItemDisplayContext.FIXED,
            packedLight,
            packedOverlay,
            poseStack,
            bufferSource,
            blockEntity.getLevel(),
            0
        );
        poseStack.popPose();
    }
}
