package com.lostfound.claim;

public class Claim {

    private static int nextClaimNumber = 1;

    private Integer claimId;
    private String studentName;
    private String itemName;
    private String answer;
    private boolean approved;

    // Preserved 3-argument constructor
    public Claim(String studentName, String itemName, String answer) {
        this(nextClaimNumber++, studentName, itemName, answer);
    }

    // Overloaded 4-argument constructor using Integer wrapper
    public Claim(Integer claimId, String studentName, String itemName, String answer) {
        this.claimId = claimId;
        this.studentName = studentName;
        this.itemName = itemName;
        this.answer = answer;
        this.approved = false;
    }

    public Integer getClaimId() {
        return claimId;
    }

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

    public void setApproved(boolean approved) {
        this.approved = approved;
    }
}
