# Fahad' Section

**CS35000 Programming Language Design, Java 4Loopers, Purdue University Fort Wayne**

This program shows how associative arrays work in Java by building a small store inventory. Each item name (the **key**) is paired with its cost (the **value**). You can display, search, add, update and remove items, and load items from a text file, all from an interactive menu that reads standard input.

## Files

| File | Purpose |
|------|---------|
| `InventoryManager.java` | The program: the associative array, its operations, and the menu |
| `items.txt` | Starting inventory (20 test items), loaded automatically at startup |

## Requirements

- Java Development Kit (JDK) 11 or newer. Check with `java -version` and `javac -version`.

## How to run

From this folder:

```
javac InventoryManager.java
java InventoryManager
```

To start from a different data file, pass its name as an argument:

```
java InventoryManager myitems.txt
```

On Java 11+ you can also skip the compile step with `java InventoryManager.java`.

At startup the program loads `items.txt` (or the file you named) and shows the menu:

```
    Inventory Menu  
1. Display all items
2. Search for an item
3. Add or update an item
4. Remove an item
5. Load items from a file
6. Quit
```

## Functionality

| Menu option | What it does | Associative-array operation |
|-------------|--------------|-----------------------------|
| 1. Display all items | Prints every item and cost in a table, plus the item count | `entrySet()`, `size()` |
| 2. Search for an item | Looks up an item by name and prints its cost | `get(key)` |
| 3. Add or update an item | Adds a new item, or replaces the cost of an existing one | `put(key, value)` |
| 4. Remove an item | Deletes an item by name | `remove(key)` |
| 5. Load items from a file | Reads `Name,Cost` lines from a text file and adds each one | `put(key, value)` per line |
| 6. Quit | Exits the program | n/a |

### Data file format

One item per line, with the name and cost separated by a comma. Blank lines and lines starting with `#` are ignored, and a leading `$` on the cost is allowed:

```
# Name,Cost
Bread,2.49
Canned beans,1.29
```

The program splits each line at the **last** comma, so an item name may itself contain a comma. Lines that can't be read are skipped with a message that gives the line number.

## Implementation```

- **Key type `String`:** the item name.
- **Value type `Double`:** the cost. Java generics can only hold object types, so the primitive `double` is automatically *boxed* into a `Double` object when it is stored and unboxed when it is read back.
- The variable is declared as a `Map` but built as a `HashMap`. Programming to the interface means the implementation could be changed (for example to `TreeMap` for sorted order) without changing the rest of the code.

### Core methods

| Method | Implementation | Notes |
|--------|----------------|-------|
| `addItem(name, cost)` | `inventory.put(name, cost)` | `put` returns the previous value for that key, or `null` if the key is new. The program uses this to tell an add from an update. |
| `findItem(name)` | `inventory.get(name)` | Returns `null` when the key is absent, which the menu reports as "not in the inventory." |
| `removeItem(name)` | `inventory.remove(name)` | Returns the removed value, or `null` if there was nothing to remove. |
| `displayAll()` | Loops over `inventory.entrySet()` | Each `Map.Entry` holds one key/value pair. Costs are formatted with `printf` as `$0.00`. |
| `loadFromFile(fileName)` | `BufferedReader` with try-with-resources | Parses each line and calls `addItem`. The reader is closed automatically, even if an error occurs. |
