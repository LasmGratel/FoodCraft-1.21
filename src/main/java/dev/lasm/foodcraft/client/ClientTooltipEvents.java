package dev.lasm.foodcraft.client;

import dev.lasm.foodcraft.FoodCraft;
import dev.lasm.foodcraft.init.ModTags;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@EventBusSubscriber(value = Dist.CLIENT, modid = FoodCraft.MOD_ID)
public class ClientTooltipEvents {
    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) {
            return;
        }
        List<Component> tags = new ArrayList<>();
        if (stack.is(ModTags.STAPLE_FOODS)) {
            tags.add(Component.translatable("tooltip.foodcraft.tag.staple").withStyle(ChatFormatting.GOLD));
        }
        if (stack.is(ModTags.COOLING_DRINKS)) {
            tags.add(Component.translatable("tooltip.foodcraft.tag.cooling").withStyle(ChatFormatting.AQUA));
        }
        if (stack.is(ModTags.SOBERING_DRINKS)) {
            tags.add(Component.translatable("tooltip.foodcraft.tag.sobering").withStyle(ChatFormatting.GREEN));
        }
        if (stack.is(ModTags.BAR_SNACKS)) {
            tags.add(Component.translatable("tooltip.foodcraft.tag.bar_snack").withStyle(ChatFormatting.LIGHT_PURPLE));
        }

        if (!tags.isEmpty()) {
            for (Component tag : tags) {
                event.getToolTip().add(tag);
            }
        }
    }
}
