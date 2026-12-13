package dev.lasm.foodcraft.datagen;

import dev.lasm.foodcraft.init.ModItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class ItemModelGen extends ItemModelProvider {

    public ItemModelGen(PackOutput output, String modid,
        ExistingFileHelper existingFileHelper) {
        super(output, modid, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        basicItem(ModItems.WINE.get());
        basicItem(ModItems.SPIRIT.get());
        basicItem(ModItems.GRAPE_LIQUEUR.get());
        basicItem(ModItems.LITCHI_LIQUEUR.get());
        basicItem(ModItems.PEACH_LIQUEUR.get());
        basicItem(ModItems.MANGO_LIQUEUR.get());
        basicItem(ModItems.LEMON_LIQUEUR.get());
        basicItem(ModItems.POMEGRANATE_LIQUEUR.get());
        basicItem(ModItems.APPLE_LIQUEUR.get());
        basicItem(ModItems.GOLDEN_GRAPE_LIQUEUR.get());
        basicItem(ModItems.GOLDEN_APPLE_LIQUEUR.get());

        handheldItem(ModItems.IRON_KNIFE.get());
        handheldItem(ModItems.GOLD_KNIFE.get());
        handheldItem(ModItems.DIAMOND_KNIFE.get());
        handheldItem(ModItems.EMERALD_KNIFE.get());

        basicItem(ModItems.BAMBOO_CHOPSTICKS.get());
        basicItem(ModItems.WOODEN_CHOPSTICKS.get());
        basicItem(ModItems.WOODEN_SPATULA.get());
        basicItem(ModItems.PIZZA_SLICE.get());
        basicItem(ModItems.DUMPLING_PLATTER.get());
        basicItem(ModItems.BRAISED_PORK_FEAST.get());

        basicItem(ModItems.STEAMED_FISH_SERVING.get());
        basicItem(ModItems.BOILED_FISH_WITH_PICKLED_CABBAGE_SERVING.get());
        basicItem(ModItems.SPICY_FISH_SERVING.get());
        basicItem(ModItems.BOILED_BEEF_SERVING.get());
        basicItem(ModItems.SLICED_COLD_CHICKEN_SERVING.get());
        basicItem(ModItems.SCALLION_CHICKEN_SERVING.get());
        basicItem(ModItems.CHICKEN_WITH_CHILI_SAUCE_SERVING.get());
        basicItem(ModItems.PEPPERY_CHICKEN_SERVING.get());
        basicItem(ModItems.MUSHROOM_CHICKEN_SOUP_SERVING.get());
        basicItem(ModItems.BRAISED_PORK_SERVING.get());
    }
}
