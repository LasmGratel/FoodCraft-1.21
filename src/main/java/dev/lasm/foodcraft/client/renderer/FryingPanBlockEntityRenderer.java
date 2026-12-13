package dev.lasm.foodcraft.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.lasm.foodcraft.block.BaseMachineBlock;
import dev.lasm.foodcraft.block.entity.FryingPanBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.NotNull;

public class FryingPanBlockEntityRenderer implements BlockEntityRenderer<FryingPanBlockEntity> {
    private final ItemRenderer itemRenderer;

    public FryingPanBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(
        FryingPanBlockEntity blockEntity,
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
        boolean lit = state.hasProperty(BaseMachineBlock.LIT) && state.getValue(BaseMachineBlock.LIT);

        poseStack.pushPose();
        poseStack.translate(0.5, 0.0, 0.5);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - facing.toYRot()));
        poseStack.translate(-0.5, 0.0, -0.5);

        FluidStack oil = blockEntity.fluidTank.getFluid();
        float fillRatio = oil.isEmpty()
            ? 0.0F
            : Mth.clamp((float) oil.getAmount() / blockEntity.fluidTank.getCapacity(), 0.0F, 1.0F);
        float oilY = Mth.lerp(fillRatio, 12.7F / 16.0F, 15.2F / 16.0F);

        if (!oil.isEmpty()) {
            MachineRenderHelper.renderFluidSurface(
                poseStack,
                bufferSource,
                oil,
                1.55F / 16.0F,
                1.55F / 16.0F,
                14.45F / 16.0F,
                14.45F / 16.0F,
                oilY,
                0.85F,
                packedLight
            );
        }

        long gameTime = blockEntity.getLevel() != null ? blockEntity.getLevel().getGameTime() : 0L;

        for (int i = 0; i < FryingPanBlockEntity.SLOT_COUNT; i++) {
            ItemStack item = blockEntity.inventory.getStackInSlot(i + 1);
            if (item.isEmpty()) {
                continue;
            }

            float lx = (i % 2 == 0) ? 4.8F / 16.0F : 11.2F / 16.0F;
            float lz = (i < 2) ? 4.4F / 16.0F : 10.2F / 16.0F;
            float itemY = !oil.isEmpty() ? oilY + 0.015F : 12.68F / 16.0F;
            if (lit && !oil.isEmpty()) {
                itemY += Mth.sin((gameTime + partialTick + i * 7) * 0.45F) * 0.008F;
            }

            poseStack.pushPose();
            poseStack.translate(lx, itemY, lz);
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            poseStack.mulPose(Axis.ZP.rotationDegrees((i - 1.5F) * 7.0F));
            poseStack.scale(0.35F, 0.35F, 0.35F);
            itemRenderer.renderStatic(
                item,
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
