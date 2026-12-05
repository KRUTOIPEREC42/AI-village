package com.aivillage.village;

/**
 * Типы построек. days - сколько ИГРОВЫХ дней строится при одном строителе и ясной погоде.
 * Один игровой день = 24000 тиков = 20 минут реального времени.
 */
public enum BuildingType {
    WELL("well", "Колодец", 1.0, 3, 3, 5),
    HOUSE("house", "Дом", 3.5, 7, 7, 20),
    WALL("wall", "Участок стены", 5.0, 12, 2, 40);

    private final String id;
    private final String displayName;
    private final double days;
    private final int sizeX;
    private final int sizeZ;
    private final int costEmeralds;

    BuildingType(String id, String displayName, double days, int sizeX, int sizeZ, int costEmeralds) {
        this.id = id;
        this.displayName = displayName;
        this.days = days;
        this.sizeX = sizeX;
        this.sizeZ = sizeZ;
        this.costEmeralds = costEmeralds;
    }

    public String getId() { return id; }
    public String getDisplayName() { return displayName; }
    public double getDays() { return days; }
    public int getSizeX() { return sizeX; }
    public int getSizeZ() { return sizeZ; }
    public int getCost() { return costEmeralds; }

    public static BuildingType byId(String id) {
        for (BuildingType t : values()) {
            if (t.id.equals(id)) {
                return t;
            }
        }
        return HOUSE;
    }
}
