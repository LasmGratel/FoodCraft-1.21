package dev.lasm.foodcraft.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.lasm.foodcraft.block.BaseMachineBlock;
import dev.lasm.foodcraft.block.entity.PanBlockEntity;
import dev.lasm.foodcraft.init.ModFluids;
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

public class PanBlockEntityRenderer implements BlockEntityRenderer<PanBlockEntity> {
    private final ItemRenderer itemRenderer;

    public PanBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(
        PanBlockEntity blockEntity,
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

        if (blockEntity.oilCharges > 0) {
            MachineRenderHelper.renderFluidSurface(
                poseStack,
                bufferSource,
                new FluidStack(ModFluids.COOKING_OIL.get(), 1000),
                2.6F / 16.0F,
                2.6F / 16.0F,
                13.4F / 16.0F,
                13.4F / 16.0F,
                0.96F / 16.0F,
                0.55F,
                packedLight
            );
        }

        ItemStack display = !blockEntity.inventory.getStackInSlot(1).isEmpty()
            ? blockEntity.inventory.getStackInSlot(1)
            : (!blockEntity.cookingDisplay.isEmpty() ? blockEntity.cookingDisplay : blockEntity.inventory.getStackInSlot(0));

        if (!display.isEmpty()) {
            long gameTime = blockEntity.getLevel() != null ? blockEntity.getLevel().getGameTime() : 0L;
            float itemY = 1.15F / 16.0F;
            float flipDeg = 0.0F;

            if (blockEntity.flipAnimTicks > 0) {
                float progress = Mth.clamp(1.0F - ((blockEntity.flipAnimTicks - partialTick) / 8.0F), 0.0F, 1.0F);
                itemY += Mth.sin(progress * Mth.PI) * 0.25F;
                flipDeg = progress * 180.0F;
            } else if (lit) {
                itemY += Mth.sin((gameTime + partialTick) * 0.6F) * 0.005F;
            }

            poseStack.pushPose();
            poseStack.translate(0.5, itemY, 0.5);
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F + flipDeg));
            poseStack.scale(0.52F, 0.52F, 0.52F);
            itemRenderer.renderStatic(
                display,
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

        poseStack.popPose();
    }
}
