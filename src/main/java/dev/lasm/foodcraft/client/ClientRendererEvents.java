package dev.lasm.foodcraft.client;

import dev.lasm.foodcraft.FoodCraft;
import dev.lasm.foodcraft.client.renderer.BeverageMakingBlockEntityRenderer;
import dev.lasm.foodcraft.client.renderer.BrewBarrelBlockEntityRenderer;
import dev.lasm.foodcraft.client.renderer.ChoppingBoardRenderer;
import dev.lasm.foodcraft.client.renderer.FryingPanBlockEntityRenderer;
import dev.lasm.foodcraft.client.renderer.MillBlockEntityRenderer;
import dev.lasm.foodcraft.client.renderer.PanBlockEntityRenderer;
import dev.lasm.foodcraft.client.renderer.PotBlockEntityRenderer;
import dev.lasm.foodcraft.client.renderer.PressureCookerBlockEntityRenderer;
import dev.lasm.foodcraft.init.ModBlockEntityTypes;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;

@EventBusSubscriber(value = Dist.CLIENT, modid = FoodCraft.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public class ClientRendererEvents {
    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntityTypes.CHOPPING_BOARD.get(), ChoppingBoardRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntityTypes.MILL.get(), MillBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntityTypes.FRYING_PAN.get(), FryingPanBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntityTypes.PAN.get(), PanBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntityTypes.POT.get(), PotBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntityTypes.PRESSURE_COOKER.get(), PressureCookerBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntityTypes.BREW_BARREL.get(), BrewBarrelBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntityTypes.BEVERAGE_MAKING.get(), BeverageMakingBlockEntityRenderer::new);
    }

    @SubscribeEvent
    public static void registerAdditionalModels(ModelEvent.RegisterAdditional event) {
        event.register(ModelResourceLocation.standalone(MillBlockEntityRenderer.MILL_STONE_MODEL));
        event.register(ModelResourceLocation.standalone(PressureCookerBlockEntityRenderer.LID_MODEL));
        event.register(ModelResourceLocation.standalone(PressureCookerBlockEntityRenderer.VALVE_MODEL));
    }
}
