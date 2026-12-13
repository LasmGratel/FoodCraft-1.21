package dev.lasm.foodcraft.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.lasm.foodcraft.FoodCraft;
import dev.lasm.foodcraft.block.BaseMachineBlock;
import dev.lasm.foodcraft.block.entity.MillBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class MillBlockEntityRenderer implements BlockEntityRenderer<MillBlockEntity> {
    public static final ResourceLocation MILL_STONE_MODEL = ResourceLocation.fromNamespaceAndPath(FoodCraft.MOD_ID, "block/mill_stone");
    private final ItemRenderer itemRenderer;

    public MillBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(
        MillBlockEntity blockEntity,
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

        float angle = Mth.rotLerp(partialTick, blockEntity.prevRotationAngle, blockEntity.rotationAngle);

        poseStack.pushPose();
        poseStack.translate(0.5, 0.0, 0.5);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - facing.toYRot()));
        poseStack.mulPose(Axis.YP.rotationDegrees(-angle));
        poseStack.translate(-0.5, 0.0, -0.5);

        MachineRenderHelper.renderStandaloneModel(
            MILL_STONE_MODEL,
            poseStack,
            bufferSource,
            packedLight,
            packedOverlay,
            RenderType.cutout()
        );

        ItemStack ingredient = blockEntity.inventory.getStackInSlot(1);
        if (!ingredient.isEmpty()) {
            poseStack.pushPose();
            poseStack.translate(0.40, 15.12F / 16.0F, 0.50);
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            poseStack.scale(0.32F, 0.32F, 0.32F);
            itemRenderer.renderStatic(
                ingredient,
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
