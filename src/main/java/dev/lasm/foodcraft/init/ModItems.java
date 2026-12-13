package dev.lasm.foodcraft.init;

import dev.lasm.foodcraft.FoodCraft;
import dev.lasm.foodcraft.item.ChopsticksItem;
import dev.lasm.foodcraft.item.DrinkItem;
import dev.lasm.foodcraft.item.FeastBlockItem;
import dev.lasm.foodcraft.item.SpatulaItem;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.NotNull;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FoodCraft.MOD_ID);
    public static final DeferredItem<Item> RICE_PORRIDGE;

    public static final DeferredItem<Item> IRON_KNIFE;
    public static final DeferredItem<Item> GOLD_KNIFE;
    public static final DeferredItem<Item> DIAMOND_KNIFE;
    public static final DeferredItem<Item> EMERALD_KNIFE;
    public static final DeferredItem<Item> WRENCH;
    public static final DeferredItem<Item> BAMBOO_CHOPSTICKS;
    public static final DeferredItem<Item> WOODEN_CHOPSTICKS;
    public static final DeferredItem<Item> WOODEN_SPATULA;

     // Plants
    public static final DeferredItem<BlockItem> CORN;
    public static final DeferredItem<BlockItem> CUCUMBER;
    public static final DeferredItem<BlockItem> EGGPLANT;
    public static final DeferredItem<BlockItem> FACING_HEAVEN_PEPPER;
    public static final DeferredItem<BlockItem> GREEN_PEPPER;
    public static final DeferredItem<BlockItem> PEANUT;
    public static final DeferredItem<BlockItem> RICE;
    public static final DeferredItem<BlockItem> STICKY_RICE;
    public static final DeferredItem<BlockItem> SWEET_POTATO;
    public static final DeferredItem<BlockItem> TOMATO;
    public static final DeferredItem<BlockItem> WHITE_RADISH;
    public static final DeferredItem<BlockItem> CABBAGE;
    public static final DeferredItem<BlockItem> STRAWBERRY;
    public static final DeferredItem<BlockItem> MUNG_BEAN;
    public static final DeferredItem<BlockItem> SOYBEAN;
    public static final DeferredItem<BlockItem> ADZUKI_BEAN;
    public static final DeferredItem<BlockItem> GRAPE;
    public static final DeferredItem<Item> GRAPEFRUIT;
    public static final DeferredItem<Item> CHERRY;
    public static final DeferredItem<Item> COCONUT;
    public static final DeferredItem<Item> BANANA;
    public static final DeferredItem<Item> PEACH;
    public static final DeferredItem<Item> PERSIMMON;
    public static final DeferredItem<Item> POMEGRANATE;
    public static final DeferredItem<Item> HAWTHORN;
    public static final DeferredItem<Item> LOQUAT;
    public static final DeferredItem<Item> LEMON;
    public static final DeferredItem<Item> PAPAYA;
    public static final DeferredItem<Item> LONGAN;
    public static final DeferredItem<Item> MANGO;
    public static final DeferredItem<Item> LITCHI;
    public static final DeferredItem<Item> PEAR;
    public static final DeferredItem<Item> ORANGE;
    public static final DeferredItem<Item> DATE;
    public static final DeferredItem<BlockItem> GREEN_ONION;

    public static final DeferredItem<Item> GRAPEFRUIT_JUICE;
    public static final DeferredItem<Item> CHERRY_JUICE;
    public static final DeferredItem<Item> COCONUT_JUICE;
    public static final DeferredItem<Item> BANANA_JUICE;
    public static final DeferredItem<Item> PEACH_JUICE;
    public static final DeferredItem<Item> PERSIMMON_JUICE;
    public static final DeferredItem<Item> POMEGRANATE_JUICE;
    public static final DeferredItem<Item> HAWTHORN_JUICE;
    public static final DeferredItem<Item> LOQUAT_JUICE;
    public static final DeferredItem<Item> LEMON_JUICE;
    public static final DeferredItem<Item> PAPAYA_JUICE;
    public static final DeferredItem<Item> LONGAN_JUICE;
    public static final DeferredItem<Item> MANGO_JUICE;
    public static final DeferredItem<Item> LITCHI_JUICE;
    public static final DeferredItem<Item> PEAR_JUICE;
    public static final DeferredItem<Item> ORANGE_JUICE;
    public static final DeferredItem<Item> DATE_JUICE;
    public static final DeferredItem<Item> STRAWBERRY_JUICE;
    public static final DeferredItem<Item> GRAPE_JUICE;

    public static final DeferredItem<Item> ORIGINAL_ICE_CREAM;
    public static final DeferredItem<Item> GRAPEFRUIT_ICE_CREAM;
    public static final DeferredItem<Item> CHERRY_ICE_CREAM;
    public static final DeferredItem<Item> COCONUT_ICE_CREAM;
    public static final DeferredItem<Item> BANANA_ICE_CREAM;
    public static final DeferredItem<Item> PEACH_ICE_CREAM;
    public static final DeferredItem<Item> PERSIMMON_ICE_CREAM;
    public static final DeferredItem<Item> POMEGRANATE_ICE_CREAM;
    public static final DeferredItem<Item> HAWTHORN_ICE_CREAM;
    public static final DeferredItem<Item> LOQUAT_ICE_CREAM;
    public static final DeferredItem<Item> LEMON_ICE_CREAM;
    public static final DeferredItem<Item> PAPAYA_ICE_CREAM;
    public static final DeferredItem<Item> LONGAN_ICE_CREAM;
    public static final DeferredItem<Item> MANGO_ICE_CREAM;
    public static final DeferredItem<Item> LITCHI_ICE_CREAM;
    public static final DeferredItem<Item> PEAR_ICE_CREAM;
    public static final DeferredItem<Item> ORANGE_ICE_CREAM;
    public static final DeferredItem<Item> DATE_ICE_CREAM;
    public static final DeferredItem<Item> STRAWBERRY_ICE_CREAM;
    public static final DeferredItem<Item> GRAPE_ICE_CREAM;

    public static final DeferredItem<Item> GRAPEFRUIT_JAM;
    public static final DeferredItem<Item> CHERRY_JAM;
    public static final DeferredItem<Item> COCONUT_JAM;
    public static final DeferredItem<Item> BANANA_JAM;
    public static final DeferredItem<Item> PEACH_JAM;
    public static final DeferredItem<Item> PERSIMMON_JAM;
    public static final DeferredItem<Item> POMEGRANATE_JAM;
    public static final DeferredItem<Item> HAWTHORN_JAM;
    public static final DeferredItem<Item> LOQUAT_JAM;
    public static final DeferredItem<Item> LEMON_JAM;
    public static final DeferredItem<Item> PAPAYA_JAM;
    public static final DeferredItem<Item> LONGAN_JAM;
    public static final DeferredItem<Item> MANGO_JAM;
    public static final DeferredItem<Item> LITCHI_JAM;
    public static final DeferredItem<Item> PEAR_JAM;
    public static final DeferredItem<Item> ORANGE_JAM;
    public static final DeferredItem<Item> DATE_JAM;

    public static final DeferredItem<Item> CHOCOLATE_DUST;
    public static final DeferredItem<Item> IRON_PLATE;
    public static final DeferredItem<Item> PURIFIED_WATER;
    public static final DeferredItem<Item> MILLED_RICE;
    public static final DeferredItem<Item> FLOUR;
    public static final DeferredItem<Item> PEANUT_OIL;
    public static final DeferredItem<Item> CIRCUIT;
    public static final DeferredItem<Item> DOUGH;
    public static final DeferredItem<Item> DUMPLING_MEAT;
    public static final DeferredItem<Item> SALT;
    public static final DeferredItem<Item> SOY_SAUCE;
    public static final DeferredItem<Item> VINEGAR;
    public static final DeferredItem<Item> POTATO_SLICED;
    public static final DeferredItem<Item> POTATO_SHREDDED;
    public static final DeferredItem<Item> PIXIAN_WATERCRESS;
    public static final DeferredItem<Item> STARCHES;
    public static final DeferredItem<Item> ZONGYE;
    public static final DeferredItem<Item> CURRY;
    public static final DeferredItem<Item> STICKY_RICE_FLOUR;
    public static final DeferredItem<Item> STICKY_RICE_DOUGH;
    public static final DeferredItem<Item> PEANUT_TANGYUAN_STUFFING;
    public static final DeferredItem<Item> CHICKEN_LARGE;
    public static final DeferredItem<Item> CHICKEN_MEDIUM;
    public static final DeferredItem<Item> CHICKEN_SMALL;
    public static final DeferredItem<Item> TOFU_SHREDDED;
    public static final DeferredItem<Item> CARROT_SHREDDED;
    public static final DeferredItem<Item> DOUGH_SHREDDED;
    public static final DeferredItem<Item> LAWEI_FLAVOR;
    public static final DeferredItem<Item> WHITE_RADISH_SHREDDED;
    public static final DeferredItem<Item> RED_BEAN_PASTE;
    public static final DeferredItem<Item> JINKELA;
    public static final DeferredItem<Item> OVERCOOKED_FOOD;

    public static final DeferredItem<Item> EGG_CUSTARD;
    public static final DeferredItem<Item> MUSHROOM_EGG_SOUP;
    public static final DeferredItem<BlockItem> MUSHROOM_CHICKEN_SOUP;
    public static final DeferredItem<Item> NOODLES;
    public static final DeferredItem<Item> CROSSING_BRIDGE_NOODLES;
    public static final DeferredItem<Item> PASTA;
    public static final DeferredItem<Item> PRESERVED_EGG_PORRIDGE;
    public static final DeferredItem<Item> CHANGFEN;
    public static final DeferredItem<Item> LABA_PORRIDGE;
    public static final DeferredItem<Item> TOMATO_FRIED_EGG_RICE;
    public static final DeferredItem<Item> DISANXIAN_RICE;
    public static final DeferredItem<Item> SHREDDED_PORK_RICE;
    public static final DeferredItem<Item> KUNG_PAO_CHICKEN_RICE;
    public static final DeferredItem<Item> FRIED_SHREDDED_POTATO_RICE;
    public static final DeferredItem<Item> FISH_HEAD_RICE;
    public static final DeferredItem<Item> MAPO_TOFU_RICE;
    public static final DeferredItem<Item> PORK_BRAISED_IN_BROWN_SAUCE_RICE;
    public static final DeferredItem<Item> TWICE_COOKED_PORK_SLICES_RICE;
    public static final DeferredItem<Item> ORLEAN_CHICKEN_WINGS_RICE;
    public static final DeferredItem<BlockItem> SLICED_COLD_CHICKEN;
    public static final DeferredItem<BlockItem> SCALLION_CHICKEN;
    public static final DeferredItem<BlockItem> CHICKEN_WITH_CHILI_SAUCE;
    public static final DeferredItem<BlockItem> PEPPERY_CHICKEN;
    public static final DeferredItem<BlockItem> STEAMED_FISH;
    public static final DeferredItem<BlockItem> SPICY_FISH;
    public static final DeferredItem<BlockItem> BOILED_FISH_WITH_PICKLED_CABBAGE;
    public static final DeferredItem<Item> COKE_CHICKEN_RICE;
    public static final DeferredItem<Item> CURRY_RICE;
    public static final DeferredItem<BlockItem> BOILED_BEEF;
    public static final DeferredItem<Item> PORK_FRIED_PASTA;
    public static final DeferredItem<Item> BEEF_FRIED_PASTA;
    public static final DeferredItem<Item> CHICKEN_FRIED_PASTA;
    public static final DeferredItem<Item> JAPANESE_TOFU_RICE;
    public static final DeferredItem<Item> GOLDEN_GRAPE;
    public static final DeferredItem<Item> COOKED_RICE;
    public static final DeferredItem<Item> CHICKEN_LEG;
    public static final DeferredItem<Item> CHICKEN_WING;
    public static final DeferredItem<Item> POACHED_EGG;
    public static final DeferredItem<Item> PANCAKES;
    public static final DeferredItem<Item> DUMPLING;
    public static final DeferredItem<Item> FRIED_DUMPLING;
    public static final DeferredItem<Item> CHOCOLATE_BAR;
    public static final DeferredItem<Item> TOFU;
    public static final DeferredItem<Item> DEHYDRATED_TOFU;
    public static final DeferredItem<Item> FRIED_POTATO_CHIPS;
    public static final DeferredItem<Item> ZONGZI;
    public static final DeferredItem<Item> TANGYUAN;
    public static final DeferredItem<Item> FRIED_CHICKEN;
    public static final DeferredItem<Item> FRENCH_FRIES;
    public static final DeferredItem<Item> ORLEAN_CHICKEN_WINGS;
    public static final DeferredItem<Item> POPCORN_CHICKEN;
    public static final DeferredItem<Item> ORIGINAL_CHICKEN;
    public static final DeferredItem<Item> DOUGH_TWIST;
    public static final DeferredItem<Item> NIANGAO;
    public static final DeferredItem<Item> CHUNJUAN;
    public static final DeferredItem<Item> FRIED_TOFU;
    public static final DeferredItem<Item> FRIED_NIANGAO;
    public static final DeferredItem<Item> POTATO_CHIPS;
    public static final DeferredItem<Item> FRIED_BREAD;
    public static final DeferredItem<Item> FRIED_CHUNJUAN;
    public static final DeferredItem<Item> FRIED_DOUGH_TWIST;
    public static final DeferredItem<Item> FRIED_CHICKEN_LEG;
    public static final DeferredItem<Item> MOONCAKE;
    public static final DeferredItem<Item> STEAMED_BUNS;
    public static final DeferredItem<Item> SAUERKRAUT_CAKE;
    public static final DeferredItem<Item> YOUTIAO;
    public static final DeferredItem<Item> CHILI_TOFU_STRIP;
    public static final DeferredItem<Item> WALNUT_SHORTBREAD;
    public static final DeferredItem<Item> AICI;
    public static final DeferredItem<Item> CIBA;
    public static final DeferredItem<Item> SAUSAGE;
    public static final DeferredItem<Item> HOT_DOG;
    public static final DeferredItem<Item> BOLONGNA;
    public static final DeferredItem<Item> BACON;
    public static final DeferredItem<Item> FRIED_SAUSAGE;
    public static final DeferredItem<Item> CHEESE;
    public static final DeferredItem<BlockItem> PIZZA;
    public static final DeferredItem<BlockItem> DUMPLING_PLATTER;
    public static final DeferredItem<BlockItem> BRAISED_PORK_FEAST;
    public static final DeferredItem<Item> HAMBURGER;

    // Feast single-serving items
    public static final DeferredItem<Item> STEAMED_FISH_SERVING;
    public static final DeferredItem<Item> BOILED_FISH_WITH_PICKLED_CABBAGE_SERVING;
    public static final DeferredItem<Item> SPICY_FISH_SERVING;
    public static final DeferredItem<Item> BOILED_BEEF_SERVING;
    public static final DeferredItem<Item> SLICED_COLD_CHICKEN_SERVING;
    public static final DeferredItem<Item> SCALLION_CHICKEN_SERVING;
    public static final DeferredItem<Item> CHICKEN_WITH_CHILI_SAUCE_SERVING;
    public static final DeferredItem<Item> PEPPERY_CHICKEN_SERVING;
    public static final DeferredItem<Item> MUSHROOM_CHICKEN_SOUP_SERVING;
    public static final DeferredItem<Item> BRAISED_PORK_SERVING;
    public static final DeferredItem<Item> PIZZA_SLICE;
    public static final DeferredItem<Item> SQUID_MEAT;
    public static final DeferredItem<Item> COOKED_SQUID_MEAT;
    public static final DeferredItem<Item> SQUID_SLICE;
    public static final DeferredItem<Item> COOKED_SWEET_POTATO;
    public static final DeferredItem<Item> COOKED_CORN;
    public static final DeferredItem<Item> POPCORN;
    public static final DeferredItem<Item> COOKIE;
    public static final DeferredItem<Item> SMILEY_COOKIE;
    public static final DeferredItem<Item> SOYMILK;
    public static final DeferredItem<Item> HOT_CHOCOLATE;
    public static final DeferredItem<Item> CHOCOLATE_MILK;
    public static final DeferredItem<Item> CARROT_JUICE;
    public static final DeferredItem<Item> APPLE_JUICE;
    public static final DeferredItem<Item> GOLDEN_GRAPE_JUICE;
    public static final DeferredItem<Item> GOLDEN_APPLE_JUICE;
    public static final DeferredItem<Item> SOYBEAN_MILK;
    public static final DeferredItem<Item> COLA;
    public static final DeferredItem<Item> FANTA;
    public static final DeferredItem<Item> SPRITE;
    public static final DeferredItem<Item> MELON_JUICE;
    public static final DeferredItem<Item> TEA;
    public static final DeferredItem<Item> MILK_TEA;
    public static final DeferredItem<Item> COFFEE;
    public static final DeferredItem<Item> SUGAR_WITH_WATER;
    public static final DeferredItem<Item> COCONUT_JUICE_MILK;

    public static final DeferredItem<Item> WINE;
    public static final DeferredItem<Item> SPIRIT;
    public static final DeferredItem<Item> GRAPE_LIQUEUR;
    public static final DeferredItem<Item> LITCHI_LIQUEUR;
    public static final DeferredItem<Item> PEACH_LIQUEUR;
    public static final DeferredItem<Item> MANGO_LIQUEUR;
    public static final DeferredItem<Item> LEMON_LIQUEUR;
    public static final DeferredItem<Item> POMEGRANATE_LIQUEUR;
    public static final DeferredItem<Item> APPLE_LIQUEUR;
    public static final DeferredItem<Item> GOLDEN_GRAPE_LIQUEUR;
    public static final DeferredItem<Item> GOLDEN_APPLE_LIQUEUR;

    public static final DeferredItem<BlockItem> MACHINE_CASING;
    public static final DeferredItem<BlockItem> PRESSURE_COOKER;
    public static final DeferredItem<BlockItem> POT;
    public static final DeferredItem<BlockItem> STOVE;
    public static final DeferredItem<BlockItem> BEVERAGE_MAKING;
    public static final DeferredItem<BlockItem> BREW_BARREL;
    public static final DeferredItem<BlockItem> CHOPPING_BOARD;
    public static final DeferredItem<BlockItem> FRYING_PAN;
    public static final DeferredItem<BlockItem> PAN;
    public static final DeferredItem<BlockItem> MILL;

    public static final DeferredItem<BlockItem> GRAPEFRUIT_SAPLING;
    public static final DeferredItem<BlockItem> CHERRY_SAPLING;
    public static final DeferredItem<BlockItem> COCONUT_SAPLING;
    public static final DeferredItem<BlockItem> BANANA_SAPLING;
    public static final DeferredItem<BlockItem> PEACH_SAPLING;
    public static final DeferredItem<BlockItem> PERSIMMON_SAPLING;
    public static final DeferredItem<BlockItem> POMEGRANATE_SAPLING;
    public static final DeferredItem<BlockItem> HAWTHORN_SAPLING;
    public static final DeferredItem<BlockItem> LOQUAT_SAPLING;
    public static final DeferredItem<BlockItem> LEMON_SAPLING;
    public static final DeferredItem<BlockItem> PAPAYA_SAPLING;
    public static final DeferredItem<BlockItem> LONGAN_SAPLING;
    public static final DeferredItem<BlockItem> MANGO_SAPLING;
    public static final DeferredItem<BlockItem> LITCHI_SAPLING;
    public static final DeferredItem<BlockItem> PEAR_SAPLING;
    public static final DeferredItem<BlockItem> ORANGE_SAPLING;
    public static final DeferredItem<BlockItem> DATE_SAPLING;

    public static Item.Properties foodItem(FoodProperties food) {
        return (new Item.Properties()).food(food);
    }

    public static Item.Properties miscItem() {
        return (new Item.Properties());
    }

    public static DeferredItem<BlockItem> blockItem(Holder<Block> block) {
        return ITEMS.registerSimpleBlockItem(block);
    }

    public static DeferredItem<BlockItem> blockItem(Holder<Block> block, Item.Properties properties) {
        return ITEMS.registerSimpleBlockItem(block, properties);
    }

    public static DeferredItem<BlockItem> feastBlockItem(Holder<Block> block) {
        return ITEMS.register(block.unwrapKey().orElseThrow().location().getPath(),
            () -> new FeastBlockItem(block.value(), new Item.Properties()));
    }

    public static Item.Properties servingItem(FoodProperties food) {
        return new Item.Properties().food(food).stacksTo(16);
    }

    public static Item.Properties knifeItem(Tier tier) {
        return (new Item.Properties()).attributes(DiggerItem.createAttributes(tier, 0.5F, -2.0F));
    }

    static {
        RICE_PORRIDGE = ITEMS.register("rice_porridge", () -> new Item(foodItem(FoodValues.RICE_PORRIDGE)));
        IRON_KNIFE = ITEMS.register("iron_knife", () -> new DiggerItem(Tiers.IRON, ModTags.MINEABLE_WITH_KNIFE, knifeItem(Tiers.IRON)));
        GOLD_KNIFE = ITEMS.register("gold_knife", () -> new DiggerItem(Tiers.GOLD, ModTags.MINEABLE_WITH_KNIFE, knifeItem(Tiers.IRON)));
        DIAMOND_KNIFE = ITEMS.register("diamond_knife", () -> new DiggerItem(Tiers.DIAMOND, ModTags.MINEABLE_WITH_KNIFE, knifeItem(Tiers.DIAMOND)));
        EMERALD_KNIFE = ITEMS.register("emerald_knife", () -> new DiggerItem(Tiers.NETHERITE, ModTags.MINEABLE_WITH_KNIFE, knifeItem(Tiers.NETHERITE)));

        CORN = blockItem(ModBlocks.CORN, foodItem(FoodValues.PLANT));
        CUCUMBER = blockItem(ModBlocks.CUCUMBER, foodItem(FoodValues.PLANT));
        EGGPLANT = blockItem(ModBlocks.EGGPLANT, foodItem(FoodValues.PLANT));
        FACING_HEAVEN_PEPPER = blockItem(ModBlocks.FACING_HEAVEN_PEPPER, foodItem(FoodValues.PLANT));
        GREEN_PEPPER = blockItem(ModBlocks.GREEN_PEPPER, foodItem(FoodValues.PLANT));
        PEANUT = blockItem(ModBlocks.PEANUT, foodItem(FoodValues.PLANT));
        RICE = blockItem(ModBlocks.RICE, foodItem(FoodValues.PLANT));
        STICKY_RICE = blockItem(ModBlocks.STICKY_RICE, foodItem(FoodValues.PLANT));
        SWEET_POTATO = blockItem(ModBlocks.SWEET_POTATO, foodItem(FoodValues.PLANT));
        TOMATO = blockItem(ModBlocks.TOMATO, foodItem(FoodValues.PLANT));
        WHITE_RADISH = blockItem(ModBlocks.WHITE_RADISH, foodItem(FoodValues.PLANT));
        CABBAGE = blockItem(ModBlocks.CABBAGE, foodItem(FoodValues.PLANT));
        MUNG_BEAN = blockItem(ModBlocks.MUNG_BEAN, foodItem(FoodValues.PLANT));
        SOYBEAN = blockItem(ModBlocks.SOYBEAN, foodItem(FoodValues.PLANT));
        ADZUKI_BEAN = blockItem(ModBlocks.ADZUKI_BEAN, foodItem(FoodValues.PLANT));
        GRAPE = blockItem(ModBlocks.GRAPE, foodItem(FoodValues.PLANT));

        GREEN_ONION = blockItem(ModBlocks.GREEN_ONION);

        STRAWBERRY = blockItem(ModBlocks.STRAWBERRY, foodItem(FoodValues.FRUIT));
        GRAPEFRUIT = ITEMS.register("grapefruit", () -> new Item(foodItem(FoodValues.FRUIT)));
        CHERRY = ITEMS.register("cherry", () -> new Item(foodItem(FoodValues.FRUIT)));
        COCONUT = ITEMS.register("coconut", () -> new Item(foodItem(FoodValues.FRUIT)));
        BANANA = ITEMS.register("banana", () -> new Item(foodItem(FoodValues.FRUIT)));
        PEACH = ITEMS.register("peach", () -> new Item(foodItem(FoodValues.FRUIT)));
        PERSIMMON = ITEMS.register("persimmon", () -> new Item(foodItem(FoodValues.FRUIT)));
        POMEGRANATE = ITEMS.register("pomegranate", () -> new Item(foodItem(FoodValues.FRUIT)));
        HAWTHORN = ITEMS.register("hawthorn", () -> new Item(foodItem(FoodValues.FRUIT)));
        LOQUAT = ITEMS.register("loquat", () -> new Item(foodItem(FoodValues.FRUIT)));
        LEMON = ITEMS.register("lemon", () -> new Item(foodItem(FoodValues.FRUIT)));
        PAPAYA = ITEMS.register("papaya", () -> new Item(foodItem(FoodValues.FRUIT)));
        LONGAN = ITEMS.register("longan", () -> new Item(foodItem(FoodValues.FRUIT)));
        MANGO = ITEMS.register("mango", () -> new Item(foodItem(FoodValues.FRUIT)));
        LITCHI = ITEMS.register("litchi", () -> new Item(foodItem(FoodValues.FRUIT)));
        PEAR = ITEMS.register("pear", () -> new Item(foodItem(FoodValues.FRUIT)));
        ORANGE = ITEMS.register("orange", () -> new Item(foodItem(FoodValues.FRUIT)));
        DATE = ITEMS.register("date", () -> new Item(foodItem(FoodValues.FRUIT)));

        ORIGINAL_ICE_CREAM = ITEMS.register("original_ice_cream", () -> new Item(foodItem(FoodValues.ORIGINAL_ICE_CREAM)));
        GRAPEFRUIT_ICE_CREAM = ITEMS.register("grapefruit_ice_cream", () -> new Item(foodItem(FoodValues.FRUIT_ICE_CREAM)));
        CHERRY_ICE_CREAM = ITEMS.register("cherry_ice_cream", () -> new Item(foodItem(FoodValues.FRUIT_ICE_CREAM)));
        COCONUT_ICE_CREAM = ITEMS.register("coconut_ice_cream", () -> new Item(foodItem(FoodValues.FRUIT_ICE_CREAM)));
        BANANA_ICE_CREAM = ITEMS.register("banana_ice_cream", () -> new Item(foodItem(FoodValues.FRUIT_ICE_CREAM)));
        PEACH_ICE_CREAM = ITEMS.register("peach_ice_cream", () -> new Item(foodItem(FoodValues.FRUIT_ICE_CREAM)));
        PERSIMMON_ICE_CREAM = ITEMS.register("persimmon_ice_cream", () -> new Item(foodItem(FoodValues.FRUIT_ICE_CREAM)));
        POMEGRANATE_ICE_CREAM = ITEMS.register("pomegranate_ice_cream", () -> new Item(foodItem(FoodValues.FRUIT_ICE_CREAM)));
        HAWTHORN_ICE_CREAM = ITEMS.register("hawthorn_ice_cream", () -> new Item(foodItem(FoodValues.FRUIT_ICE_CREAM)));
        LOQUAT_ICE_CREAM = ITEMS.register("loquat_ice_cream", () -> new Item(foodItem(FoodValues.FRUIT_ICE_CREAM)));
        LEMON_ICE_CREAM = ITEMS.register("lemon_ice_cream", () -> new Item(foodItem(FoodValues.FRUIT_ICE_CREAM)));
        PAPAYA_ICE_CREAM = ITEMS.register("papaya_ice_cream", () -> new Item(foodItem(FoodValues.FRUIT_ICE_CREAM)));
        LONGAN_ICE_CREAM = ITEMS.register("longan_ice_cream", () -> new Item(foodItem(FoodValues.FRUIT_ICE_CREAM)));
        MANGO_ICE_CREAM = ITEMS.register("mango_ice_cream", () -> new Item(foodItem(FoodValues.FRUIT_ICE_CREAM)));
        LITCHI_ICE_CREAM = ITEMS.register("litchi_ice_cream", () -> new Item(foodItem(FoodValues.FRUIT_ICE_CREAM)));
        PEAR_ICE_CREAM = ITEMS.register("pear_ice_cream", () -> new Item(foodItem(FoodValues.FRUIT_ICE_CREAM)));
        ORANGE_ICE_CREAM = ITEMS.register("orange_ice_cream", () -> new Item(foodItem(FoodValues.FRUIT_ICE_CREAM)));
        DATE_ICE_CREAM = ITEMS.register("date_ice_cream", () -> new Item(foodItem(FoodValues.FRUIT_ICE_CREAM)));
        STRAWBERRY_ICE_CREAM = ITEMS.register("strawberry_ice_cream", () -> new Item(foodItem(FoodValues.FRUIT_ICE_CREAM)));
        GRAPE_ICE_CREAM = ITEMS.register("grape_ice_cream", () -> new Item(foodItem(FoodValues.FRUIT_ICE_CREAM)));

        GRAPEFRUIT_JAM = ITEMS.register("grapefruit_jam", () -> new Item(foodItem(FoodValues.FRUIT_JAM)));
        CHERRY_JAM = ITEMS.register("cherry_jam", () -> new Item(foodItem(FoodValues.FRUIT_JAM)));
        COCONUT_JAM = ITEMS.register("coconut_jam", () -> new Item(foodItem(FoodValues.FRUIT_JAM)));
        BANANA_JAM = ITEMS.register("banana_jam", () -> new Item(foodItem(FoodValues.FRUIT_JAM)));
        PEACH_JAM = ITEMS.register("peach_jam", () -> new Item(foodItem(FoodValues.FRUIT_JAM)));
        PERSIMMON_JAM = ITEMS.register("persimmon_jam", () -> new Item(foodItem(FoodValues.FRUIT_JAM)));
        POMEGRANATE_JAM = ITEMS.register("pomegranate_jam", () -> new Item(foodItem(FoodValues.FRUIT_JAM)));
        HAWTHORN_JAM = ITEMS.register("hawthorn_jam", () -> new Item(foodItem(FoodValues.FRUIT_JAM)));
        LOQUAT_JAM = ITEMS.register("loquat_jam", () -> new Item(foodItem(FoodValues.FRUIT_JAM)));
        LEMON_JAM = ITEMS.register("lemon_jam", () -> new Item(foodItem(FoodValues.FRUIT_JAM)));
        PAPAYA_JAM = ITEMS.register("papaya_jam", () -> new Item(foodItem(FoodValues.FRUIT_JAM)));
        LONGAN_JAM = ITEMS.register("longan_jam", () -> new Item(foodItem(FoodValues.FRUIT_JAM)));
        MANGO_JAM = ITEMS.register("mango_jam", () -> new Item(foodItem(FoodValues.FRUIT_JAM)));
        LITCHI_JAM = ITEMS.register("litchi_jam", () -> new Item(foodItem(FoodValues.FRUIT_JAM)));
        PEAR_JAM = ITEMS.register("pear_jam", () -> new Item(foodItem(FoodValues.FRUIT_JAM)));
        ORANGE_JAM = ITEMS.register("orange_jam", () -> new Item(foodItem(FoodValues.FRUIT_JAM)));
        DATE_JAM = ITEMS.register("date_jam", () -> new Item(foodItem(FoodValues.FRUIT_JAM)));

        CHOCOLATE_DUST = ITEMS.register("chocolate_dust", () -> new Item(miscItem()));
        IRON_PLATE = ITEMS.register("iron_plate", () -> new Item(miscItem()));
        PURIFIED_WATER = ITEMS.register("purified_water", () -> new Item(miscItem()));
        MILLED_RICE = ITEMS.register("milled_rice", () -> new Item(miscItem()));
        FLOUR = ITEMS.register("flour", () -> new Item(miscItem()));
        PEANUT_OIL = ITEMS.register("peanut_oil", () -> new Item(miscItem()));
        CIRCUIT = ITEMS.register("circuit", () -> new Item(miscItem()));
        DOUGH = ITEMS.register("dough", () -> new Item(miscItem()));
        DUMPLING_MEAT = ITEMS.register("dumpling_meat", () -> new Item(miscItem()));
        SALT = ITEMS.register("salt", () -> new Item(miscItem()));
        SOY_SAUCE = ITEMS.register("soy_sauce", () -> new Item(miscItem()));
        VINEGAR = ITEMS.register("vinegar", () -> new Item(miscItem()));
        POTATO_SLICED = ITEMS.register("potato_sliced", () -> new Item(miscItem()));
        POTATO_SHREDDED = ITEMS.register("potato_shredded", () -> new Item(miscItem()));
        PIXIAN_WATERCRESS = ITEMS.register("pixian_watercress", () -> new Item(miscItem()));
        STARCHES = ITEMS.register("starches", () -> new Item(miscItem()));
        ZONGYE = ITEMS.register("zongye", () -> new Item(miscItem()));
        CURRY = ITEMS.register("curry", () -> new Item(miscItem()));
        STICKY_RICE_FLOUR = ITEMS.register("sticky_rice_flour", () -> new Item(miscItem()));
        STICKY_RICE_DOUGH = ITEMS.register("sticky_rice_dough", () -> new Item(miscItem()));
        PEANUT_TANGYUAN_STUFFING = ITEMS.register("peanut_tangyuan_stuffing", () -> new Item(miscItem()));
        CHICKEN_LARGE = ITEMS.register("chicken_large", () -> new Item(miscItem()));
        CHICKEN_MEDIUM = ITEMS.register("chicken_medium", () -> new Item(miscItem()));
        CHICKEN_SMALL = ITEMS.register("chicken_small", () -> new Item(miscItem()));
        TOFU_SHREDDED = ITEMS.register("tofu_shredded", () -> new Item(miscItem()));
        CARROT_SHREDDED = ITEMS.register("carrot_shredded", () -> new Item(miscItem()));
        DOUGH_SHREDDED = ITEMS.register("dough_shredded", () -> new Item(miscItem()));
        LAWEI_FLAVOR = ITEMS.register("lawei_flavor", () -> new Item(miscItem()));
        WHITE_RADISH_SHREDDED = ITEMS.register("white_radish_shredded", () -> new Item(miscItem()));
        RED_BEAN_PASTE = ITEMS.register("red_bean_paste", () -> new Item(miscItem()));
        WRENCH = ITEMS.register("wrench", () -> new Item(miscItem()));
        BAMBOO_CHOPSTICKS = ITEMS.register("bamboo_chopsticks", () -> new ChopsticksItem(miscItem()));
        WOODEN_CHOPSTICKS = ITEMS.register("wooden_chopsticks", () -> new ChopsticksItem(miscItem()));
        WOODEN_SPATULA = ITEMS.register("wooden_spatula", () -> new SpatulaItem(miscItem()));
        JINKELA = ITEMS.register("jinkela", () -> new BoneMealItem(miscItem().component(
            DataComponents.LORE, new ItemLore(List.of(Component.translatable("item.foodcraft.jinkela.lore"))))) {
            @Override
            public boolean isFoil(@NotNull ItemStack stack) {
                return true;
            }
        });
        OVERCOOKED_FOOD = ITEMS.register("overcooked_food", () -> new Item(miscItem()));

        EGG_CUSTARD = ITEMS.register("egg_custard", () -> new Item(foodItem(FoodValues.EGG_CUSTARD)));
        MUSHROOM_EGG_SOUP = ITEMS.register("mushroom_egg_soup", () -> new Item(foodItem(FoodValues.MUSHROOM_EGG_SOUP)));
        MUSHROOM_CHICKEN_SOUP = feastBlockItem(ModBlocks.MUSHROOM_CHICKEN_SOUP);
        NOODLES = ITEMS.register("noodles", () -> new Item(foodItem(FoodValues.NOODLES)));
        CROSSING_BRIDGE_NOODLES = ITEMS.register("crossing_bridge_noodles", () -> new Item(foodItem(FoodValues.CROSSING_BRIDGE_NOODLES)));
        PASTA = ITEMS.register("pasta", () -> new Item(foodItem(FoodValues.PASTA)));
        PRESERVED_EGG_PORRIDGE = ITEMS.register("preserved_egg_porridge", () -> new Item(foodItem(FoodValues.PRESERVED_EGG_PORRIDGE)));
        CHANGFEN = ITEMS.register("changfen", () -> new Item(foodItem(FoodValues.CHANGFEN)));
        LABA_PORRIDGE = ITEMS.register("laba_porridge", () -> new Item(foodItem(FoodValues.LABA_PORRIDGE)));
        TOMATO_FRIED_EGG_RICE = ITEMS.register("tomato_fried_egg_rice", () -> new Item(foodItem(FoodValues.TOMATO_FRIED_EGG_RICE)));
        DISANXIAN_RICE = ITEMS.register("disanxian_rice", () -> new Item(foodItem(FoodValues.DISANXIAN_RICE)));
        SHREDDED_PORK_RICE = ITEMS.register("shredded_pork_rice", () -> new Item(foodItem(FoodValues.SHREDDED_PORK_RICE)));
        KUNG_PAO_CHICKEN_RICE = ITEMS.register("kung_pao_chicken_rice", () -> new Item(foodItem(FoodValues.KUNG_PAO_CHICKEN_RICE)));
        FRIED_SHREDDED_POTATO_RICE = ITEMS.register("fried_shredded_potato_rice", () -> new Item(foodItem(FoodValues.FRIED_SHREDDED_POTATO_RICE)));
        FISH_HEAD_RICE = ITEMS.register("fish_head_rice", () -> new Item(foodItem(FoodValues.FISH_HEAD_RICE)));
        MAPO_TOFU_RICE = ITEMS.register("mapo_tofu_rice", () -> new Item(foodItem(FoodValues.MAPO_TOFU_RICE)));
        PORK_BRAISED_IN_BROWN_SAUCE_RICE = ITEMS.register("pork_braised_in_brown_sauce_rice", () -> new Item(foodItem(FoodValues.PORK_BRAISED_IN_BROWN_SAUCE_RICE)));
        TWICE_COOKED_PORK_SLICES_RICE = ITEMS.register("twice_cooked_pork_slices_rice", () -> new Item(foodItem(FoodValues.TWICE_COOKED_PORK_SLICES_RICE)));
        ORLEAN_CHICKEN_WINGS_RICE = ITEMS.register("orlean_chicken_wings_rice", () -> new Item(foodItem(FoodValues.ORLEAN_CHICKEN_WINGS_RICE)));
        SLICED_COLD_CHICKEN = feastBlockItem(ModBlocks.SLICED_COLD_CHICKEN);
        SCALLION_CHICKEN = feastBlockItem(ModBlocks.SCALLION_CHICKEN);
        CHICKEN_WITH_CHILI_SAUCE = feastBlockItem(ModBlocks.CHICKEN_WITH_CHILI_SAUCE);
        PEPPERY_CHICKEN = feastBlockItem(ModBlocks.PEPPERY_CHICKEN);
        STEAMED_FISH = feastBlockItem(ModBlocks.STEAMED_FISH);
        SPICY_FISH = feastBlockItem(ModBlocks.SPICY_FISH);
        BOILED_FISH_WITH_PICKLED_CABBAGE = feastBlockItem(ModBlocks.BOILED_FISH_WITH_PICKLED_CABBAGE);
        COKE_CHICKEN_RICE = ITEMS.register("coke_chicken_rice", () -> new Item(foodItem(FoodValues.COKE_CHICKEN_RICE)));
        CURRY_RICE = ITEMS.register("curry_rice", () -> new Item(foodItem(FoodValues.CURRY_RICE)));
        BOILED_BEEF = feastBlockItem(ModBlocks.BOILED_BEEF);
        PORK_FRIED_PASTA = ITEMS.register("pork_fried_pasta", () -> new Item(foodItem(FoodValues.PORK_FRIED_PASTA)));
        BEEF_FRIED_PASTA = ITEMS.register("beef_fried_pasta", () -> new Item(foodItem(FoodValues.BEEF_FRIED_PASTA)));
        CHICKEN_FRIED_PASTA = ITEMS.register("chicken_fried_pasta", () -> new Item(foodItem(FoodValues.CHICKEN_FRIED_PASTA)));
        JAPANESE_TOFU_RICE = ITEMS.register("japanese_tofu_rice", () -> new Item(foodItem(FoodValues.JAPANESE_TOFU_RICE)));
        GOLDEN_GRAPE = ITEMS.register("golden_grape", () -> new Item(foodItem(FoodValues.GOLDEN_GRAPE)));
        COOKED_RICE = ITEMS.register("cooked_rice", () -> new Item(foodItem(FoodValues.COOKED_RICE)));
        CHICKEN_LEG = ITEMS.register("chicken_leg", () -> new Item(foodItem(FoodValues.CHICKEN_LEG)));
        CHICKEN_WING = ITEMS.register("chicken_wing", () -> new Item(foodItem(FoodValues.CHICKEN_WING)));
        POACHED_EGG = ITEMS.register("poached_egg", () -> new Item(foodItem(FoodValues.POACHED_EGG)));
        PANCAKES = ITEMS.register("pancakes", () -> new Item(foodItem(FoodValues.PANCAKES)));
        DUMPLING = ITEMS.register("dumpling", () -> new Item(foodItem(FoodValues.DUMPLING)));
        FRIED_DUMPLING = ITEMS.register("fried_dumpling", () -> new Item(foodItem(FoodValues.FRIED_DUMPLING)));
        CHOCOLATE_BAR = ITEMS.register("chocolate_bar", () -> new Item(foodItem(FoodValues.CHOCOLATE_BAR)));
        TOFU = ITEMS.register("tofu", () -> new Item(foodItem(FoodValues.TOFU)));
        DEHYDRATED_TOFU = ITEMS.register("dehydrated_tofu", () -> new Item(foodItem(FoodValues.DEHYDRATED_TOFU)));
        FRIED_POTATO_CHIPS = ITEMS.register("fried_potato_chips", () -> new Item(foodItem(FoodValues.FRIED_POTATO_CHIPS)));
        ZONGZI = ITEMS.register("zongzi", () -> new Item(foodItem(FoodValues.ZONGZI)));
        TANGYUAN = ITEMS.register("tangyuan", () -> new Item(foodItem(FoodValues.TANGYUAN)));
        FRIED_CHICKEN = ITEMS.register("fried_chicken", () -> new Item(foodItem(FoodValues.FRIED_CHICKEN)));
        FRENCH_FRIES = ITEMS.register("french_fries", () -> new Item(foodItem(FoodValues.FRENCH_FRIES)));
        ORLEAN_CHICKEN_WINGS = ITEMS.register("orlean_chicken_wings", () -> new Item(foodItem(FoodValues.ORLEAN_CHICKEN_WINGS)));
        POPCORN_CHICKEN = ITEMS.register("popcorn_chicken", () -> new Item(foodItem(FoodValues.POPCORN_CHICKEN)));
        ORIGINAL_CHICKEN = ITEMS.register("original_chicken", () -> new Item(foodItem(FoodValues.ORIGINAL_CHICKEN)));
        DOUGH_TWIST = ITEMS.register("dough_twist", () -> new Item(foodItem(FoodValues.DOUGH_TWIST)));
        NIANGAO = ITEMS.register("niangao", () -> new Item(foodItem(FoodValues.NIANGAO)));
        CHUNJUAN = ITEMS.register("chunjuan", () -> new Item(foodItem(FoodValues.CHUNJUAN)));
        FRIED_TOFU = ITEMS.register("fried_tofu", () -> new Item(foodItem(FoodValues.FRIED_TOFU)));
        FRIED_NIANGAO = ITEMS.register("fried_niangao", () -> new Item(foodItem(FoodValues.FRIED_NIANGAO)));
        POTATO_CHIPS = ITEMS.register("potato_chips", () -> new Item(foodItem(FoodValues.POTATO_CHIPS)));
        FRIED_BREAD = ITEMS.register("fried_bread", () -> new Item(foodItem(FoodValues.FRIED_BREAD)));
        FRIED_CHUNJUAN = ITEMS.register("fried_chunjuan", () -> new Item(foodItem(FoodValues.FRIED_CHUNJUAN)));
        FRIED_DOUGH_TWIST = ITEMS.register("fried_dough_twist", () -> new Item(foodItem(FoodValues.FRIED_DOUGH_TWIST)));
        FRIED_CHICKEN_LEG = ITEMS.register("fried_chicken_leg", () -> new Item(foodItem(FoodValues.FRIED_CHICKEN_LEG)));
        MOONCAKE = ITEMS.register("mooncake", () -> new Item(foodItem(FoodValues.MOONCAKE)));
        STEAMED_BUNS = ITEMS.register("steamed_buns", () -> new Item(foodItem(FoodValues.STEAMED_BUNS)));
        SAUERKRAUT_CAKE = ITEMS.register("sauerkraut_cake", () -> new Item(foodItem(FoodValues.SAUERKRAUT_CAKE)));
        YOUTIAO = ITEMS.register("youtiao", () -> new Item(foodItem(FoodValues.YOUTIAO)));
        CHILI_TOFU_STRIP = ITEMS.register("chili_tofu_strip", () -> new Item(foodItem(FoodValues.CHILI_TOFU_STRIP)));
        WALNUT_SHORTBREAD = ITEMS.register("walnut_shortbread", () -> new Item(foodItem(FoodValues.WALNUT_SHORTBREAD)));
        AICI = ITEMS.register("aici", () -> new Item(foodItem(FoodValues.AICI)));
        CIBA = ITEMS.register("ciba", () -> new Item(foodItem(FoodValues.CIBA)));
        SAUSAGE = ITEMS.register("sausage", () -> new Item(foodItem(FoodValues.SAUSAGE)));
        HOT_DOG = ITEMS.register("hot_dog", () -> new Item(foodItem(FoodValues.HOT_DOG)));
        BOLONGNA = ITEMS.register("bolongna", () -> new Item(foodItem(FoodValues.BOLONGNA)));
        BACON = ITEMS.register("bacon", () -> new Item(foodItem(FoodValues.BACON)));
        FRIED_SAUSAGE = ITEMS.register("fried_sausage", () -> new Item(foodItem(FoodValues.FRIED_SAUSAGE)));
        CHEESE = ITEMS.register("cheese", () -> new Item(foodItem(FoodValues.CHEESE)));
        PIZZA = feastBlockItem(ModBlocks.PIZZA);
        DUMPLING_PLATTER = feastBlockItem(ModBlocks.DUMPLING_PLATTER);
        BRAISED_PORK_FEAST = feastBlockItem(ModBlocks.BRAISED_PORK_FEAST);
        HAMBURGER = ITEMS.register("hamburger", () -> new Item(foodItem(FoodValues.HAMBURGER)));

        STEAMED_FISH_SERVING = ITEMS.register("steamed_fish_serving", () -> new Item(servingItem(FoodValues.STEAMED_FISH_SERVING)));
        BOILED_FISH_WITH_PICKLED_CABBAGE_SERVING = ITEMS.register("boiled_fish_with_pickled_cabbage_serving", () -> new Item(servingItem(FoodValues.BOILED_FISH_WITH_PICKLED_CABBAGE_SERVING)));
        SPICY_FISH_SERVING = ITEMS.register("spicy_fish_serving", () -> new Item(servingItem(FoodValues.SPICY_FISH_SERVING)));
        BOILED_BEEF_SERVING = ITEMS.register("boiled_beef_serving", () -> new Item(servingItem(FoodValues.BOILED_BEEF_SERVING)));
        SLICED_COLD_CHICKEN_SERVING = ITEMS.register("sliced_cold_chicken_serving", () -> new Item(servingItem(FoodValues.SLICED_COLD_CHICKEN_SERVING)));
        SCALLION_CHICKEN_SERVING = ITEMS.register("scallion_chicken_serving", () -> new Item(servingItem(FoodValues.SCALLION_CHICKEN_SERVING)));
        CHICKEN_WITH_CHILI_SAUCE_SERVING = ITEMS.register("chicken_with_chili_sauce_serving", () -> new Item(servingItem(FoodValues.CHICKEN_WITH_CHILI_SAUCE_SERVING)));
        PEPPERY_CHICKEN_SERVING = ITEMS.register("peppery_chicken_serving", () -> new Item(servingItem(FoodValues.PEPPERY_CHICKEN_SERVING)));
        MUSHROOM_CHICKEN_SOUP_SERVING = ITEMS.register("mushroom_chicken_soup_serving", () -> new Item(servingItem(FoodValues.MUSHROOM_CHICKEN_SOUP_SERVING)));
        BRAISED_PORK_SERVING = ITEMS.register("braised_pork_serving", () -> new Item(servingItem(FoodValues.BRAISED_PORK_SERVING)));
        PIZZA_SLICE = ITEMS.register("pizza_slice", () -> new Item(foodItem(FoodValues.PIZZA_SLICE)));
        SQUID_MEAT = ITEMS.register("squid_meat", () -> new Item(foodItem(FoodValues.SQUID_MEAT)));
        COOKED_SQUID_MEAT = ITEMS.register("cooked_squid_meat", () -> new Item(foodItem(FoodValues.COOKED_SQUID_MEAT)));
        SQUID_SLICE = ITEMS.register("squid_slice", () -> new Item(foodItem(FoodValues.SQUID_SLICE)));
        COOKED_SWEET_POTATO = ITEMS.register("cooked_sweet_potato", () -> new Item(foodItem(FoodValues.COOKED_SWEET_POTATO)));
        COOKED_CORN = ITEMS.register("cooked_corn", () -> new Item(foodItem(FoodValues.COOKED_CORN)));
        POPCORN = ITEMS.register("popcorn", () -> new Item(foodItem(FoodValues.POPCORN)));
        COOKIE = ITEMS.register("cookie", () -> new Item(foodItem(FoodValues.COOKIE)));
        SMILEY_COOKIE = ITEMS.register("smiley_cookie", () -> new Item(foodItem(FoodValues.SMILEY_COOKIE)));
        SOYMILK = ITEMS.register("soymilk", () -> new DrinkItem(foodItem(FoodValues.SOYMILK)));
        HOT_CHOCOLATE = ITEMS.register("hot_chocolate", () -> new DrinkItem(foodItem(FoodValues.HOT_CHOCOLATE)));
        CHOCOLATE_MILK = ITEMS.register("chocolate_milk", () -> new DrinkItem(foodItem(FoodValues.CHOCOLATE_MILK)));
        CARROT_JUICE = ITEMS.register("carrot_juice", () -> new DrinkItem(foodItem(FoodValues.CARROT_JUICE)));
        APPLE_JUICE = ITEMS.register("apple_juice", () -> new DrinkItem(foodItem(FoodValues.APPLE_JUICE)));
        GRAPEFRUIT_JUICE = ITEMS.register("grapefruit_juice", () -> new DrinkItem(foodItem(FoodValues.FRUIT_JUICE)));
        CHERRY_JUICE = ITEMS.register("cherry_juice", () -> new DrinkItem(foodItem(FoodValues.FRUIT_JUICE)));
        COCONUT_JUICE = ITEMS.register("coconut_juice", () -> new DrinkItem(foodItem(FoodValues.FRUIT_JUICE)));
        BANANA_JUICE = ITEMS.register("banana_juice", () -> new DrinkItem(foodItem(FoodValues.FRUIT_JUICE)));
        PEACH_JUICE = ITEMS.register("peach_juice", () -> new DrinkItem(foodItem(FoodValues.FRUIT_JUICE)));
        PERSIMMON_JUICE = ITEMS.register("persimmon_juice", () -> new DrinkItem(foodItem(FoodValues.FRUIT_JUICE)));
        POMEGRANATE_JUICE = ITEMS.register("pomegranate_juice", () -> new DrinkItem(foodItem(FoodValues.FRUIT_JUICE)));
        HAWTHORN_JUICE = ITEMS.register("hawthorn_juice", () -> new DrinkItem(foodItem(FoodValues.FRUIT_JUICE)));
        LOQUAT_JUICE = ITEMS.register("loquat_juice", () -> new DrinkItem(foodItem(FoodValues.FRUIT_JUICE)));
        LEMON_JUICE = ITEMS.register("lemon_juice", () -> new DrinkItem(foodItem(FoodValues.FRUIT_JUICE)));
        PAPAYA_JUICE = ITEMS.register("papaya_juice", () -> new DrinkItem(foodItem(FoodValues.FRUIT_JUICE)));
        LONGAN_JUICE = ITEMS.register("longan_juice", () -> new DrinkItem(foodItem(FoodValues.FRUIT_JUICE)));
        MANGO_JUICE = ITEMS.register("mango_juice", () -> new DrinkItem(foodItem(FoodValues.FRUIT_JUICE)));
        LITCHI_JUICE = ITEMS.register("litchi_juice", () -> new DrinkItem(foodItem(FoodValues.FRUIT_JUICE)));
        PEAR_JUICE = ITEMS.register("pear_juice", () -> new DrinkItem(foodItem(FoodValues.FRUIT_JUICE)));
        ORANGE_JUICE = ITEMS.register("orange_juice", () -> new DrinkItem(foodItem(FoodValues.FRUIT_JUICE)));
        DATE_JUICE = ITEMS.register("date_juice", () -> new DrinkItem(foodItem(FoodValues.FRUIT_JUICE)));
        STRAWBERRY_JUICE = ITEMS.register("strawberry_juice", () -> new DrinkItem(foodItem(FoodValues.FRUIT_JUICE)));
        GRAPE_JUICE = ITEMS.register("grape_juice", () -> new DrinkItem(foodItem(FoodValues.FRUIT_JUICE)));
        GOLDEN_GRAPE_JUICE = ITEMS.register("golden_grape_juice", () -> new DrinkItem(foodItem(FoodValues.GOLDEN_GRAPE_JUICE)));
        GOLDEN_APPLE_JUICE = ITEMS.register("golden_apple_juice", () -> new DrinkItem(foodItem(FoodValues.GOLDEN_APPLE_JUICE)));
        SOYBEAN_MILK = ITEMS.register("soybean_milk", () -> new DrinkItem(foodItem(FoodValues.SOYBEAN_MILK)));
        COLA = ITEMS.register("cola", () -> new DrinkItem(foodItem(FoodValues.COLA)));
        FANTA = ITEMS.register("fanta", () -> new DrinkItem(foodItem(FoodValues.FANTA)));
        SPRITE = ITEMS.register("sprite", () -> new DrinkItem(foodItem(FoodValues.SPRITE)));
        MELON_JUICE = ITEMS.register("melon_juice", () -> new DrinkItem(foodItem(FoodValues.MELON_JUICE)));
        TEA = ITEMS.register("tea", () -> new DrinkItem(foodItem(FoodValues.TEA)));
        MILK_TEA = ITEMS.register("milk_tea", () -> new DrinkItem(foodItem(FoodValues.MILK_TEA)));
        COFFEE = ITEMS.register("coffee", () -> new DrinkItem(foodItem(FoodValues.COFFEE)));
        SUGAR_WITH_WATER = ITEMS.register("sugar_with_water", () -> new DrinkItem(foodItem(FoodValues.SUGAR_WITH_WATER)));
        COCONUT_JUICE_MILK = ITEMS.register("coconut_juice_milk", () -> new DrinkItem(foodItem(FoodValues.COCONUT_JUICE_MILK)));

        WINE = ITEMS.register("wine", () -> new DrinkItem(foodItem(FoodValues.WINE)));
        SPIRIT = ITEMS.register("spirit", () -> new DrinkItem(foodItem(FoodValues.SPIRIT)));

        GRAPE_LIQUEUR = ITEMS.register("grape_liqueur", () -> new DrinkItem(foodItem(FoodValues.GRAPE_LIQUEUR)));
        LITCHI_LIQUEUR = ITEMS.register("litchi_liqueur", () -> new DrinkItem(foodItem(FoodValues.LITCHI_LIQUEUR)));
        PEACH_LIQUEUR = ITEMS.register("peach_liqueur", () -> new DrinkItem(foodItem(FoodValues.PEACH_LIQUEUR)));
        MANGO_LIQUEUR = ITEMS.register("mango_liqueur", () -> new DrinkItem(foodItem(FoodValues.MANGO_LIQUEUR)));
        LEMON_LIQUEUR = ITEMS.register("lemon_liqueur", () -> new DrinkItem(foodItem(FoodValues.LEMON_LIQUEUR)));
        POMEGRANATE_LIQUEUR = ITEMS.register("pomegranate_liqueur", () -> new DrinkItem(foodItem(FoodValues.POMEGRANATE_LIQUEUR)));

        APPLE_LIQUEUR = ITEMS.register("apple_liqueur", () -> new DrinkItem(foodItem(FoodValues.APPLE_LIQUEUR)));
        GOLDEN_GRAPE_LIQUEUR = ITEMS.register("golden_grape_liqueur", () -> new DrinkItem(foodItem(FoodValues.GOLDEN_GRAPE_LIQUEUR)) {
            @Override
            public boolean isFoil(@NotNull ItemStack stack) {
                return true;
            }
        });
        GOLDEN_APPLE_LIQUEUR = ITEMS.register("golden_apple_liqueur", () -> new DrinkItem(foodItem(FoodValues.GOLDEN_APPLE_LIQUEUR)) {
            @Override
            public boolean isFoil(@NotNull ItemStack stack) {
                return true;
            }
        });

        MACHINE_CASING = blockItem(ModBlocks.MACHINE_CASING);
        PRESSURE_COOKER = blockItem(ModBlocks.PRESSURE_COOKER);
        POT = blockItem(ModBlocks.POT);
        STOVE = blockItem(ModBlocks.STOVE);
        BEVERAGE_MAKING = blockItem(ModBlocks.BEVERAGE_MAKING);
        BREW_BARREL = blockItem(ModBlocks.BREW_BARREL);
        CHOPPING_BOARD = blockItem(ModBlocks.CHOPPING_BOARD);
        FRYING_PAN = blockItem(ModBlocks.FRYING_PAN);
        PAN = blockItem(ModBlocks.PAN);
        MILL = blockItem(ModBlocks.MILL);

        GRAPEFRUIT_SAPLING = blockItem(ModBlocks.GRAPEFRUIT_SAPLING);
        CHERRY_SAPLING = blockItem(ModBlocks.CHERRY_SAPLING);
        COCONUT_SAPLING = blockItem(ModBlocks.COCONUT_SAPLING);
        BANANA_SAPLING = blockItem(ModBlocks.BANANA_SAPLING);
        PEACH_SAPLING = blockItem(ModBlocks.PEACH_SAPLING);
        PERSIMMON_SAPLING = blockItem(ModBlocks.PERSIMMON_SAPLING);
        POMEGRANATE_SAPLING = blockItem(ModBlocks.POMEGRANATE_SAPLING);
        HAWTHORN_SAPLING = blockItem(ModBlocks.HAWTHORN_SAPLING);
        LOQUAT_SAPLING = blockItem(ModBlocks.LOQUAT_SAPLING);
        LEMON_SAPLING = blockItem(ModBlocks.LEMON_SAPLING);
        PAPAYA_SAPLING = blockItem(ModBlocks.PAPAYA_SAPLING);
        LONGAN_SAPLING = blockItem(ModBlocks.LONGAN_SAPLING);
        MANGO_SAPLING = blockItem(ModBlocks.MANGO_SAPLING);
        LITCHI_SAPLING = blockItem(ModBlocks.LITCHI_SAPLING);
        PEAR_SAPLING = blockItem(ModBlocks.PEAR_SAPLING);
        ORANGE_SAPLING = blockItem(ModBlocks.ORANGE_SAPLING);
        DATE_SAPLING = blockItem(ModBlocks.DATE_SAPLING);
    }
}
