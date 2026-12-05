package com.aivillage.registry;

import com.aivillage.AIVillageMod;
import com.aivillage.block.VillageCenterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, AIVillageMod.MODID);

    public static final RegistryObject<Block> VILLAGE_CENTER = BLOCKS.register("village_center",
            () -> new VillageCenterBlock(BlockBehaviour.Properties.of()
                    .strength(3.0F, 6.0F)
                    .sound(SoundType.WOOD)));
}
