package com.volchonok.registry;

import com.volchonok.VolchonokMod;
import com.volchonok.item.AlphaFangItem;
import com.volchonok.item.AntidoteItem;
import com.volchonok.item.WolfsbaneItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, VolchonokMod.MODID);

    public static final RegistryObject<Item> ALPHA_FANG = ITEMS.register("alpha_fang",
            () -> new AlphaFangItem(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC)));

    public static final RegistryObject<Item> WOLFSBANE = ITEMS.register("wolfsbane",
            () -> new WolfsbaneItem(new Item.Properties().stacksTo(32)));

    public static final RegistryObject<Item> ANTIDOTE = ITEMS.register("antidote",
            () -> new AntidoteItem(new Item.Properties().stacksTo(8).rarity(Rarity.RARE)));

    public static final RegistryObject<Item> MOUNTAIN_ASH = ITEMS.register("mountain_ash",
            () -> new BlockItem(ModBlocks.MOUNTAIN_ASH.get(), new Item.Properties()));

    private ModItems() { }
}
