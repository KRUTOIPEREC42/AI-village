package com.aivillage.registry;

import com.aivillage.AIVillageMod;
import com.aivillage.blockentity.VillageCenterBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, AIVillageMod.MODID);

    public static final RegistryObject<BlockEntityType<VillageCenterBlockEntity>> VILLAGE_CENTER =
            BLOCK_ENTITIES.register("village_center",
                    () -> BlockEntityType.Builder.of(VillageCenterBlockEntity::new,
                            ModBlocks.VILLAGE_CENTER.get()).build(null));
}
