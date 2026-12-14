package dev.lasm.foodcraft.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.lasm.foodcraft.FoodCraft;
import dev.lasm.foodcraft.block.BaseMachineBlock;
import dev.lasm.foodcraft.block.entity.PressureCookerBlockEntity;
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
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.NotNull;

public class PressureCookerBlockEntityRenderer implements BlockEntityRenderer<PressureCookerBlockEntity> {
    public static final ResourceLocation LID_MODEL = ResourceLocation.fromNamespaceAndPath(FoodCraft.MOD_ID, "block/pressure_cooker_lid");
    public static final ResourceLocation VALVE_MODEL = ResourceLocation.fromNamespaceAndPath(FoodCraft.MOD_ID, "block/pressure_cooker_valve");

    private final ItemRenderer itemRenderer;

    public PressureCookerBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(
        PressureCookerBlockEntity blockEntity,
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
        long gameTime = blockEntity.getLevel() != null ? blockEntity.getLevel().getGameTime() : 0L;

        poseStack.pushPose();
        poseStack.translate(0.5, 0.0, 0.5);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - facing.toYRot()));
        poseStack.translate(-0.5, 0.0, -0.5);

        if (blockEntity.lidClosed) {
            MachineRenderHelper.renderStandaloneModel(
                LID_MODEL,
                poseStack,
                bufferSource,
                packedLight,
                packedOverlay,
                RenderType.cutout()
            );

            poseStack.pushPose();
            if (lit) {
                float wobble = Mth.sin((gameTime + partialTick) * 1.4F);
                poseStack.translate(0.5, Math.abs(wobble) * 0.025F, 0.5);
                poseStack.mulPose(Axis.ZP.rotationDegrees(wobble * 6.0F));
                poseStack.translate(-0.5, 0.0, -0.5);
            }
            MachineRenderHelper.renderStandaloneModel(
                VALVE_MODEL,
                poseStack,
                bufferSource,
                packedLight,
                packedOverlay,
                RenderType.cutout()
            );
            poseStack.popPose();
        } else {
            FluidStack water = blockEntity.fluidTank.getFluid();
            float fillRatio = water.isEmpty()
                ? 0.0F
                : Mth.clamp((float) water.getAmount() / blockEntity.fluidTank.getCapacity(), 0.0F, 1.0F);
            float waterY = Mth.lerp(fillRatio, 2.4F / 16.0F, 9.5F / 16.0F);

            if (!water.isEmpty()) {
                MachineRenderHelper.renderFluidSurface(
                    poseStack,
                    bufferSource,
                    water,
                    2.55F / 16.0F,
                    2.55F / 16.0F,
                    13.45F / 16.0F,
                    13.45F / 16.0F,
                    waterY,
                    0.82F,
                    packedLight
                );
            }

            float itemY = !water.isEmpty() ? waterY + 0.02F : 2.3F / 16.0F;
            for (int i = 0; i < 3; i++) {
                ItemStack stack = blockEntity.inventory.getStackInSlot(i);
                if (stack.isEmpty()) {
                    continue;
                }
                float angle = Mth.TWO_PI * i / 3.0F;
                float x = 0.5F + Mth.cos(angle) * 0.14F;
                float z = 0.5F + Mth.sin(angle) * 0.14F;

                poseStack.pushPose();
                poseStack.translate(x, itemY, z);
                poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
                poseStack.mulPose(Axis.ZP.rotationDegrees(i * 22.0F));
                poseStack.scale(0.35F, 0.35F, 0.35F);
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
