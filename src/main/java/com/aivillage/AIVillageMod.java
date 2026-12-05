package com.aivillage;

import com.aivillage.config.VillageConfig;
import com.aivillage.registry.ModBlockEntities;
import com.aivillage.registry.ModBlocks;
import com.aivillage.registry.ModCreativeTabs;
import com.aivillage.registry.ModItems;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(AIVillageMod.MODID)
public class AIVillageMod {
    public static final String MODID = "aivillage";

    public AIVillageMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();

        ModBlocks.BLOCKS.register(bus);
        ModItems.ITEMS.register(bus);
        ModBlockEntities.BLOCK_ENTITIES.register(bus);
        ModCreativeTabs.TABS.register(bus);

        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, VillageConfig.SPEC);
    }
}
