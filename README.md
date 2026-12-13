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
===== Inventory Menu =====
1. Display all items
2. Search for an item
3. Add or update an item
4. Remove an item
5. Load items from a file
6. Quit
```

### Example session

```
Choose an option (1-6): 3
Item name: Apples
Cost (e.g. 2.49): 1.99
Added Apples at $1.99.

Choose an option (1-6): 3
Item name: Milk
Cost (e.g. 2.49): 3.49
Updated Milk: $3.29 -> $3.49 (same key, so put() replaced the value).

Choose an option (1-6): 2
Item name to search for: milk
"milk" is not in the inventory. (Keys are case-sensitive.)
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

## How it is implemented

### Java's version of an associative array

Java has no built-in associative-array syntax like Perl's `%hash` or Python's `dict`. Instead, the standard class library provides the `Map` interface and several implementations of it. This program uses `HashMap`, which is a hash table:

```java
private final Map<String, Double> inventory = new HashMap<>();
```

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

### Input handling

- All keyboard input is read one whole line at a time with `Scanner.nextLine()`. This avoids the common bug where `nextInt()` or `nextDouble()` leaves a newline behind.
- Costs are validated: text that isn't a number, or a negative cost, is rejected and the program asks again.
- If standard input ends (for example when input is piped in from a file), the program exits cleanly instead of crashing.

### Associative-array behavior this program demonstrates

1. **Keys are unique.** Adding an item that already exists replaces its cost instead of creating a duplicate entry.
2. **Lookup is by key, not position.** Items are found by name, not by index. In a hash table this lookup takes constant time on average.
3. **No guaranteed order.** `HashMap` stores entries by the hash of each key, so the display order doesn't match the order in `items.txt`. For comparison, Python's `dict` keeps insertion order. In Java, `LinkedHashMap` keeps insertion order and `TreeMap` keeps keys sorted.
4. **Keys are case-sensitive.** `"Milk"` and `"milk"` are different keys, because `String` equality and hash codes are case-sensitive.
5. **The keys are stored.** Unlike a regular array, whose indices are implied by position, every key is stored alongside its value.
