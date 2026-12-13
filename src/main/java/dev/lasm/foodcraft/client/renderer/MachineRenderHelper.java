package dev.lasm.foodcraft.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;
import org.joml.Matrix4f;

public final class MachineRenderHelper {
    private MachineRenderHelper() {
    }

    public static void renderFluidSurface(
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        FluidStack fluid,
        float minX,
        float minZ,
        float maxX,
        float maxZ,
        float y,
        float alpha,
        int packedLight
    ) {
        if (fluid.isEmpty()) {
            return;
        }

        IClientFluidTypeExtensions ext = IClientFluidTypeExtensions.of(fluid.getFluid());
        ResourceLocation stillTex = ext.getStillTexture(fluid);
        if (stillTex == null) {
            return;
        }

        TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(stillTex);
        int tint = ext.getTintColor(fluid);
        float r = ((tint >> 16) & 0xFF) / 255.0F;
        float g = ((tint >> 8) & 0xFF) / 255.0F;
        float b = (tint & 0xFF) / 255.0F;
        float tintA = ((tint >> 24) & 0xFF) / 255.0F;
        float a = tintA > 0.0F ? tintA * alpha : alpha;

        renderTintedSurface(poseStack, bufferSource, sprite, minX, minZ, maxX, maxZ, y, r, g, b, a, packedLight);
    }

    public static void renderTintedSurface(
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        TextureAtlasSprite sprite,
        float minX,
        float minZ,
        float maxX,
        float maxZ,
        float y,
        float r,
        float g,
        float b,
        float a,
        int packedLight
    ) {
        VertexConsumer consumer = bufferSource.getBuffer(RenderType.translucent());
        Matrix4f matrix = poseStack.last().pose();

        float u0 = sprite.getU(minX);
        float u1 = sprite.getU(maxX);
        float v0 = sprite.getV(minZ);
        float v1 = sprite.getV(maxZ);

        consumer.addVertex(matrix, minX, y, maxZ).setColor(r, g, b, a).setUv(u0, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight).setNormal(0.0F, 1.0F, 0.0F);
        consumer.addVertex(matrix, maxX, y, maxZ).setColor(r, g, b, a).setUv(u1, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight).setNormal(0.0F, 1.0F, 0.0F);
        consumer.addVertex(matrix, maxX, y, minZ).setColor(r, g, b, a).setUv(u1, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight).setNormal(0.0F, 1.0F, 0.0F);
        consumer.addVertex(matrix, minX, y, minZ).setColor(r, g, b, a).setUv(u0, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight).setNormal(0.0F, 1.0F, 0.0F);
    }

    public static void renderStandaloneModel(
        ResourceLocation modelLoc,
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        int packedLight,
        int packedOverlay,
        RenderType renderType
    ) {
        Minecraft mc = Minecraft.getInstance();
        BakedModel model = mc.getModelManager().getModel(ModelResourceLocation.standalone(modelLoc));
        mc.getBlockRenderer().getModelRenderer().renderModel(
            poseStack.last(),
            bufferSource.getBuffer(renderType),
            null,
            model,
            1.0F, 1.0F, 1.0F,
            packedLight,
            packedOverlay
        );
    }
}
