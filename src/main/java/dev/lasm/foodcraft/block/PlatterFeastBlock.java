package dev.lasm.foodcraft.block;

import java.util.function.Supplier;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import org.jetbrains.annotations.Nullable;

public class PlatterFeastBlock extends FeastBlock {
    public static final IntegerProperty PLATTER_SERVINGS = IntegerProperty.create("servings", 0, 6);

    public PlatterFeastBlock(
        Properties properties,
        Supplier<FoodProperties> servingFood,
        @Nullable Supplier<Item> servingItem,
        @Nullable Supplier<Item> particleItem,
        boolean riceCompanion,
        boolean allowsHandEating,
        boolean allowsKnifeSlicing,
        FeastShape shapeStyle
    ) {
        super(properties, servingFood, servingItem, particleItem, riceCompanion, allowsHandEating, allowsKnifeSlicing, shapeStyle);
    }

    @Override
    public IntegerProperty getServingsProperty() {
        return PLATTER_SERVINGS;
    }

    @Override
    public int getMaxServings() {
        return 6;
    }
}
