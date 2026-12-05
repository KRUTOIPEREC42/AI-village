package com.aivillage.village;

import com.aivillage.config.VillageConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

/**
 * Одна стройка. Прогресс измеряется в тиках "работы одного строителя".
 * Постройка появляется стадиями (STAGES штук), а не мгновенно.
 */
public class ConstructionProject {
    public static final int STAGES = 4;
    public static final double TICKS_PER_DAY = 24000.0;

    private final BuildingType type;
    private final BlockPos origin;
    private final double totalTicks;
    private double progress;
    private int builtStages;

    public ConstructionProject(BuildingType type, BlockPos origin) {
        this(type, origin, type.getDays() * TICKS_PER_DAY * VillageConfig.BUILD_TIME_MULTIPLIER.get(), 0, 0);
    }

    private ConstructionProject(BuildingType type, BlockPos origin, double totalTicks, double progress, int builtStages) {
        this.type = type;
        this.origin = origin;
        this.totalTicks = Math.max(1.0, totalTicks);
        this.progress = progress;
        this.builtStages = builtStages;
    }

    public BuildingType getType() { return type; }
    public BlockPos getOrigin() { return origin; }
    public double getTotalTicks() { return totalTicks; }
    public double getProgress() { return progress; }
    public int getBuiltStages() { return builtStages; }

    public void addProgress(double ticks) { this.progress += ticks; }
    public void markStageBuilt() { this.builtStages++; }

    public boolean isComplete() { return progress >= totalTicks; }

    /** Сколько стадий уже должно быть видно: 1 сразу (фундамент), потом по мере прогресса. */
    public int stagesToShow() {
        int s = 1 + (int) (progress / totalTicks * (STAGES - 1));
        return Math.min(STAGES, s);
    }

    public int percent() {
        return (int) Math.min(100, Math.round(progress / totalTicks * 100.0));
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("Type", type.getId());
        tag.putLong("Origin", origin.asLong());
        tag.putDouble("Total", totalTicks);
        tag.putDouble("Progress", progress);
        tag.putInt("Built", builtStages);
        return tag;
    }

    public static ConstructionProject load(CompoundTag tag) {
        return new ConstructionProject(
                BuildingType.byId(tag.getString("Type")),
                BlockPos.of(tag.getLong("Origin")),
                tag.getDouble("Total"),
                tag.getDouble("Progress"),
                tag.getInt("Built"));
    }
}
