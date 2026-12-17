package com.lostfound.item;

public abstract class CampusProperty {

    public static final String CAMPUS_CODE = "CF-2026";
    private static int totalPropertiesCreated = 0;

    protected final String propertyId;
    protected String itemName;
    protected CampusZone zone;

    public CampusProperty(String itemName) {
        this(itemName, CampusZone.MAIN_BLOCK);
    }

    public CampusProperty(String itemName, CampusZone zone) {
        totalPropertiesCreated++;
        this.propertyId = CAMPUS_CODE + "-" + String.format("%03d", totalPropertiesCreated);
        this.itemName = itemName;
        this.zone = zone != null ? zone : CampusZone.MAIN_BLOCK;
    }

    public static int getTotalPropertiesCreated() {
        return totalPropertiesCreated;
    }

    public String getPropertyId() {
        return propertyId;
    }

    public String getItemName() {
        return itemName;
    }

    public CampusZone getZone() {
        return zone;
    }

    public abstract String getCategoryDetails();

    public String getVerificationLevel() {
        return "STANDARD";
    }

    public String getSummary() {
        return String.format("[%s] %s (Zone: %s)", propertyId, itemName, zone.name());
    }
}
