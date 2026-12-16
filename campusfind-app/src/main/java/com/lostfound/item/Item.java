
package com.lostfound.item;

public class Item {

    private String itemName;
    private String description;
    private String location;
    private String studentName;
    private String itemType;
    private boolean claimed;

    // Constructor
    public Item(String itemName, String description,
                String location, String studentName,
                String itemType) {

        this.itemName = itemName;
        this.description = description;
        this.location = location;
        this.studentName = studentName;
        this.itemType = itemType;
        this.claimed = false;
    }

    // Getter methods
    public String getItemName() {
        return itemName;
    }

    public String getDescription() {
        return description;
    }

    public String getLocation() {
        return location;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getItemType() {
        return itemType;
    }

    public boolean isClaimed() {
        return claimed;
    }

    // Setter method
    public void setClaimed(boolean claimed) {
        this.claimed = claimed;
    }
}

