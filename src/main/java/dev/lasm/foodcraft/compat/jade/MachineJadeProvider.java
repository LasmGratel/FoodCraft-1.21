package dev.lasm.foodcraft.compat.jade;

import dev.lasm.foodcraft.FoodCraft;
import dev.lasm.foodcraft.block.BaseMachineBlock;
import dev.lasm.foodcraft.block.entity.BeverageMakingBlockEntity;
import dev.lasm.foodcraft.block.entity.BrewBarrelBlockEntity;
import dev.lasm.foodcraft.block.entity.ChoppingBoardBlockEntity;
import dev.lasm.foodcraft.block.entity.FryingPanBlockEntity;
import dev.lasm.foodcraft.block.entity.MillBlockEntity;
import dev.lasm.foodcraft.block.entity.PanBlockEntity;
import dev.lasm.foodcraft.block.entity.PotBlockEntity;
import dev.lasm.foodcraft.block.entity.PressureCookerBlockEntity;
import dev.lasm.foodcraft.block.entity.StoveBlockEntity;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.JadeIds;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.ui.BoxStyle;
import snownee.jade.api.ui.IElementHelper;
import snownee.jade.api.ui.ProgressStyle;

public enum MachineJadeProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
    INSTANCE;

    public static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(FoodCraft.MOD_ID, "machine_info");

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        BlockEntity be = accessor.getBlockEntity();
        Level level = accessor.getLevel();
        BlockPos pos = accessor.getPosition();
        BlockState state = accessor.getBlockState();
        HolderLookup.Provider registries = level.registryAccess();

        if (be instanceof StoveBlockEntity stove) {
            data.putString("Type", "stove");
            data.putBoolean("Lit", state.hasProperty(BaseMachineBlock.LIT) && state.getValue(BaseMachineBlock.LIT));
            data.putInt("BurnTime", stove.burnTime);
            data.putInt("MaxBurnTime", stove.maxBurnTime);
            data.putBoolean("Demand", StoveBlockEntity.hasHeatDemand(level, pos));
            ItemStack fuel = stove.inventory.getStackInSlot(0);
            data.putInt("FuelCount", fuel.getCount());
            if (!fuel.isEmpty()) {
                data.put("FuelItem", fuel.save(registries));
            }
        } else if (be instanceof MillBlockEntity mill) {
            data.putString("Type", "mill");
            data.putInt("CookingTime", mill.cookingTime);
            data.putInt("MaxTime", MillBlockEntity.WORK_TIME);
            data.putInt("BurnTime", mill.burnTime);
            data.putBoolean("Spinning", mill.spinning);
            saveIfNotEmpty(data, "Ingredient", mill.inventory.getStackInSlot(1), registries);
            saveIfNotEmpty(data, "Fuel", mill.inventory.getStackInSlot(0), registries);
            saveIfNotEmpty(data, "Output", mill.inventory.getStackInSlot(2), registries);
        } else if (be instanceof FryingPanBlockEntity fryer) {
            data.putString("Type", "frying_pan");
            data.putInt("BurnTime", fryer.burnTime);
            data.putInt("OilMb", fryer.fluidTank.getFluidAmount());
            saveIfNotEmpty(data, "Fuel", fryer.inventory.getStackInSlot(0), registries);
            for (int i = 0; i < FryingPanBlockEntity.SLOT_COUNT; i++) {
                saveIfNotEmpty(data, "Item" + i, fryer.inventory.getStackInSlot(i + 1), registries);
                data.putInt("Prog" + i, fryer.cookingTime[i]);
            }
        } else if (be instanceof PanBlockEntity pan) {
            data.putString("Type", "pan");
            data.putInt("OilCharges", pan.oilCharges);
            data.putBoolean("Heated", pan.isHeated(level, pos));
            data.putBoolean("Active", pan.getActiveRecipe() != null);
            data.putBoolean("Cooked", pan.cooked);
            data.putBoolean("Overcooked", pan.overcooked);
            data.putInt("CookingTime", pan.cookingTime);
            data.putInt("MinTime", pan.minCookingTime);
            data.putInt("MaxTime", pan.maxCookingTime);
            ItemStack disp = !pan.inventory.getStackInSlot(1).isEmpty()
                ? pan.inventory.getStackInSlot(1)
                : (!pan.cookingDisplay.isEmpty() ? pan.cookingDisplay : pan.inventory.getStackInSlot(0));
            saveIfNotEmpty(data, "Display", disp, registries);
        } else if (be instanceof PotBlockEntity pot) {
            data.putString("Type", "pot");
            data.putBoolean("Heated", pot.hasAvailableHeat(level, pos));
            data.putBoolean("Active", pot.getActiveRecipe() != null);
            data.putBoolean("Cooked", pot.cooked);
            data.putBoolean("Overcooked", pot.overcooked);
            data.putInt("CookingTime", pot.cookingTime);
            data.putInt("MinTime", pot.minCookingTime);
            data.putInt("MaxTime", pot.maxCookingTime);
            ItemStack out = !pot.inventory.getStackInSlot(12).isEmpty()
                ? pot.inventory.getStackInSlot(12)
                : pot.inventory.getStackInSlot(13);
            saveIfNotEmpty(data, "Output", out, registries);
            ListTag list = new ListTag();
            if (!pot.cookingVisuals.isEmpty()) {
                for (ItemStack s : pot.cookingVisuals) {
                    if (!s.isEmpty()) {
                        list.add(s.save(registries));
                    }
                }
            } else {
                for (int i = 0; i < 12; i++) {
                    ItemStack s = pot.inventory.getStackInSlot(i);
                    if (!s.isEmpty()) {
                        list.add(s.save(registries));
                    }
                }
            }
            data.put("Items", list);
        } else if (be instanceof PressureCookerBlockEntity cooker) {
            data.putString("Type", "pressure_cooker");
            data.putBoolean("LidClosed", cooker.lidClosed);
            data.putBoolean("Heated", cooker.hasAvailableHeat(level, pos));
            data.putBoolean("Active", cooker.getActiveRecipe() != null);
            data.putInt("CookingTime", cooker.cookingTime);
            data.putInt("MaxTime", cooker.maxCookingTime);
            saveIfNotEmpty(data, "Output", cooker.inventory.getStackInSlot(3), registries);
            ListTag list = new ListTag();
            for (int i = 0; i < 3; i++) {
                ItemStack s = cooker.inventory.getStackInSlot(i);
                if (!s.isEmpty()) {
                    list.add(s.save(registries));
                }
            }
            data.put("Items", list);
        } else if (be instanceof BrewBarrelBlockEntity barrel) {
            data.putString("Type", "brew_barrel");
            data.putBoolean("Active", barrel.getActiveRecipe() != null);
            data.putInt("CookingTime", barrel.cookingTime);
            data.putInt("MaxTime", barrel.maxCookingTime);
            saveIfNotEmpty(data, "Hint", barrel.inventory.getStackInSlot(4), registries);
            saveIfNotEmpty(data, "Output", barrel.inventory.getStackInSlot(3), registries);
            ListTag list = new ListTag();
            for (int i = 0; i < 3; i++) {
                ItemStack s = barrel.inventory.getStackInSlot(i);
                if (!s.isEmpty()) {
                    list.add(s.save(registries));
                }
            }
            data.put("Items", list);
        } else if (be instanceof BeverageMakingBlockEntity bev) {
            data.putString("Type", "beverage_making");
            data.putBoolean("Active", bev.getActiveRecipe() != null);
            data.putBoolean("IsCooling", bev.isCooling);
            data.putInt("CookingTime", bev.cookingTime);
            data.putInt("MaxTime", bev.maxCookingTime);
            data.putInt("BurnTime", bev.burnTime);
            saveIfNotEmpty(data, "Fuel", bev.inventory.getStackInSlot(0), registries);
            saveIfNotEmpty(data, "Coolant", bev.inventory.getStackInSlot(1), registries);
            saveIfNotEmpty(data, "Ingredient", bev.inventory.getStackInSlot(2), registries);
            saveIfNotEmpty(data, "Output", bev.inventory.getStackInSlot(3), registries);
            saveIfNotEmpty(data, "Hint", bev.inventory.getStackInSlot(4), registries);
        } else if (be instanceof ChoppingBoardBlockEntity board) {
            data.putString("Type", "chopping_board");
            ListTag list = new ListTag();
            for (int i = 0; i < board.inventory.getSlots(); i++) {
                ItemStack s = board.inventory.getStackInSlot(i);
                if (!s.isEmpty()) {
                    list.add(s.save(registries));
                }
            }
            data.put("Items", list);
        }
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        tooltip.remove(JadeIds.UNIVERSAL_ITEM_STORAGE);

        CompoundTag data = accessor.getServerData();
        String type = data.getString("Type");
        if (type.isEmpty()) {
            return;
        }

        HolderLookup.Provider registries = accessor.getLevel().registryAccess();
        IElementHelper helper = IElementHelper.get();

        switch (type) {
            case "stove" -> {
                boolean lit = data.getBoolean("Lit");
                int burnTime = data.getInt("BurnTime");
                int maxBurn = Math.max(1, data.getInt("MaxBurnTime"));
                boolean demand = data.getBoolean("Demand");
                ItemStack fuelItem = parseStack(data, "FuelItem", registries);
                int sec = Math.round(burnTime / 20.0F);

                if (lit) {
                    ProgressStyle style = helper.progressStyle().color(0xFFFF8822, 0xFFFF4400).textColor(0xFFFFFFFF);
                    tooltip.add(helper.progress((float) burnTime / maxBurn, Component.translatable("jade.foodcraft.stove_burning", sec), style, BoxStyle.getNestedBox(), true));
                } else if (burnTime > 0 || !fuelItem.isEmpty()) {
                    tooltip.add(Component.translatable(demand ? "jade.foodcraft.stove_ready" : "jade.foodcraft.stove_standby", sec).withStyle(ChatFormatting.YELLOW));
                } else {
                    tooltip.add(Component.translatable("jade.foodcraft.no_fuel").withStyle(ChatFormatting.GRAY));
                }

                if (!fuelItem.isEmpty()) {
                    tooltip.add(helper.smallItem(fuelItem));
                    tooltip.append(Component.literal(" " + fuelItem.getHoverName().getString() + " x" + fuelItem.getCount()).withStyle(ChatFormatting.WHITE));
                }
            }
            case "mill" -> {
                ItemStack ing = parseStack(data, "Ingredient", registries);
                ItemStack fuel = parseStack(data, "Fuel", registries);
                ItemStack out = parseStack(data, "Output", registries);
                int cook = data.getInt("CookingTime");
                int max = Math.max(1, data.getInt("MaxTime"));
                int burn = data.getInt("BurnTime");
                boolean spinning = data.getBoolean("Spinning");

                if (!ing.isEmpty()) {
                    tooltip.add(helper.smallItem(ing));
                    tooltip.append(Component.literal(" " + ing.getHoverName().getString() + " x" + ing.getCount()).withStyle(ChatFormatting.WHITE));
                    float prog = (float) cook / max;
                    ProgressStyle style = helper.progressStyle().color(0xFF88CC44, 0xFF559922).textColor(0xFFFFFFFF);
                    Component label = Component.translatable(spinning ? "jade.foodcraft.mill_grinding" : "jade.foodcraft.mill_manual_hint", Math.round(prog * 100));
                    tooltip.add(helper.progress(prog, label, style, BoxStyle.getNestedBox(), true));
                } else {
                    tooltip.add(Component.translatable("jade.foodcraft.mill_empty").withStyle(ChatFormatting.GRAY));
                }

                if (!out.isEmpty()) {
                    tooltip.add(helper.smallItem(out));
                    tooltip.append(Component.translatable("jade.foodcraft.output_item", out.getHoverName(), out.getCount()).withStyle(ChatFormatting.GREEN));
                }

                if (burn > 0 || !fuel.isEmpty()) {
                    int sec = Math.round(burn / 20.0F);
                    tooltip.add(Component.translatable("jade.foodcraft.fuel_status", sec, fuel.getCount()).withStyle(ChatFormatting.GOLD));
                }
            }
            case "frying_pan" -> {
                int oilMb = data.getInt("OilMb");
                int friesLeft = oilMb / FryingPanBlockEntity.OIL_PER_FRY;
                int burn = data.getInt("BurnTime");
                ItemStack fuel = parseStack(data, "Fuel", registries);

                tooltip.add(Component.translatable("jade.foodcraft.oil_fries", friesLeft).withStyle(friesLeft > 0 ? ChatFormatting.GOLD : ChatFormatting.RED));
                if (burn > 0 || !fuel.isEmpty()) {
                    tooltip.add(Component.translatable("jade.foodcraft.fuel_status", Math.round(burn / 20.0F), fuel.getCount()).withStyle(ChatFormatting.YELLOW));
                }

                List<ItemStack> items = new ArrayList<>();
                int maxProg = 0;
                for (int i = 0; i < FryingPanBlockEntity.SLOT_COUNT; i++) {
                    ItemStack s = parseStack(data, "Item" + i, registries);
                    if (!s.isEmpty()) {
                        items.add(s);
                        maxProg = Math.max(maxProg, data.getInt("Prog" + i));
                    }
                }
                if (!items.isEmpty()) {
                    addItemRow(tooltip, helper, items);
                    float prog = (float) maxProg / FryingPanBlockEntity.WORK_TIME;
                    ProgressStyle style = helper.progressStyle().color(0xFFFFAA22, 0xFFDD7700).textColor(0xFFFFFFFF);
                    tooltip.add(helper.progress(prog, Component.translatable("jade.foodcraft.frying_progress", Math.round(prog * 100)), style, BoxStyle.getNestedBox(), true));
                }
            }
            case "pan" -> {
                int oilCharges = data.getInt("OilCharges");
                boolean heated = data.getBoolean("Heated");
                boolean active = data.getBoolean("Active");
                boolean cooked = data.getBoolean("Cooked");
                boolean overcooked = data.getBoolean("Overcooked");
                ItemStack disp = parseStack(data, "Display", registries);

                tooltip.add(Component.translatable("jade.foodcraft.pan_oil", oilCharges, PanBlockEntity.MAX_OIL_CHARGES).withStyle(oilCharges > 0 ? ChatFormatting.GOLD : ChatFormatting.RED));
                if (!disp.isEmpty()) {
                    tooltip.add(helper.smallItem(disp));
                    tooltip.append(Component.literal(" " + disp.getHoverName().getString()).withStyle(overcooked ? ChatFormatting.RED : (cooked ? ChatFormatting.GREEN : ChatFormatting.WHITE)));
                }
                if (active) {
                    int cook = data.getInt("CookingTime");
                    int min = Math.max(1, data.getInt("MinTime"));
                    if (overcooked) {
                        tooltip.add(Component.translatable("jade.foodcraft.burnt").withStyle(ChatFormatting.RED));
                    } else if (cooked) {
                        tooltip.add(Component.translatable("jade.foodcraft.ready_scoop").withStyle(ChatFormatting.GREEN));
                    } else {
                        float prog = Math.min(1.0F, (float) cook / min);
                        ProgressStyle style = helper.progressStyle().color(0xFFFFBB33, 0xFFEE7711).textColor(0xFFFFFFFF);
                        tooltip.add(helper.progress(prog, Component.translatable("jade.foodcraft.cooking_pct", Math.round(prog * 100)), style, BoxStyle.getNestedBox(), true));
                    }
                } else if (!heated) {
                    tooltip.add(Component.translatable("jade.foodcraft.need_heat").withStyle(ChatFormatting.GRAY));
                }
            }
            case "pot" -> {
                boolean heated = data.getBoolean("Heated");
                boolean active = data.getBoolean("Active");
                boolean cooked = data.getBoolean("Cooked");
                boolean overcooked = data.getBoolean("Overcooked");
                ItemStack out = parseStack(data, "Output", registries);
                List<ItemStack> items = parseList(data.getList("Items", Tag.TAG_COMPOUND), registries);

                if (!out.isEmpty()) {
                    tooltip.add(helper.smallItem(out));
                    tooltip.append(Component.literal(" " + out.getHoverName().getString()).withStyle(overcooked ? ChatFormatting.RED : ChatFormatting.GREEN));
                    tooltip.add(Component.translatable(overcooked ? "jade.foodcraft.burnt" : "jade.foodcraft.ready_scoop").withStyle(overcooked ? ChatFormatting.RED : ChatFormatting.GREEN));
                } else if (active) {
                    addItemRow(tooltip, helper, items);
                    int cook = data.getInt("CookingTime");
                    int min = Math.max(1, data.getInt("MinTime"));
                    if (cooked) {
                        tooltip.add(Component.translatable("jade.foodcraft.ready_scoop").withStyle(ChatFormatting.GREEN));
                    } else {
                        float prog = Math.min(1.0F, (float) cook / min);
                        ProgressStyle style = helper.progressStyle().color(0xFFFF8833, 0xFFDD4411).textColor(0xFFFFFFFF);
                        tooltip.add(helper.progress(prog, Component.translatable("jade.foodcraft.cooking_pct", Math.round(prog * 100)), style, BoxStyle.getNestedBox(), true));
                    }
                } else {
                    if (!items.isEmpty()) {
                        addItemRow(tooltip, helper, items);
                        tooltip.add(Component.translatable("jade.foodcraft.pot_ready_spatula", items.size()).withStyle(ChatFormatting.YELLOW));
                    } else {
                        tooltip.add(Component.translatable("jade.foodcraft.empty_ingredients").withStyle(ChatFormatting.GRAY));
                    }
                    if (!heated) {
                        tooltip.add(Component.translatable("jade.foodcraft.need_heat").withStyle(ChatFormatting.GRAY));
                    }
                }
            }
            case "pressure_cooker" -> {
                boolean lidClosed = data.getBoolean("LidClosed");
                boolean heated = data.getBoolean("Heated");
                boolean active = data.getBoolean("Active");
                ItemStack out = parseStack(data, "Output", registries);
                List<ItemStack> items = parseList(data.getList("Items", Tag.TAG_COMPOUND), registries);

                tooltip.add(Component.translatable(lidClosed ? "jade.foodcraft.lid_closed" : "jade.foodcraft.lid_open").withStyle(lidClosed ? ChatFormatting.AQUA : ChatFormatting.YELLOW));

                if (!out.isEmpty()) {
                    tooltip.add(helper.smallItem(out));
                    tooltip.append(Component.literal(" " + out.getHoverName().getString()).withStyle(ChatFormatting.GREEN));
                    tooltip.add(Component.translatable("jade.foodcraft.ready_take").withStyle(ChatFormatting.GREEN));
                } else if (active) {
                    int cook = data.getInt("CookingTime");
                    int max = Math.max(1, data.getInt("MaxTime"));
                    float prog = Math.clamp((float) (max - cook) / max, 0.0F, 1.0F);
                    ProgressStyle style = helper.progressStyle().color(0xFF44BBFF, 0xFF1188CC).textColor(0xFFFFFFFF);
                    tooltip.add(helper.progress(prog, Component.translatable("jade.foodcraft.pressure_pct", Math.round(prog * 100)), style, BoxStyle.getNestedBox(), true));
                    if (!heated) {
                        tooltip.add(Component.translatable("jade.foodcraft.need_heat").withStyle(ChatFormatting.RED));
                    }
                } else if (!items.isEmpty()) {
                    addItemRow(tooltip, helper, items);
                }
            }
            case "brew_barrel" -> {
                boolean active = data.getBoolean("Active");
                ItemStack out = parseStack(data, "Output", registries);
                ItemStack hint = parseStack(data, "Hint", registries);
                List<ItemStack> items = parseList(data.getList("Items", Tag.TAG_COMPOUND), registries);

                if (!out.isEmpty()) {
                    tooltip.add(helper.smallItem(out));
                    tooltip.append(Component.translatable("jade.foodcraft.output_item", out.getHoverName(), out.getCount()).withStyle(ChatFormatting.GREEN));
                    tooltip.add(Component.translatable("jade.foodcraft.ready_take").withStyle(ChatFormatting.GREEN));
                } else if (active) {
                    if (!hint.isEmpty()) {
                        tooltip.add(helper.smallItem(hint));
                        tooltip.append(Component.literal(" " + hint.getHoverName().getString()).withStyle(ChatFormatting.GOLD));
                    }
                    int cook = data.getInt("CookingTime");
                    int max = Math.max(1, data.getInt("MaxTime"));
                    float prog = Math.clamp((float) (max - cook) / max, 0.0F, 1.0F);
                    int remSec = Math.max(0, cook / 20);
                    String timeStr = String.format("%d:%02d", remSec / 60, remSec % 60);
                    ProgressStyle style = helper.progressStyle().color(0xFFCC7733, 0xFF994411).textColor(0xFFFFFFFF);
                    tooltip.add(helper.progress(prog, Component.translatable("jade.foodcraft.brew_pct", Math.round(prog * 100), timeStr), style, BoxStyle.getNestedBox(), true));
                } else if (!items.isEmpty()) {
                    addItemRow(tooltip, helper, items);
                }
            }
            case "beverage_making" -> {
                boolean active = data.getBoolean("Active");
                boolean cooling = data.getBoolean("IsCooling");
                ItemStack out = parseStack(data, "Output", registries);
                ItemStack hint = parseStack(data, "Hint", registries);
                ItemStack ing = parseStack(data, "Ingredient", registries);
                ItemStack coolant = parseStack(data, "Coolant", registries);
                ItemStack fuel = parseStack(data, "Fuel", registries);

                if (!out.isEmpty()) {
                    tooltip.add(helper.smallItem(out));
                    tooltip.append(Component.literal(" " + out.getHoverName().getString()).withStyle(ChatFormatting.GREEN));
                    tooltip.add(Component.translatable("jade.foodcraft.ready_take").withStyle(ChatFormatting.GREEN));
                } else if (active) {
                    if (!hint.isEmpty()) {
                        tooltip.add(helper.smallItem(hint));
                        tooltip.append(Component.literal(" " + hint.getHoverName().getString()).withStyle(cooling ? ChatFormatting.AQUA : ChatFormatting.GOLD));
                    }
                    int cook = data.getInt("CookingTime");
                    int max = Math.max(1, data.getInt("MaxTime"));
                    float prog = Math.clamp((float) (max - cook) / max, 0.0F, 1.0F);
                    ProgressStyle style = cooling
                        ? helper.progressStyle().color(0xFF55DDFF, 0xFF2299CC).textColor(0xFFFFFFFF)
                        : helper.progressStyle().color(0xFFFF8833, 0xFFDD4411).textColor(0xFFFFFFFF);
                    tooltip.add(helper.progress(prog, Component.translatable("jade.foodcraft.beverage_pct", Math.round(prog * 100)), style, BoxStyle.getNestedBox(), true));
                } else if (!ing.isEmpty()) {
                    tooltip.add(helper.smallItem(ing));
                    tooltip.append(Component.literal(" " + ing.getHoverName().getString() + " x" + ing.getCount()).withStyle(ChatFormatting.WHITE));
                }

                if (!coolant.isEmpty() || !fuel.isEmpty()) {
                    tooltip.add(Component.translatable("jade.foodcraft.beverage_energy", coolant.getCount(), fuel.getCount()).withStyle(ChatFormatting.YELLOW));
                }
            }
            case "chopping_board" -> {
                List<ItemStack> items = parseList(data.getList("Items", Tag.TAG_COMPOUND), registries);
                if (!items.isEmpty()) {
                    addItemRow(tooltip, helper, items);
                    tooltip.add(Component.translatable("jade.foodcraft.chopping_hint").withStyle(ChatFormatting.YELLOW));
                }
            }
        }
    }

    private static void saveIfNotEmpty(CompoundTag tag, String key, ItemStack stack, HolderLookup.Provider registries) {
        if (!stack.isEmpty()) {
            tag.put(key, stack.save(registries));
        }
    }

    private static ItemStack parseStack(CompoundTag tag, String key, HolderLookup.Provider registries) {
        if (!tag.contains(key, Tag.TAG_COMPOUND)) {
            return ItemStack.EMPTY;
        }
        return ItemStack.parseOptional(registries, tag.getCompound(key));
    }

    private static List<ItemStack> parseList(ListTag listTag, HolderLookup.Provider registries) {
        List<ItemStack> result = new ArrayList<>(listTag.size());
        for (int i = 0; i < listTag.size(); i++) {
            ItemStack s = ItemStack.parseOptional(registries, listTag.getCompound(i));
            if (!s.isEmpty()) {
                result.add(s);
            }
        }
        return result;
    }

    private static void addItemRow(ITooltip tooltip, IElementHelper helper, List<ItemStack> items) {
        if (items.isEmpty()) {
            return;
        }
        tooltip.add(helper.smallItem(items.get(0)));
        for (int i = 1; i < items.size(); i++) {
            tooltip.append(helper.smallItem(items.get(i)));
        }
    }
}
