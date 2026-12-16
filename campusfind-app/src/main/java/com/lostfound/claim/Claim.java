package com.lostfound.claim;

public class Claim {

    private String studentName;
    private String itemName;
    private String answer;
    private boolean approved;

    // Constructor
    public Claim(String studentName, String itemName, String answer) {
        this.studentName = studentName;
        this.itemName = itemName;
        this.answer = answer;
        this.approved = false;
    }

    // Getter methods
    public String getStudentName() {
        return studentName;
    }

    public String getItemName() {
        return itemName;
    }

    public String getAnswer() {
        return answer;
    }

    public boolean isApproved() {
        return approved;
    }

    // Approve claim
    public void setApproved(boolean approved) {
        this.approved = approved;
    }
}