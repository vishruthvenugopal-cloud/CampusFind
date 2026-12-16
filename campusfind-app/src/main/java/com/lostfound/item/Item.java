package com.lostfound.item;

import com.lostfound.claim.Claimable;
import com.lostfound.exception.InvalidClaimAnswerException;
import com.lostfound.exception.ItemAlreadyClaimedException;

public class Item extends CampusProperty implements Claimable {

    private String description;
    private String location;
    private String studentName;
    private String itemType;
    private boolean claimed;
    private String verificationQuestion = "What is a distinguishing detail of this item?";
    private String verificationAnswer;
    private String tags;

    // Preserved 5-argument constructor
    public Item(String itemName, String description,
                String location, String studentName,
                String itemType) {
        this(itemName, description, location, studentName, itemType, CampusZone.MAIN_BLOCK, "default", itemName);
    }

    // Overloaded 8-argument constructor
    public Item(String itemName, String description,
                String location, String studentName,
                String itemType, CampusZone zone,
                String verificationAnswer, String tags) {
        super(itemName, zone);
        this.description = description;
        this.location = location;
        this.studentName = studentName;
        this.itemType = itemType;
        this.claimed = false;
        this.verificationAnswer = (verificationAnswer == null || verificationAnswer.isBlank()) ? "default" : verificationAnswer.trim();
        this.tags = (tags == null || tags.isBlank()) ? itemName : tags.trim();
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

    public void setClaimed(boolean claimed) {
        this.claimed = claimed;
    }

    public String getVerificationQuestion() {
        return verificationQuestion;
    }

    public void setVerificationQuestion(String verificationQuestion) {
        if (verificationQuestion != null && !verificationQuestion.isBlank()) {
            this.verificationQuestion = verificationQuestion.trim();
        }
    }

    public String getVerificationAnswer() {
        return verificationAnswer;
    }

    public String getTags() {
        return tags;
    }

    @Override
    public String getCategoryDetails() {
        return "General Campus Item (" + itemType + ")";
    }

    @Override
    public String getSummary() {
        return String.format("%s | Type: %s | Location: %s | Claimed: %s",
                super.getSummary(), itemType, location, claimed ? "Yes" : "No");
    }

    @Override
    public void claimItem(String claimantName, String answer)
            throws InvalidClaimAnswerException, ItemAlreadyClaimedException {
        if (this.claimed) {
            throw new ItemAlreadyClaimedException("Item '" + itemName + "' has already been claimed!");
        }
        if (!Claimable.isValidAnswerFormat(answer) || !this.verificationAnswer.equalsIgnoreCase(answer.trim())) {
            throw new InvalidClaimAnswerException("Verification answer did not match for item '" + itemName + "'.");
        }
        this.claimed = true;
    }
}
