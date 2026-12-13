package dev.lasm.foodcraft.client;

import dev.lasm.foodcraft.FoodCraft;
import dev.lasm.foodcraft.client.renderer.ChoppingBoardRenderer;
import dev.lasm.foodcraft.init.ModBlockEntityTypes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(value = Dist.CLIENT, modid = FoodCraft.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public class ClientRendererEvents {
    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntityTypes.CHOPPING_BOARD.get(), ChoppingBoardRenderer::new);
    }
}
