package dev.lasm.foodcraft.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.lasm.foodcraft.block.BaseMachineBlock;
import dev.lasm.foodcraft.block.entity.PotBlockEntity;
import java.util.ArrayList;
import java.util.List;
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

public class PotBlockEntityRenderer implements BlockEntityRenderer<PotBlockEntity> {
    private final ItemRenderer itemRenderer;

    public PotBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(
        PotBlockEntity blockEntity,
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

        ItemStack out = !blockEntity.inventory.getStackInSlot(12).isEmpty()
            ? blockEntity.inventory.getStackInSlot(12)
            : blockEntity.inventory.getStackInSlot(13);

        if (!out.isEmpty()) {
            poseStack.pushPose();
            poseStack.translate(0.5, 2.2F / 16.0F, 0.5);
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            poseStack.scale(0.56F, 0.56F, 0.56F);
            itemRenderer.renderStatic(
                out,
                ItemDisplayContext.FIXED,
                packedLight,
                packedOverlay,
                poseStack,
                bufferSource,
                blockEntity.getLevel(),
                0
            );
            poseStack.popPose();
            poseStack.popPose();
            return;
        }

        List<ItemStack> items = new ArrayList<>();
        if (!blockEntity.cookingVisuals.isEmpty()) {
            items.addAll(blockEntity.cookingVisuals);
        } else {
            for (int i = 0; i < 12; i++) {
                ItemStack s = blockEntity.inventory.getStackInSlot(i);
                if (!s.isEmpty()) {
                    items.add(s);
                }
            }
        }

        if (!items.isEmpty()) {
            long gameTime = blockEntity.getLevel() != null ? blockEntity.getLevel().getGameTime() : 0L;
            float stirProgress = blockEntity.stirAnimTicks > 0
                ? Mth.clamp(1.0F - ((blockEntity.stirAnimTicks - partialTick) / 10.0F), 0.0F, 1.0F)
                : 0.0F;
            float stirOrbit = stirProgress * Mth.PI;
            int count = items.size();

            for (int i = 0; i < count; i++) {
                ItemStack stack = items.get(i);
                float angle = (count == 1) ? 0.0F : (Mth.TWO_PI * i / count + stirOrbit);
                float radius = (count == 1) ? 0.0F : 0.16F;
                float x = 0.5F + Mth.cos(angle) * radius;
                float z = 0.5F + Mth.sin(angle) * radius;
                float y = 1.4F / 16.0F + (i % 3) * 0.014F;

                if (blockEntity.stirAnimTicks > 0) {
                    y += Mth.sin(stirProgress * Mth.PI + i * 0.6F) * 0.14F;
                } else if (lit) {
                    y += Mth.sin((gameTime + partialTick + i * 4) * 0.5F) * 0.008F;
                }

                poseStack.pushPose();
                poseStack.translate(x, y, z);
                poseStack.mulPose(Axis.YP.rotationDegrees(-angle * Mth.RAD_TO_DEG));
                poseStack.mulPose(Axis.XP.rotationDegrees(78.0F + (blockEntity.stirAnimTicks > 0 ? stirProgress * 180.0F : 0.0F)));
                poseStack.scale(0.32F, 0.32F, 0.32F);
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
