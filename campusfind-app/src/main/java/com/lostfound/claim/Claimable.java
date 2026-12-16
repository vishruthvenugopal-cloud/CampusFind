package com.lostfound.claim;

import com.lostfound.exception.InvalidClaimAnswerException;
import com.lostfound.exception.ItemAlreadyClaimedException;

public interface Claimable {

    void claimItem(String claimantName, String verificationAnswer)
            throws InvalidClaimAnswerException, ItemAlreadyClaimedException;

    default String formatClaimReceipt(String itemName, String claimantName) {
        return buildReceiptHeader() + "Item: " + itemName + " | Claimed By: " + claimantName;
    }

    static boolean isValidAnswerFormat(String answer) {
        return answer != null && !answer.trim().isEmpty();
    }

    private String buildReceiptHeader() {
        return "[CLAIM RECEIPT] ";
    }
}
