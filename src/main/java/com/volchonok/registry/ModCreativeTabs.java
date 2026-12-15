package com.volchonok.registry;

import com.volchonok.VolchonokMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, VolchonokMod.MODID);

    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.volchonok"))
                    .icon(() -> new ItemStack(ModItems.ALPHA_FANG.get()))
                    .displayItems((params, output) -> {
                        output.accept(ModItems.ALPHA_FANG.get());
                        output.accept(ModItems.WOLFSBANE.get());
                        output.accept(ModItems.ANTIDOTE.get());
                        output.accept(ModItems.MOUNTAIN_ASH.get());
                    })
                    .build());

    private ModCreativeTabs() { }
}
