package com.volchonok;

import com.volchonok.data.ModCapabilities;
import com.volchonok.network.ModNetwork;
import com.volchonok.registry.ModBlocks;
import com.volchonok.registry.ModCreativeTabs;
import com.volchonok.registry.ModEffects;
import com.volchonok.registry.ModItems;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(VolchonokMod.MODID)
public class VolchonokMod {
    public static final String MODID = "volchonok";

    public VolchonokMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModBlocks.BLOCKS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModEffects.EFFECTS.register(modBus);
        ModCreativeTabs.TABS.register(modBus);

        modBus.addListener(this::commonSetup);
        modBus.addListener(ModCapabilities::register);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(ModNetwork::register);
    }
}
