package com.lostfound.item;

public class ElectronicGadget extends CampusProperty {

    protected String brand;

    public ElectronicGadget(String itemName, String brand) {
        this(itemName, CampusZone.MAIN_BLOCK, brand);
    }

    public ElectronicGadget(String itemName, CampusZone zone, String brand) {
        super(itemName, zone);
        this.brand = (brand == null || brand.isBlank()) ? "Generic" : brand;
    }

    public String getBrand() {
        return brand;
    }

    @Override
    public String getCategoryDetails() {
        return "Electronic Gadget - Brand: " + brand;
    }

    @Override
    public String getVerificationLevel() {
        return "MODERATE";
    }

    @Override
    public String getSummary() {
        return super.getSummary() + " | " + getCategoryDetails();
    }
}
