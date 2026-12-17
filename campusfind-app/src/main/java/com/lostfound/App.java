package com.lostfound;

import java.util.Scanner;
import com.lostfound.claim.Claim;
import com.lostfound.claim.Claimable;
import com.lostfound.exception.InvalidClaimAnswerException;
import com.lostfound.exception.ItemAlreadyClaimedException;
import com.lostfound.item.CampusProperty;
import com.lostfound.item.CampusZone;
import com.lostfound.item.ElectronicGadget;
import com.lostfound.item.Item;
import com.lostfound.item.SmartDevice;
import com.lostfound.matcher.AutoMatcherThread;
import com.lostfound.matcher.FinderLogThread;

public class App {

    private static final int BLOCKS = 3;
    private static final int LOCKERS_PER_BLOCK = 4;

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        Item[] items = new Item[100];
        String[][] lockers = new String[BLOCKS][LOCKERS_PER_BLOCK];
        int totalCount = 0;
        int choice = 0;

        do {
            System.out.println("\n==================================");
            System.out.println("          CAMPUSFIND (" + CampusProperty.CAMPUS_CODE + ")");
            System.out.println("   Campus Lost and Found System");
            System.out.println("==================================");
            System.out.println("1. Report Lost Item");
            System.out.println("2. Register Found Item");
            System.out.println("3. Search for an Item");
            System.out.println("4. Claim an Item");
            System.out.println("5. View Lockers & Smart Devices");
            System.out.println("6. Run Auto-Matcher & Finder Log");
            System.out.println("7. Exit");
            System.out.print("\nEnter your choice: ");

            try {
                choice = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a number between 1 and 7.");
                continue;
            }

            switch (choice) {
                case 1: {
                    if (totalCount == items.length) {
                        System.out.println("Item storage is full!");
                        break;
                    }
                    System.out.println("\n--- REPORT LOST ITEM ---");
                    System.out.print("Enter item name: ");
                    String name = sc.nextLine();
                    System.out.print("Enter description: ");
                    String description = sc.nextLine();
                    System.out.print("Enter lost location: ");
                    String location = sc.nextLine();
                    System.out.print("Enter your name: ");
                    String student = sc.nextLine();
                    CampusZone zone = promptZone(sc);
                    System.out.print("Enter tags (comma-separated): ");
                    String tags = sc.nextLine();

                    items[totalCount++] = new Item(name, description, location, student, "LOST", zone, "default", tags);
                    System.out.println("Lost item reported successfully!");
                    break;
                }

                case 2: {
                    if (totalCount == items.length) {
                        System.out.println("Item storage is full!");
                        break;
                    }
                    System.out.println("\n--- REGISTER FOUND ITEM ---");
                    System.out.print("Enter item name: ");
                    String name = sc.nextLine();
                    System.out.print("Enter description: ");
                    String description = sc.nextLine();
                    System.out.print("Enter found location: ");
                    String location = sc.nextLine();
                    System.out.print("Enter your name: ");
                    String student = sc.nextLine();
                    CampusZone zone = promptZone(sc);
                    System.out.print("Enter verification question for claimant: ");
                    String question = sc.nextLine();
                    System.out.print("Enter verification answer for claimant: ");
                    String answer = sc.nextLine();
                    System.out.print("Enter tags (comma-separated): ");
                    String tags = sc.nextLine();

                    Item foundItem = new Item(name, description, location, student, "FOUND", zone, answer, tags);
                    foundItem.setVerificationQuestion(question);
                    items[totalCount++] = foundItem;
                    assignToLocker(lockers, foundItem.getItemName());
                    System.out.println("Found item registered successfully!");
                    break;
                }

                case 3: {
                    System.out.println("\n--- SEARCH FOR AN ITEM ---");
                    System.out.print("Enter item name: ");
                    String searchName = sc.nextLine();
                    boolean itemFound = false;

                    for (int i = 0; i < totalCount; i++) {
                        if (items[i].getItemName().equalsIgnoreCase(searchName)) {
                            System.out.println("\nItem Found!");
                            System.out.println(items[i].getSummary());
                            System.out.println("Description: " + items[i].getDescription());
                            System.out.println("Student: " + items[i].getStudentName());
                            itemFound = true;
                        }
                    }
                    if (!itemFound) {
                        System.out.println("No matching item found!");
                    }
                    break;
                }

                case 4: {
                    System.out.println("\n--- CLAIM AN ITEM ---");
                    System.out.print("Enter item name: ");
                    String claimName = sc.nextLine();
                    System.out.print("Enter your name: ");
                    String claimant = sc.nextLine();

                    try {
                        processClaim(sc, items, totalCount, claimName, claimant);
                    } catch (InvalidClaimAnswerException | ItemAlreadyClaimedException e) {
                        System.out.println("Claim failed: " + e.getMessage());
                    } finally {
                        System.out.println("Claim attempt processed.");
                    }
                    break;
                }

                case 5: {
                    System.out.println("\n--- 2D LOCKER STATUS ---");
                    for (int b = 0; b < BLOCKS; b++) {
                        for (int l = 0; l < LOCKERS_PER_BLOCK; l++) {
                            String slot = lockers[b][l] == null ? "EMPTY" : lockers[b][l];
                            System.out.print(String.format("[B%d-L%d: %-12s] ", b + 1, l + 1, slot));
                        }
                        System.out.println();
                    }

                    System.out.println("\n--- DYNAMIC METHOD DISPATCH DEMO ---");
                    CampusProperty[] devices = {
                        new ElectronicGadget("Power Bank", CampusZone.LIBRARY, "Anker"),
                        new SmartDevice("iPad Air", CampusZone.MAIN_BLOCK, "Apple", "SN-99421")
                    };
                    for (CampusProperty device : devices) {
                        System.out.println(device.getSummary() + " | Verification Level: " + device.getVerificationLevel());
                    }
                    System.out.println("Total CampusProperties created: " + CampusProperty.getTotalPropertiesCreated());
                    break;
                }

                case 6: {
                    System.out.println("\n--- RUNNING BACKGROUND THREADS ---");
                    Object lock = new Object();
                    FinderLogThread logThread = new FinderLogThread(items, totalCount, lock);
                    AutoMatcherThread matcherThread = new AutoMatcherThread(items, totalCount, lock, logThread);

                    matcherThread.start();
                    logThread.start();

                    try {
                        logThread.join();
                        matcherThread.join();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        System.out.println("Thread execution interrupted.");
                    }
                    break;
                }

                case 7:
                    System.out.println("Thank you for using CampusFind!");
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 7);

        sc.close();
    }

