# CampusFind — Campus Lost and Found Management System

A Java 17 console-based application built for an Object-Oriented Programming (OOP with Java) college assignment. CampusFind enables students to report lost items, register found items into campus lockers, search for items, verify and claim found items, and run background auto-matching.

## Objectives
- Apply core and intermediate Java OOP concepts in a practical, menu-driven console application.
- Demonstrate clean package organization, exception handling, multithreading, and JUnit 5 unit testing without external databases or frameworks.

## Features
1. **Report Lost Item** — Log lost items with description, location, student name, `CampusZone`, and comma-separated tags.
2. **Register Found Item** — Register found items with a verification answer, assign them to a 2D campus locker (`lockers[block][locker]`), and store tags.
3. **Search for an Item** — Search registered items by name and display formatted summaries.
4. **Claim an Item** — Validate claimant verification answers via `Claimable`, throwing custom exceptions on invalid answers or already-claimed items.
5. **View Lockers & Smart Devices** — Display the 2D locker grid and demonstrate dynamic method dispatch across `CampusProperty`, `ElectronicGadget`, and `SmartDevice`.
6. **Run Auto-Matcher & Finder Log** — Execute `FinderLogThread` and `AutoMatcherThread` with `synchronized`, `wait()`, `notify()`, and `join()` to log items and detect LOST/FOUND matches using recursive tag similarity.

## Java Concepts Demonstrated
- **Packages:** `com.lostfound`, `com.lostfound.item`, `com.lostfound.claim`, `com.lostfound.matcher`, `com.lostfound.exception`
- **2D Arrays:** `String[][] lockers` (`3` blocks × `4` lockers)
- **Constructors, `static` & `final`:** Overloaded constructors, `CAMPUS_CODE` final constant, `totalPropertiesCreated` static counter
- **Inner Class & Recursion:** `Matcher.TagAnalyzer` with recursive `countMatchingTagsRecursive(...)`
- **Abstract Class Hierarchy & Polymorphism:** `CampusProperty` → `ElectronicGadget` → `SmartDevice`, method overriding, and dynamic method dispatch
- **Interfaces (Java 8+):** `Claimable` with `default`, `static`, and `private` methods
- **Custom Exceptions & Handling:** `InvalidClaimAnswerException`, `ItemAlreadyClaimedException`, `try` / `catch` / `finally` / `throws`
- **Multithreading:** `FinderLogThread` and `AutoMatcherThread` using `synchronized`, `wait()`, `notify()`, and `join()`
- **Enums:** `CampusZone` (`MAIN_BLOCK`, `CANTEEN`, `LIBRARY`, `SPORTS`, `HOSTEL`) using `values()` and `valueOf()`
- **Wrapper Classes & String Formatting:** `Integer.parseInt`, `Integer` IDs, `String.format`, `split`, `trim`, `toUpperCase`
- **Unit Testing:** 5 JUnit 5 (`junit-jupiter`) tests in `AppTest.java`

## Package Structure
```text
campusfind-app/
├── pom.xml
└── src/
    ├── main/java/com/lostfound/
    │   ├── App.java
    │   ├── claim/
    │   │   ├── Claim.java
    │   │   └── Claimable.java
    │   ├── exception/
    │   │   ├── InvalidClaimAnswerException.java
    │   │   └── ItemAlreadyClaimedException.java
    │   ├── item/
    │   │   ├── CampusProperty.java
    │   │   ├── CampusZone.java
    │   │   ├── ElectronicGadget.java
    │   │   ├── Item.java
    │   │   └── SmartDevice.java
    │   └── matcher/
    │       ├── AutoMatcherThread.java
    │       ├── FinderLogThread.java
    │       └── Matcher.java
    └── test/java/com/lostfound/
        └── AppTest.java
```

## Prerequisites
- **Java Development Kit (JDK) 17**
- **Apache Maven 3.8+** (optional, if running via `mvn`)

## Claim Verification Workflow
1. When registering a **Found Item** (via the console or website), the finder provides both a **Verification Question** and a **Verification Answer**.
2. Both are stored with the item (and persisted locally in `campusfind-data.txt` for the website).
3. When a claimant clicks **Claim Item** (or selects Claim in the console), the saved **Verification Question** is displayed automatically.
4. The claimant enters **only the answer**, which is validated on the Java backend (`Item.claimItem`).
5. A matching answer marks the item as claimed; an incorrect answer throws `InvalidClaimAnswerException`, and a repeat claim throws `ItemAlreadyClaimedException`.

## Setup, Run & Test Commands

### Website Mode (JDK 17, no Maven required)
Double-click `campusfind-app/run-website.bat` or run:
```powershell
cd campusfind-app
.\run-website.bat
```
Then open `http://localhost:8080` in your browser.

### Console Mode (JDK 17)
```powershell
cd campusfind-app
javac --release 17 -d target/classes (Get-ChildItem -Path src/main/java -Recurse -Filter "*.java").FullName
java -cp target/classes com.lostfound.App
```

### Testing (JUnit 5)
```powershell
cd campusfind-app
mvn test
```
