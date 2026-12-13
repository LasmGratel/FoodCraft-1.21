package dev.lasm.foodcraft.init;

import dev.lasm.foodcraft.FoodCraft;
import dev.lasm.foodcraft.compat.ForeignModTags;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public class ModTags {
    public static final TagKey<Item> CROPS = commonItemTag("crops");

    public static final TagKey<Item> STARCHES = modItemTag("starches");
    public static final TagKey<Item> COOKED_RICE = modItemTag("cooked_rice");

    public static final TagKey<Item> KNIVES = commonItemTag("tools/knife");
    public static final TagKey<Item> C_KNIVES = commonItemTag("tools/knives");
    public static final TagKey<Item> CHOPSTICKS = modItemTag("chopsticks");
    public static final TagKey<Item> C_CHOPSTICKS = commonItemTag("tools/chopsticks");
    public static final TagKey<Item> SPATULAS = modItemTag("spatulas");
    public static final TagKey<Item> C_SPATULAS = commonItemTag("tools/spatulas");
    public static final TagKey<Item> C_SPATULA = commonItemTag("tools/spatula");

    public static final TagKey<Item> STAPLE_FOODS = modItemTag("staple_foods");
    public static final TagKey<Item> COOLING_DRINKS = modItemTag("cooling_drinks");
    public static final TagKey<Item> SOBERING_DRINKS = modItemTag("sobering_drinks");
    public static final TagKey<Item> BAR_SNACKS = modItemTag("bar_snacks");
    public static final TagKey<Item> ALCOHOLIC_DRINKS = modItemTag("alcoholic_drinks");
    public static final TagKey<Item> ICE_CREAMS = modItemTag("ice_creams");

    public static final TagKey<Item> SALT = commonItemTag("salt");
    public static final TagKey<Item> COOKING_OIL = commonItemTag("cookingoil");
    public static final TagKey<Item> WATER = commonItemTag("water");
    public static final TagKey<Item> MILK = commonItemTag("milk");

    public static final TagKey<Item> COOLANTS = modItemTag("coolants");
    public static final TagKey<Item> COOLANTS_LOW = modItemTag("coolants/low");
    public static final TagKey<Item> COOLANTS_MEDIUM = modItemTag("coolants/medium");
    public static final TagKey<Item> COOLANTS_HIGH = modItemTag("coolants/high");

    public static final TagKey<Block> MINEABLE_WITH_KNIFE = modBlockTag("mineable/knife");

    // Vegetables
    public static final TagKey<Item> VEGETABLES = commonItemTag("vegetables");
    public static final TagKey<Item> CORN = commonItemTag("vegetables/corn");
    public static final TagKey<Item> CUCUMBER = commonItemTag("vegetables/cucumber");
    public static final TagKey<Item> EGGPLANT = commonItemTag("vegetables/eggplant");
    public static final TagKey<Item> FACING_HEAVEN_PEPPER = commonItemTag("vegetables/facing_heaven_pepper");
    public static final TagKey<Item> GREEN_PEPPER = commonItemTag("vegetables/green_pepper");
    public static final TagKey<Item> PEANUT = commonItemTag("vegetables/peanut");
    public static final TagKey<Item> RICE = commonItemTag("vegetables/rice");
    public static final TagKey<Item> STICKY_RICE = commonItemTag("crops/sticky_rice");
    public static final TagKey<Item> SWEET_POTATO = commonItemTag("vegetables/sweet_potato");
    public static final TagKey<Item> TOMATO = commonItemTag("vegetables/tomato");
    public static final TagKey<Item> WHITE_RADISH = commonItemTag("vegetables/white_radish");
    public static final TagKey<Item> CABBAGE = commonItemTag("vegetables/cabbage");
    public static final TagKey<Item> GREEN_ONION = commonItemTag("vegetables/green_onion");
    public static final TagKey<Item> ADZUKI_BEAN = commonItemTag("crops/adzuki_bean");
    public static final TagKey<Item> SOYBEAN = commonItemTag("crops/soybean");
    public static final TagKey<Item> MUNG_BEAN = commonItemTag("crops/mung_bean");

    // Fruits
    public static final TagKey<Item> FRUITS = commonItemTag("fruits");
    public static final TagKey<Item> STRAWBERRY = commonItemTag("fruits/strawberry");
    public static final TagKey<Item> GRAPEFRUIT = commonItemTag("fruits/grapefruit");
    public static final TagKey<Item> GRAPE = commonItemTag("fruits/grape");
    public static final TagKey<Item> CHERRY = commonItemTag("fruits/cherry");
    public static final TagKey<Item> COCONUT = commonItemTag("fruits/coconut");
    public static final TagKey<Item> BANANA = commonItemTag("fruits/banana");
    public static final TagKey<Item> PEACH = commonItemTag("fruits/peach");
    public static final TagKey<Item> PERSIMMON = commonItemTag("fruits/persimmon");
    public static final TagKey<Item> POMEGRANATE = commonItemTag("fruits/pomegranate");
    public static final TagKey<Item> HAWTHORN = commonItemTag("fruits/hawthorn");
    public static final TagKey<Item> LOQUAT = commonItemTag("fruits/loquat");
    public static final TagKey<Item> LEMON = commonItemTag("fruits/lemon");
    public static final TagKey<Item> PAPAYA = commonItemTag("fruits/papaya");
    public static final TagKey<Item> LONGAN = commonItemTag("fruits/longan");
    public static final TagKey<Item> MANGO = commonItemTag("fruits/mango");
    public static final TagKey<Item> LITCHI = commonItemTag("fruits/litchi");
    public static final TagKey<Item> PEAR = commonItemTag("fruits/pear");
    public static final TagKey<Item> ORANGE = commonItemTag("fruits/orange");
    public static final TagKey<Item> DATE = commonItemTag("fruits/date");

    public static final TagKey<Item> JUICES = commonItemTag("juices");

    public static TagKey<Item> commonItemTag(String path) {
        return ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", path));
    }

    public static TagKey<Item> commonBlockTag(String path) {
        return ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", path));
    }

    public static TagKey<Item> modItemTag(String path) {
        return ItemTags.create(ResourceLocation.fromNamespaceAndPath(FoodCraft.MOD_ID, path));
    }

    public static TagKey<Block> modBlockTag(String path) {
        return BlockTags.create(ResourceLocation.fromNamespaceAndPath(FoodCraft.MOD_ID, path));
    }

    public static boolean isKnife(ItemStack stack) {
        return stack.is(KNIVES) || stack.is(C_KNIVES) || stack.is(ForeignModTags.KNIVES);
    }

    public static boolean isChopsticks(ItemStack stack) {
        return stack.is(CHOPSTICKS) || stack.is(C_CHOPSTICKS);
    }

    public static boolean isSpatula(ItemStack stack) {
        return stack.is(SPATULAS) || stack.is(C_SPATULAS) || stack.is(C_SPATULA);
    }
}
