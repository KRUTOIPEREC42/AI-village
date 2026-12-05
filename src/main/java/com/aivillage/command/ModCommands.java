package com.aivillage.command;

import com.aivillage.AIVillageMod;
import com.aivillage.blockentity.VillageCenterBlockEntity;
import com.aivillage.config.VillageConfig;
import com.aivillage.village.BuildingType;
import com.aivillage.village.ConstructionProject;
import com.aivillage.village.VillageData;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Временный способ заказывать стройку (потом заменим на меню на столе мэра).
 * /aivillage build well|house|wall - построить перед игроком, цена списывается из казны.
 */
@Mod.EventBusSubscriber(modid = AIVillageMod.MODID)
public class ModCommands {
    private static final int MAX_QUEUE = 5;

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        LiteralArgumentBuilder<CommandSourceStack> build = Commands.literal("build");
        for (BuildingType type : BuildingType.values()) {
            build.then(Commands.literal(type.getId()).executes(ctx -> build(ctx.getSource(), type)));
        }
        event.getDispatcher().register(Commands.literal("aivillage").then(build));
    }

    private static int build(CommandSourceStack src, BuildingType type) throws CommandSyntaxException {
        ServerPlayer player = src.getPlayerOrException();
        ServerLevel level = src.getLevel();

        VillageCenterBlockEntity center = VillageCenterBlockEntity.findNearest(
                level, player.blockPosition(), VillageConfig.VILLAGE_RADIUS.get() * 2.0);
        if (center == null) {
            src.sendFailure(Component.literal("Рядом нет Центра деревни. Поставьте блок «Центр деревни»."));
            return 0;
        }

        VillageData village = center.getVillage();
        if (village.getProjects().size() >= MAX_QUEUE) {
            src.sendFailure(Component.literal("Очередь строек заполнена (максимум " + MAX_QUEUE + ")."));
            return 0;
        }
        if (!village.trySpend(type.getCost())) {
            src.sendFailure(Component.literal("Не хватает изумрудов в казне: нужно " + type.getCost()
                    + ", есть " + village.getEmeralds() + "."));
            return 0;
        }

        BlockPos origin = computeOrigin(player, type);
        center.startProject(level, new ConstructionProject(type, origin));

        src.sendSuccess(() -> Component.literal("Стройка начата: " + type.getDisplayName()
                + " (~" + type.getDays() + " игровых дн. при одном строителе). Списано изумрудов: " + type.getCost()), false);
        return 1;
    }

    /** Размещаем постройку перед игроком так, чтобы она не накрыла его самого. */
    private static BlockPos computeOrigin(ServerPlayer player, BuildingType type) {
        BlockPos p = player.blockPosition();
        int sx = type.getSizeX();
        int sz = type.getSizeZ();
        int gap = 3;
        int y = p.getY() - 1; // пол постройки вровень с землёй

        return switch (player.getDirection()) {
            case EAST -> new BlockPos(p.getX() + gap, y, p.getZ() - sz / 2);
            case WEST -> new BlockPos(p.getX() - gap - sx + 1, y, p.getZ() - sz / 2);
            case SOUTH -> new BlockPos(p.getX() - sx / 2, y, p.getZ() + gap);
            default -> new BlockPos(p.getX() - sx / 2, y, p.getZ() - gap - sz + 1);
        };
    }
}
