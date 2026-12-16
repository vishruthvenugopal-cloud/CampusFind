package com.lostfound.matcher;

import com.lostfound.item.Item;

public class FinderLogThread extends Thread {

    private final Item[] items;
    private final int count;
    private final Object lock;
    private boolean ready = false;

    public FinderLogThread(Item[] items, int count, Object lock) {
        this.items = items;
        this.count = count;
        this.lock = lock;
    }

    public boolean isReady() {
        return ready;
    }

    @Override
    public void run() {
        synchronized (lock) {
            System.out.println("[FinderLogThread] Logging " + count + " registered items...");
            for (int i = 0; i < count; i++) {
                if (items[i] != null) {
                    System.out.println("  Logged: " + items[i].getSummary());
                }
            }
            ready = true;
            lock.notify();
        }
    }
}
