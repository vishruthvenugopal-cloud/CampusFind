package com.lostfound;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import com.lostfound.exception.InvalidClaimAnswerException;
import com.lostfound.exception.ItemAlreadyClaimedException;
import com.lostfound.item.CampusProperty;
import com.lostfound.item.CampusZone;
import com.lostfound.item.ElectronicGadget;
import com.lostfound.item.Item;
import com.lostfound.item.SmartDevice;
import com.lostfound.matcher.AutoMatcherThread;
import com.lostfound.matcher.FinderLogThread;
import com.lostfound.matcher.Matcher;

public class AppTest {

    @Test
    void testRecursiveTagSimilarity() {
        Matcher matcher = new Matcher();
        Matcher.TagAnalyzer analyzer = matcher.new TagAnalyzer();

        double score = analyzer.computeSimilarityScore("blue, bottle, steel", "steel, bottle, cap");
        assertTrue(score >= 0.5, "Expected similarity score >= 0.5 for overlapping tags");
        assertEquals(0.0, analyzer.computeSimilarityScore("", "bottle"));
    }

    @Test
    void testClaimSuccessAndAlreadyClaimedException() throws Exception {
        Item item = new Item("Wallet", "Black leather wallet", "Library", "Alice",
                "FOUND", CampusZone.LIBRARY, "ID-101", "wallet, black");

        item.claimItem("Bob", "ID-101");
        assertTrue(item.isClaimed());

        assertThrows(ItemAlreadyClaimedException.class, () -> item.claimItem("Charlie", "ID-101"));
    }

    @Test
    void testInvalidClaimAnswerException() {
        Item item = new Item("Keys", "Silver key ring", "Canteen", "Alice",
                "FOUND", CampusZone.CANTEEN, "3 keys", "keys, silver");

        assertThrows(InvalidClaimAnswerException.class, () -> item.claimItem("Bob", "wrong"));
        assertFalse(item.isClaimed());
    }

    @Test
    void testDynamicMethodDispatchAndHierarchy() {
        int before = CampusProperty.getTotalPropertiesCreated();
        CampusProperty gadget = new ElectronicGadget("Earbuds", CampusZone.SPORTS, "Sony");
        CampusProperty smart = new SmartDevice("Watch", CampusZone.HOSTEL, "Apple", "SN-001");

        assertTrue(gadget.getCategoryDetails().contains("Electronic Gadget"));
        assertTrue(smart.getCategoryDetails().contains("Smart Device"));
        assertEquals("MODERATE", gadget.getVerificationLevel());
        assertEquals("HIGH", smart.getVerificationLevel());
        assertEquals(before + 2, CampusProperty.getTotalPropertiesCreated());
    }

    @Test
    void testCampusZoneEnumAndThreads() throws InterruptedException {
        assertEquals(5, CampusZone.values().length);
        assertEquals(CampusZone.LIBRARY, CampusZone.parseZone("library"));

        Item[] items = new Item[2];
        items[0] = new Item("Laptop", "Silver laptop", "Lab", "A", "LOST", CampusZone.MAIN_BLOCK, "default", "laptop, silver");
        items[1] = new Item("Laptop", "Found laptop", "Lab", "B", "FOUND", CampusZone.MAIN_BLOCK, "abc", "laptop, silver");

        Object lock = new Object();
        FinderLogThread logThread = new FinderLogThread(items, 2, lock);
        AutoMatcherThread matcherThread = new AutoMatcherThread(items, 2, lock, logThread);

        matcherThread.start();
        logThread.start();
        logThread.join();
        matcherThread.join();

        assertTrue(logThread.isReady());
        assertEquals(1, matcherThread.getMatchesFound());
    }
}