    private static CampusZone promptZone(Scanner sc) {
        CampusZone.printAllZones();
        System.out.print("Enter zone name (e.g. LIBRARY): ");
        String input = sc.nextLine();
        try {
            return CampusZone.parseZone(input);
        } catch (IllegalArgumentException e) {
            System.out.println("Unknown zone '" + input + "', defaulting to MAIN_BLOCK.");
            return CampusZone.MAIN_BLOCK;
        }
    }

    private static void assignToLocker(String[][] lockers, String itemName) {
        for (int b = 0; b < lockers.length; b++) {
            for (int l = 0; l < lockers[b].length; l++) {
                if (lockers[b][l] == null) {
                    lockers[b][l] = itemName;
                    System.out.println(String.format("Assigned to Locker [Block %d, Locker %d]", b + 1, l + 1));
                    return;
                }
            }
        }
        System.out.println("All lockers are currently full.");
    }

    private static void processClaim(Scanner sc, Item[] items, int totalCount, String claimName, String claimant)
            throws InvalidClaimAnswerException, ItemAlreadyClaimedException {
        for (int i = 0; i < totalCount; i++) {
            if (items[i].getItemName().equalsIgnoreCase(claimName)
                    && items[i].getItemType().equals("FOUND")) {
                System.out.println("Verification Question: " + items[i].getVerificationQuestion());
                System.out.print("Enter your answer: ");
                String answer = sc.nextLine();
                Claimable claimable = items[i];
                claimable.claimItem(claimant, answer);
                Claim claim = new Claim(claimant, claimName, answer);
                claim.setApproved(true);
                System.out.println(claimable.formatClaimReceipt(claimName, claimant));
                return;
            }
        }
        System.out.println("Found item is not available!");
    }
}
