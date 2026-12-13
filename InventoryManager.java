import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

/**
 *   put(key, value): insert a pair, or replace the value of an existing key
 *   get(key): look up a value by its key (null if the key is absent)
 *   containsKey(key): test whether a key exists
 *   remove(key): delete a pair by its key
 *   entrySet() / keySet: iterate over the stored pairs
 *   size(): number of pairs stored
 */
public class InventoryManager {

    // The associative array: item name -> cost.
    private final Map<String, Double> inventory = new HashMap<>();

    /** Adds a new item or updates the cost of an existing one. Returns the old cost, or null if it is new. */
    public Double addItem(String name, double cost) {
        return inventory.put(name, cost); // put() gives back the value it replaced, if any
    }

    /** Returns the cost of an item, or null if no such key exists. */
    public Double findItem(String name) {
        return inventory.get(name);
    }

    /** Removes an item. Returns the cost it had, or null if it was not present. */
    public Double removeItem(String name) {
        return inventory.remove(name);
    }

    /** Prints every key/value pair. A HashMap does not keep insertion order. */
    public void displayAll() {
        if (inventory.isEmpty()) {
            System.out.println("The inventory is empty.");
            return;
        }
        System.out.println();
        System.out.printf("%-20s %8s%n", "Item", "Cost");
        System.out.println("-----------------------------");
        for (Map.Entry<String, Double> entry : inventory.entrySet()) {
            System.out.printf("%-20s %8s%n", entry.getKey(), formatCost(entry.getValue()));
        }
        System.out.println(inventory.size() + " item(s) in inventory.");
    }

    /**
     * Loads items from a text file with one "Name,Cost" pair per line, 
     * Blank lines and lines starting with # are skipped. Returns how many items were loaded.
     */
    public int loadFromFile(String fileName) throws IOException {
        int loaded = 0;
        int lineNumber = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                int comma = line.lastIndexOf(',');   // last comma, so names may contain commas
                if (comma <= 0) {
                    System.out.println("  Skipping line " + lineNumber + " (expected Name,Cost): " + line);
                    continue;
                }
                String name = line.substring(0, comma).trim();
                String costText = line.substring(comma + 1).trim().replace("$", "");
                try {
                    addItem(name, Double.parseDouble(costText));
                    loaded++;
                } catch (NumberFormatException e) {
                    System.out.println("  Skipping line " + lineNumber + " (bad cost): " + line);
                }
            }
        }
        return loaded;
    }

    private static String formatCost(double cost) {
        return String.format("$%.2f", cost);
    }


    //standard input
    public static void main(String[] args) {
        InventoryManager manager = new InventoryManager();
        Scanner in = new Scanner(System.in);

        // Load the starting test data if a file was given on the command line,
        // otherwise try items.txt in the current folder.
        String startFile = args.length > 0 ? args[0] : "items.txt";
        try {
            int count = manager.loadFromFile(startFile);
            System.out.println("Loaded " + count + " item(s) from " + startFile + ".");
        } catch (IOException e) {
            System.out.println("No starting file loaded (" + startFile + " not found). Starting empty.");
        }

        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("    Inventory Menu  ");
            System.out.println("1. Display all items");
            System.out.println("2. Search for an item");
            System.out.println("3. Add or update an item");
            System.out.println("4. Remove an item");
            System.out.println("5. Load items from a file");
            System.out.println("6. Quit");
            String choice = prompt(in, "Choose an option (1-6): ");
            if (choice == null) {
                break;   // end of input
            }

            switch (choice) {
                case "1":
                    manager.displayAll();
                    break;

                case "2": {
                    String name = prompt(in, "Item name to search for: ");
                    if (name == null) { running = false; break; }
                    Double cost = manager.findItem(name);
                    if (cost != null) {
                        System.out.println("Found: " + name + " costs " + formatCost(cost));
                    } else {
                        System.out.println("\"" + name + "\" is not in the inventory. (Keys are case-sensitive.)");
                    }
                    break;
                }

                case "3": {
                    String name = prompt(in, "Item name: ");
                    if (name == null) { running = false; break; }
                    if (name.isEmpty()) {
                        System.out.println("Item name cannot be empty.");
                        break;
                    }
                    Double cost = readCost(in);
                    if (cost == null) { running = false; break; }
                    Double oldCost = manager.addItem(name, cost);
                    if (oldCost == null) {
                        System.out.println("Added " + name + " at " + formatCost(cost) + ".");
                    } else {
                        System.out.println("Updated " + name + ": " + formatCost(oldCost) + " -> " + formatCost(cost)
                                + " (same key, so put() replaced the value).");
                    }
                    break;
                }

                case "4": {
                    String name = prompt(in, "Item name to remove: ");
                    if (name == null) { running = false; break; }
                    Double removed = manager.removeItem(name);
                    if (removed != null) {
                        System.out.println("Removed " + name + " (" + formatCost(removed) + ").");
                    } else {
                        System.out.println("\"" + name + "\" is not in the inventory.");
                    }
                    break;
                }

                case "5": {
                    String file = prompt(in, "File name (Name,Cost per line): ");
                    if (file == null) { running = false; break; }
                    try {
                        int count = manager.loadFromFile(file);
                        System.out.println("Loaded " + count + " item(s) from " + file + ".");
                    } catch (IOException e) {
                        System.out.println("Could not read " + file + ": " + e.getMessage());
                    }
                    break;
                }

                case "6":
                    running = false;
                    break;

                default:
                    System.out.println("Please enter a number from 1 to 6.");
            }
        }
        System.out.println("Goodbye");
    }

    /** Prints a prompt and returns the trimmed line typed, or null if input has ended. */
    private static String prompt(Scanner in, String message) {
        System.out.print(message);
        if (!in.hasNextLine()) {
            System.out.println();
            return null;
        }
        return in.nextLine().trim();
    }

    /** Keeps asking until a valid, non-negative cost is entered. Returns null if input has ended. */
    private static Double readCost(Scanner in) {
        while (true) {
            String text = prompt(in, "Cost (e.g. 2.49): ");
            if (text == null) {
                return null;
            }
            try {
                double cost = Double.parseDouble(text.replace("$", ""));
                if (cost >= 0) {
                    return cost;
                }
                System.out.println("Cost cannot be negative.");
            } catch (NumberFormatException e) {
                System.out.println("That is not a valid number.");
            }
        }
    }
}
