package dev.lasm.foodcraft.compat.jade;

import dev.lasm.foodcraft.block.BaseMachineBlock;
import dev.lasm.foodcraft.block.entity.BaseBlockEntity;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@WailaPlugin
public class FoodCraftJadePlugin implements IWailaPlugin {
    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(MachineJadeProvider.INSTANCE, BaseBlockEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(MachineJadeProvider.INSTANCE, BaseMachineBlock.class);
    }
}
