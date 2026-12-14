package dev.lasm.foodcraft.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.lasm.foodcraft.block.BaseMachineBlock;
import dev.lasm.foodcraft.block.entity.BrewBarrelBlockEntity;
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

public class BrewBarrelBlockEntityRenderer implements BlockEntityRenderer<BrewBarrelBlockEntity> {
    private final ItemRenderer itemRenderer;

    public BrewBarrelBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(
        BrewBarrelBlockEntity blockEntity,
        float partialTick,
        @NotNull PoseStack poseStack,
        @NotNull MultiBufferSource bufferSource,
        int packedLight,
        int packedOverlay
    ) {
        BlockState state = blockEntity.getBlockState();
        Direction facing = state.hasProperty(BaseMachineBlock.FACING)
            ? state.getValue(BaseMachineBlock.FACING)
            : Direction.NORTH;

        poseStack.pushPose();
        poseStack.translate(0.5, 0.0, 0.5);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - facing.toYRot()));
        poseStack.translate(-0.5, 0.0, -0.5);

        ItemStack label = !blockEntity.inventory.getStackInSlot(3).isEmpty()
            ? blockEntity.inventory.getStackInSlot(3)
            : blockEntity.inventory.getStackInSlot(4);

        if (!label.isEmpty()) {
            poseStack.pushPose();
            poseStack.translate(0.5, 9.2F / 16.0F, 0.90F / 16.0F);
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
            poseStack.scale(0.32F, 0.32F, 0.32F);
            itemRenderer.renderStatic(
                label,
                ItemDisplayContext.FIXED,
                packedLight,
                packedOverlay,
                poseStack,
                bufferSource,
                blockEntity.getLevel(),
                0
            );
            poseStack.popPose();
        } else {
            for (int i = 0; i < 3; i++) {
                ItemStack stack = blockEntity.inventory.getStackInSlot(i);
                if (stack.isEmpty()) {
                    continue;
                }
                float angle = Mth.TWO_PI * i / 3.0F + 0.35F;
                float x = 0.5F + Mth.cos(angle) * 0.20F;
                float z = 0.5F + Mth.sin(angle) * 0.20F;

                poseStack.pushPose();
                poseStack.translate(x, 15.52F / 16.0F, z);
                poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
                poseStack.mulPose(Axis.ZP.rotationDegrees(i * 30.0F));
                poseStack.scale(0.28F, 0.28F, 0.28F);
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
        }

        poseStack.popPose();
    }
}
