package com.volchonok.registry;

import com.volchonok.VolchonokMod;
import com.volchonok.block.MountainAshBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, VolchonokMod.MODID);

    public static final RegistryObject<Block> MOUNTAIN_ASH = BLOCKS.register("mountain_ash",
            () -> new MountainAshBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .noCollission()
                    .noOcclusion()
                    .instabreak()
                    .sound(SoundType.SAND)
                    .pushReaction(PushReaction.DESTROY)));

    private ModBlocks() { }
}
