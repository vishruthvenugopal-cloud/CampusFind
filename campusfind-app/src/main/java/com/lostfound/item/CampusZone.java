package com.lostfound.item;

public enum CampusZone {
    MAIN_BLOCK("Main Academic Block"),
    CANTEEN("Central Canteen"),
    LIBRARY("Central Library"),
    SPORTS("Sports Complex"),
    HOSTEL("Student Hostel");

    private final String displayName;

    CampusZone(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static void printAllZones() {
        System.out.println("Available Campus Zones:");
        for (CampusZone zone : CampusZone.values()) {
            System.out.println("  - " + zone.name() + " (" + zone.getDisplayName() + ")");
        }
    }

    public static CampusZone parseZone(String input) {
        if (input == null || input.trim().isEmpty()) {
            return MAIN_BLOCK;
        }
        String normalized = input.trim().toUpperCase().replace(" ", "_");
        return CampusZone.valueOf(normalized);
    }
}
