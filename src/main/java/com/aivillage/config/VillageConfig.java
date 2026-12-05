package com.aivillage.config;

import net.minecraftforge.common.ForgeConfigSpec;

public class VillageConfig {
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.DoubleValue BUILD_TIME_MULTIPLIER;
    public static final ForgeConfigSpec.DoubleValue NIGHT_SPEED;
    public static final ForgeConfigSpec.DoubleValue RAIN_SPEED;
    public static final ForgeConfigSpec.IntValue VILLAGE_RADIUS;
    public static final ForgeConfigSpec.IntValue MAX_BUILDERS;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();

        b.push("construction");
        BUILD_TIME_MULTIPLIER = b
                .comment("Множитель времени стройки. 1.0 = дом ~3.5 игровых дня, 0.1 = в 10 раз быстрее (для тестов).")
                .defineInRange("buildTimeMultiplier", 1.0, 0.001, 100.0);
        NIGHT_SPEED = b
                .comment("Скорость стройки ночью (1.0 = как днём, 0 = ночью не строят).")
                .defineInRange("nightSpeed", 0.5, 0.0, 1.0);
        RAIN_SPEED = b
                .comment("Множитель скорости стройки во время дождя.")
                .defineInRange("rainSpeed", 0.75, 0.0, 1.0);
        MAX_BUILDERS = b
                .comment("Сколько жителей максимум ускоряют одну стройку.")
                .defineInRange("maxBuilders", 4, 1, 16);
        b.pop();

        b.push("village");
        VILLAGE_RADIUS = b
                .comment("Радиус деревни вокруг Центра деревни (в блоках). Жители в этом радиусе считаются строителями.")
                .defineInRange("villageRadius", 48, 8, 128);
        b.pop();

        SPEC = b.build();
    }
}
