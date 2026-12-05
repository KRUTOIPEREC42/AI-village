package com.aivillage.village;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Данные одной деревни: мэр, казна (изумруды), очередь строек. */
public class VillageData {
    private UUID mayor;
    private int emeralds;
    private final List<ConstructionProject> projects = new ArrayList<>();

    public UUID getMayor() { return mayor; }
    public void setMayor(UUID mayor) { this.mayor = mayor; }

    public int getEmeralds() { return emeralds; }
    public void addEmeralds(int amount) { this.emeralds += amount; }

    public boolean trySpend(int amount) {
        if (emeralds < amount) {
            return false;
        }
        emeralds -= amount;
        return true;
    }

    public List<ConstructionProject> getProjects() { return projects; }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        if (mayor != null) {
            tag.putUUID("Mayor", mayor);
        }
        tag.putInt("Emeralds", emeralds);
        ListTag list = new ListTag();
        for (ConstructionProject p : projects) {
            list.add(p.save());
        }
        tag.put("Projects", list);
        return tag;
    }

    public static VillageData load(CompoundTag tag) {
        VillageData data = new VillageData();
        if (tag.hasUUID("Mayor")) {
            data.mayor = tag.getUUID("Mayor");
        }
        data.emeralds = tag.getInt("Emeralds");
        ListTag list = tag.getList("Projects", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            data.projects.add(ConstructionProject.load(list.getCompound(i)));
        }
        return data;
    }
}
