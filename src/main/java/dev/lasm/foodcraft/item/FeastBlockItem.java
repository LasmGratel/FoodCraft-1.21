package dev.lasm.foodcraft.item;

import dev.lasm.foodcraft.block.FeastBlock;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;

public class FeastBlockItem extends BlockItem {
    public FeastBlockItem(Block block, Properties properties) {
        super(block, properties.stacksTo(1));
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context, @NotNull List<Component> tooltipComponents, @NotNull TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
        if (getBlock() instanceof FeastBlock feast) {
            tooltipComponents.add(Component.translatable("tooltip.foodcraft.feast.servings", feast.getMaxServings()).withStyle(ChatFormatting.GRAY));
            if (feast.allowsKnifeSlicing()) {
                tooltipComponents.add(Component.translatable("tooltip.foodcraft.feast.eat_pizza").withStyle(ChatFormatting.DARK_AQUA));
            } else if (feast.allowsHandEating()) {
                tooltipComponents.add(Component.translatable("tooltip.foodcraft.feast.eat_platter").withStyle(ChatFormatting.DARK_AQUA));
            } else {
                tooltipComponents.add(Component.translatable("tooltip.foodcraft.feast.eat_chopsticks_or_bowl").withStyle(ChatFormatting.DARK_AQUA));
            }
            if (feast.isRiceCompanion()) {
                tooltipComponents.add(Component.translatable("tooltip.foodcraft.feast.rice_companion").withStyle(ChatFormatting.GOLD));
            }
        }
    }
}
