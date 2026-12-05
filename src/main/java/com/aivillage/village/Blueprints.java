package com.aivillage.village;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/**
 * Процедурные чертежи (временные). Каждая постройка делится на 4 стадии.
 * origin - угол постройки с минимальными X/Z, на уровне пола.
 * Позже можно заменить на загрузку NBT-структур с красивыми зданиями.
 */
public final class Blueprints {
    private Blueprints() {}

    public static void buildStage(ServerLevel level, BlockPos o, BuildingType type, int stage) {
        switch (type) {
            case WELL -> well(level, o, stage);
            case HOUSE -> house(level, o, stage);
            case WALL -> wall(level, o, stage);
        }
    }

    private static void set(ServerLevel l, BlockPos o, int x, int y, int z, BlockState s) {
        l.setBlock(o.offset(x, y, z), s, Block.UPDATE_ALL);
    }

    private static void setQuiet(ServerLevel l, BlockPos o, int x, int y, int z, BlockState s) {
        l.setBlock(o.offset(x, y, z), s, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }

    private static void fill(ServerLevel l, BlockPos o, int x1, int y1, int z1, int x2, int y2, int z2, BlockState s) {
        for (int x = x1; x <= x2; x++) {
            for (int y = y1; y <= y2; y++) {
                for (int z = z1; z <= z2; z++) {
                    set(l, o, x, y, z, s);
                }
            }
        }
    }

    // ---------- Колодец 3x3 ----------
    private static void well(ServerLevel l, BlockPos o, int stage) {
        BlockState air = Blocks.AIR.defaultBlockState();
        switch (stage) {
            case 0 -> {
                fill(l, o, 0, 1, 0, 2, 5, 2, air);
                fill(l, o, 0, 0, 0, 2, 0, 2, Blocks.COBBLESTONE.defaultBlockState());
            }
            case 1 -> {
                for (int x = 0; x <= 2; x++) {
                    for (int z = 0; z <= 2; z++) {
                        if (x == 1 && z == 1) {
                            set(l, o, x, 0, z, Blocks.WATER.defaultBlockState());
                        } else {
                            set(l, o, x, 1, z, Blocks.COBBLESTONE.defaultBlockState());
                        }
                    }
                }
            }
            case 2 -> {
                BlockState fence = Blocks.OAK_FENCE.defaultBlockState();
                for (int x = 0; x <= 2; x += 2) {
                    for (int z = 0; z <= 2; z += 2) {
                        set(l, o, x, 2, z, fence);
                        set(l, o, x, 3, z, fence);
                    }
                }
            }
            case 3 -> {
                fill(l, o, 0, 4, 0, 2, 4, 2, Blocks.OAK_PLANKS.defaultBlockState());
                set(l, o, 1, 3, 1, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
            }
        }
    }

    // ---------- Дом 7x7 ----------
    private static void house(ServerLevel l, BlockPos o, int stage) {
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState planks = Blocks.OAK_PLANKS.defaultBlockState();
        switch (stage) {
            case 0 -> {
                fill(l, o, 0, 1, 0, 6, 6, 6, air);
                fill(l, o, 0, 0, 0, 6, 0, 6, Blocks.COBBLESTONE.defaultBlockState());
            }
            case 1 -> {
                BlockState log = Blocks.OAK_LOG.defaultBlockState();
                for (int y = 1; y <= 3; y++) {
                    for (int x = 0; x <= 6; x++) {
                        for (int z = 0; z <= 6; z++) {
                            boolean edge = x == 0 || x == 6 || z == 0 || z == 6;
                            if (!edge) continue;
                            boolean corner = (x == 0 || x == 6) && (z == 0 || z == 6);
                            set(l, o, x, y, z, corner ? log : planks);
                        }
                    }
                }
                // проём под дверь и окна
                set(l, o, 3, 1, 0, air);
                set(l, o, 3, 2, 0, air);
                BlockState pane = Blocks.GLASS_PANE.defaultBlockState();
                set(l, o, 0, 2, 3, pane);
                set(l, o, 6, 2, 3, pane);
                set(l, o, 3, 2, 6, pane);
            }
            case 2 -> {
                fill(l, o, 0, 4, 0, 6, 4, 6, planks);
                fill(l, o, 1, 5, 1, 5, 5, 5, planks);
                fill(l, o, 2, 6, 2, 4, 6, 4, planks);
            }
            case 3 -> {
                BlockState door = Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.NORTH);
                set(l, o, 3, 1, 0, door.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
                set(l, o, 3, 2, 0, door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));

                // кровать: жители смогут её занять (POI регистрируется автоматически)
                BlockState bed = Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.SOUTH);
                setQuiet(l, o, 1, 1, 4, bed.setValue(BedBlock.PART, BedPart.FOOT));
                setQuiet(l, o, 1, 1, 5, bed.setValue(BedBlock.PART, BedPart.HEAD));

                set(l, o, 5, 1, 5, Blocks.CRAFTING_TABLE.defaultBlockState());
                set(l, o, 5, 1, 1, Blocks.TORCH.defaultBlockState());
                set(l, o, 1, 1, 1, Blocks.TORCH.defaultBlockState());
            }
        }
    }

    // ---------- Участок стены 12x2, высота 5 + зубцы ----------
    private static void wall(ServerLevel l, BlockPos o, int stage) {
        BlockState bricks = Blocks.STONE_BRICKS.defaultBlockState();
        switch (stage) {
            case 0 -> {
                fill(l, o, 0, 1, 0, 11, 7, 1, Blocks.AIR.defaultBlockState());
                fill(l, o, 0, 0, 0, 11, 0, 1, Blocks.COBBLESTONE.defaultBlockState());
            }
            case 1 -> fill(l, o, 0, 1, 0, 11, 2, 1, bricks);
            case 2 -> fill(l, o, 0, 3, 0, 11, 4, 1, bricks);
            case 3 -> {
                for (int x = 0; x <= 11; x += 2) {
                    set(l, o, x, 5, 0, bricks);
                }
                set(l, o, 0, 5, 1, Blocks.TORCH.defaultBlockState());
                set(l, o, 11, 5, 1, Blocks.TORCH.defaultBlockState());
            }
        }
    }
}
