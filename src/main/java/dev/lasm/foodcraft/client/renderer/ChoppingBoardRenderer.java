package dev.lasm.foodcraft.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.lasm.foodcraft.block.ChoppingBoardBlock;
import dev.lasm.foodcraft.block.entity.ChoppingBoardBlockEntity;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class ChoppingBoardRenderer implements BlockEntityRenderer<ChoppingBoardBlockEntity> {
    private final ItemRenderer itemRenderer;

    public ChoppingBoardRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(
        ChoppingBoardBlockEntity blockEntity,
        float partialTick,
        @NotNull PoseStack poseStack,
        @NotNull MultiBufferSource bufferSource,
        int packedLight,
        int packedOverlay
    ) {
        List<ItemStack> items = new ArrayList<>();
        for (int i = 0; i < blockEntity.inventory.getSlots(); i++) {
            ItemStack s = blockEntity.inventory.getStackInSlot(i);
            if (!s.isEmpty()) {
                items.add(s);
            }
        }
        if (items.isEmpty()) {
            return;
        }

        BlockState state = blockEntity.getBlockState();
        Direction facing = state.hasProperty(ChoppingBoardBlock.FACING)
            ? state.getValue(ChoppingBoardBlock.FACING)
            : Direction.NORTH;

        poseStack.pushPose();
        poseStack.translate(0.5, 0.068, 0.5);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - facing.toYRot()));

        int count = items.size();
        for (int i = 0; i < count; i++) {
            ItemStack stack = items.get(i);
            poseStack.pushPose();

            double xOffset = switch (count) {
                case 1 -> -0.06;
                case 2 -> (i == 0 ? -0.18 : 0.06);
                default -> (i - 1) * 0.19 - 0.05;
            };
            double zOffset = (i % 2 == 0) ? 0.0 : 0.03;
            double yOffset = i * 0.002;

            poseStack.translate(xOffset, yOffset, zOffset);
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            poseStack.mulPose(Axis.ZP.rotationDegrees((i - 1) * 8.0F));
            poseStack.scale(0.42F, 0.42F, 0.42F);

            itemRenderer.renderStatic(
                stack,
                ItemDisplayContext.FIXED,
                packedLight,
                packedOverlay,
                poseStack,
                bufferSource,
                blockEntity.getLevel(),
                i
            );
            poseStack.popPose();
        }

        poseStack.popPose();
    }
}
