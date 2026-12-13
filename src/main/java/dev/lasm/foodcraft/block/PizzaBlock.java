package dev.lasm.foodcraft.block;

import java.util.function.Supplier;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

public class PizzaBlock extends FeastBlock {
    public PizzaBlock(
        Properties properties,
        Supplier<FoodProperties> servingFood,
        @Nullable Supplier<Item> servingItem
    ) {
        super(properties, servingFood, servingItem, servingItem, false, true, true, FeastShape.PIZZA);
    }

    @Override
    protected boolean shouldDropEmptyBowl() {
        return false;
    }

    @Override
    protected boolean removeWhenZero() {
        return true;
    }
}
