
package com.lostfound;

import java.util.Scanner;
import com.lostfound.item.Item;

public class App {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        Item[] items = new Item[100];

        int totalCount = 0;
        int choice;

        do {

            System.out.println("\n==================================");
            System.out.println("          CAMPUSFIND");
            System.out.println("   Campus Lost and Found System");
            System.out.println("==================================");

            System.out.println("1. Report Lost Item");
            System.out.println("2. Register Found Item");
            System.out.println("3. Search for an Item");
            System.out.println("4. Claim an Item");
            System.out.println("5. Exit");

            System.out.print("\nEnter your choice: ");

            choice = sc.nextInt();
            sc.nextLine();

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

                    items[totalCount] = new Item(
                        name, description, location,
                        student, "LOST"
                    );

                    totalCount++;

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

                    items[totalCount] = new Item(
                        name, description, location,
                        student, "FOUND"
                    );

                    totalCount++;

                    System.out.println("Found item registered successfully!");

                    break;
                }

                case 3: {

                    System.out.println("\n--- SEARCH FOR AN ITEM ---");

                    System.out.print("Enter item name: ");
                    String searchName = sc.nextLine();

                    boolean itemFound = false;

                    for (int i = 0; i < totalCount; i++) {

                        if (items[i].getItemName()
                                .equalsIgnoreCase(searchName)) {

                            System.out.println("\nItem Found!");
                            System.out.println("Name: " +
                                items[i].getItemName());
                            System.out.println("Description: " +
                                items[i].getDescription());
                            System.out.println("Location: " +
                                items[i].getLocation());
                            System.out.println("Student: " +
                                items[i].getStudentName());
                            System.out.println("Type: " +
                                items[i].getItemType());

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

                    boolean claimFound = false;

                    for (int i = 0; i < totalCount; i++) {

                        if (items[i].getItemName()
                                .equalsIgnoreCase(claimName)
                                && items[i].getItemType().equals("FOUND")) {

                            claimFound = true;

                            if (items[i].isClaimed()) {
                                System.out.println(
                                    "Item has already been claimed!"
                                );
                            } else {

                                items[i].setClaimed(true);

                                System.out.println(
                                    "Item claimed successfully!"
                                );
                            }

                            break;
                        }
                    }

                    if (!claimFound) {
                        System.out.println(
                            "Found item is not available!"
                        );
                    }

                    break;
                }

                case 5:
                    System.out.println(
                        "Thank you for using CampusFind!"
                    );
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 5);

        sc.close();
    }
}

