package com.lostfound.matcher;

import com.lostfound.item.Item;

public class Matcher {

    public class TagAnalyzer {

        public double computeSimilarityScore(String rawTagsA, String rawTagsB) {
            if (rawTagsA == null || rawTagsB == null || rawTagsA.isBlank() || rawTagsB.isBlank()) {
                return 0.0;
            }
            String[] tagsA = rawTagsA.toLowerCase().trim().split("[,\\s]+");
            String[] tagsB = rawTagsB.toLowerCase().trim().split("[,\\s]+");
            int matches = countMatchingTagsRecursive(tagsA, tagsB, 0);
            int maxLen = Math.max(tagsA.length, tagsB.length);
            return maxLen == 0 ? 0.0 : (double) matches / maxLen;
        }

        // Recursive method to count matching tags
        public int countMatchingTagsRecursive(String[] tagsA, String[] tagsB, int index) {
            if (index >= tagsA.length) {
                return 0;
            }
            int found = 0;
            for (String b : tagsB) {
                if (tagsA[index].equals(b)) {
                    found = 1;
                    break;
                }
            }
            return found + countMatchingTagsRecursive(tagsA, tagsB, index + 1);
        }
    }

    public boolean isPotentialMatch(Item lostItem, Item foundItem) {
        if (lostItem == null || foundItem == null) {
            return false;
        }
        TagAnalyzer analyzer = new TagAnalyzer();
        double score = analyzer.computeSimilarityScore(lostItem.getTags(), foundItem.getTags());
        return score >= 0.5 || lostItem.getItemName().equalsIgnoreCase(foundItem.getItemName());
    }
}
