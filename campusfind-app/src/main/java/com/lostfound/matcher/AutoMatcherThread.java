package com.lostfound.matcher;

import com.lostfound.item.Item;

public class AutoMatcherThread extends Thread {

    private final Item[] items;
    private final int count;
    private final Object lock;
    private final FinderLogThread logThread;
    private int matchesFound = 0;

    public AutoMatcherThread(Item[] items, int count, Object lock, FinderLogThread logThread) {
        this.items = items;
        this.count = count;
        this.lock = lock;
        this.logThread = logThread;
    }

    public int getMatchesFound() {
        return matchesFound;
    }

    @Override
    public void run() {
        synchronized (lock) {
            while (!logThread.isReady()) {
                try {
                    lock.wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }

            Matcher matcher = new Matcher();
            System.out.println("[AutoMatcherThread] Scanning for LOST <-> FOUND matches...");
            for (int i = 0; i < count; i++) {
                if (items[i] != null && "LOST".equalsIgnoreCase(items[i].getItemType())) {
                    for (int j = 0; j < count; j++) {
                        if (items[j] != null && "FOUND".equalsIgnoreCase(items[j].getItemType()) && !items[j].isClaimed()) {
                            if (matcher.isPotentialMatch(items[i], items[j])) {
                                matchesFound++;
                                System.out.println("  Match #" + matchesFound + ": LOST '" + items[i].getItemName()
                                        + "' <-> FOUND '" + items[j].getItemName() + "'");
                            }
                        }
                    }
                }
            }
            if (matchesFound == 0) {
                System.out.println("  No automatic matches found.");
            }
        }
    }
}
