package com.aivillage.blockentity;

import com.aivillage.config.VillageConfig;
import com.aivillage.registry.ModBlockEntities;
import com.aivillage.village.Blueprints;
import com.aivillage.village.ConstructionProject;
import com.aivillage.village.VillageData;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class VillageCenterBlockEntity extends BlockEntity {
    /** Загруженные центры деревень по измерениям (чтобы команды находили ближайший центр). */
    private static final Map<ResourceKey<Level>, Set<BlockPos>> CENTERS = new ConcurrentHashMap<>();

    private VillageData village = new VillageData();

    public VillageCenterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.VILLAGE_CENTER.get(), pos, state);
    }

    public VillageData getVillage() {
        return village;
    }

    // ---------- регистрация центров ----------

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide) {
            CENTERS.computeIfAbsent(level.dimension(), k -> ConcurrentHashMap.newKeySet()).add(worldPosition);
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (level != null && !level.isClientSide) {
            Set<BlockPos> set = CENTERS.get(level.dimension());
            if (set != null) {
                set.remove(worldPosition);
            }
        }
    }

    public static VillageCenterBlockEntity findNearest(ServerLevel level, BlockPos from, double maxDistance) {
        Set<BlockPos> set = CENTERS.get(level.dimension());
        if (set == null) {
            return null;
        }
        VillageCenterBlockEntity best = null;
        double bestDist = maxDistance * maxDistance;
        for (BlockPos pos : set) {
            double d = pos.distSqr(from);
            if (d <= bestDist && level.getBlockEntity(pos) instanceof VillageCenterBlockEntity be) {
                bestDist = d;
                best = be;
            }
        }
        return best;
    }

    // ---------- стройка ----------

    public void startProject(ServerLevel level, ConstructionProject project) {
        village.getProjects().add(project);
        catchUpStages(level, project); // сразу появляется разметка и фундамент
        setChanged();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, VillageCenterBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        if (be.village.getProjects().isEmpty() || serverLevel.getGameTime() % 20 != 0) {
            return;
        }
        be.processConstruction(serverLevel);
    }

    private void processConstruction(ServerLevel level) {
        // строится одна постройка за раз, остальные ждут в очереди
        ConstructionProject project = village.getProjects().get(0);

        double speed = currentSpeed(level);
        if (speed <= 0) {
            return; // нет строителей, ночь с nightSpeed=0 и т.п.
        }

        project.addProgress(20.0 * speed); // вызываем раз в 20 тиков
        catchUpStages(level, project);

        if (project.isComplete()) {
            village.getProjects().remove(0);
            announce(level, project.getType().getDisplayName() + " построен(а)!");
        }
        setChanged();
    }

    private void catchUpStages(ServerLevel level, ConstructionProject project) {
        if (!level.isLoaded(project.getOrigin())) {
            return;
        }
        while (project.getBuiltStages() < project.stagesToShow()
                || (project.isComplete() && project.getBuiltStages() < ConstructionProject.STAGES)) {
            Blueprints.buildStage(level, project.getOrigin(), project.getType(), project.getBuiltStages());
            project.markStageBuilt();
            if (project.getBuiltStages() > 1) {
                announce(level, project.getType().getDisplayName() + ": готов этап "
                        + project.getBuiltStages() + "/" + ConstructionProject.STAGES);
            }
        }
    }

    /** Скорость прогресса за 1 тик: зависит от числа строителей, времени суток и погоды. */
    public double currentSpeed(ServerLevel level) {
        int builders = countBuilders(level);
        if (builders == 0) {
            return 0;
        }
        double speed = 1.0 + 0.5 * (builders - 1);

        long dayTime = level.getDayTime() % 24000L;
        if (dayTime >= 13000L) {
            speed *= VillageConfig.NIGHT_SPEED.get();
        }
        if (level.isRaining()) {
            speed *= VillageConfig.RAIN_SPEED.get();
        }
        return speed;
    }

    public int countBuilders(ServerLevel level) {
        int radius = VillageConfig.VILLAGE_RADIUS.get();
        List<Villager> villagers = level.getEntitiesOfClass(Villager.class,
                new AABB(worldPosition).inflate(radius),
                v -> v.isAlive() && !v.isBaby());
        return Math.min(villagers.size(), VillageConfig.MAX_BUILDERS.get());
    }

    private void announce(ServerLevel level, String text) {
        double r = VillageConfig.VILLAGE_RADIUS.get() * 2.0;
        for (ServerPlayer player : level.players()) {
            if (player.blockPosition().distSqr(worldPosition) <= r * r) {
                player.sendSystemMessage(Component.literal("[Деревня] " + text));
            }
        }
    }

    public void sendStatus(Player player) {
        player.sendSystemMessage(Component.literal("=== Деревня ==="));
        player.sendSystemMessage(Component.literal("Казна: " + village.getEmeralds() + " изумрудов"));

        if (village.getProjects().isEmpty()) {
            player.sendSystemMessage(Component.literal("Строек нет. Начать: /aivillage build well|house|wall"));
            return;
        }

        double speed = level instanceof ServerLevel sl ? currentSpeed(sl) : 0;
        int index = 1;
        for (ConstructionProject p : village.getProjects()) {
            String line = index + ". " + p.getType().getDisplayName() + " - " + p.percent() + "%";
            if (index == 1) {
                if (speed > 0) {
                    double daysLeft = (p.getTotalTicks() - p.getProgress()) / speed / ConstructionProject.TICKS_PER_DAY;
                    line += String.format(" (осталось ~%.1f дн.)", Math.max(0, daysLeft));
                } else {
                    line += " (нет строителей или стройка стоит)";
                }
            } else {
                line += " (в очереди)";
            }
            player.sendSystemMessage(Component.literal(line));
            index++;
        }
    }

    // ---------- сохранение ----------

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("Village", village.save());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("Village")) {
            village = VillageData.load(tag.getCompound("Village"));
        }
    }
}
