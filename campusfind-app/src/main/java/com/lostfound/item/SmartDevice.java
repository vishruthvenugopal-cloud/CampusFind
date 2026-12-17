package com.lostfound.item;

public class SmartDevice extends ElectronicGadget {

    private String serialNumber;

    public SmartDevice(String itemName, String brand, String serialNumber) {
        this(itemName, CampusZone.MAIN_BLOCK, brand, serialNumber);
    }

    public SmartDevice(String itemName, CampusZone zone, String brand, String serialNumber) {
        super(itemName, zone, brand);
        this.serialNumber = (serialNumber == null || serialNumber.isBlank()) ? "N/A" : serialNumber;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    @Override
    public String getCategoryDetails() {
        return "Smart Device - Brand: " + brand + ", Serial: " + serialNumber;
    }

    @Override
    public String getVerificationLevel() {
        return "HIGH";
    }

    @Override
    public String getSummary() {
        return super.getSummary() + " | Serial: " + serialNumber;
    }
}
