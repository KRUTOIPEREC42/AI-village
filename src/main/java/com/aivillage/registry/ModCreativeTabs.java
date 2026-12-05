package com.aivillage.registry;

import com.aivillage.AIVillageMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, AIVillageMod.MODID);

    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.aivillage"))
                    .icon(() -> new ItemStack(ModItems.VILLAGE_CENTER.get()))
                    .displayItems((params, out) -> out.accept(ModItems.VILLAGE_CENTER.get()))
                    .build());
}
