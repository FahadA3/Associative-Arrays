# Fahad's Section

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

## Implementation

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


# Python Inventory Manager

## Files

| File | Purpose |
|------|---------|
| `inventory_manager.py` | The program with the associative array, its operations, and the menu |
| `items.txt` | Starting inventory of 20 sample items, loaded automatically at startup |

## Requirements

- Python 3.6 or newer. Check with `python --version`. On Windows, you can also use `py --version`.

## How to run

From the folder containing both files, run

```powershell
python inventory_manager.py
```

To start with a different data file, pass its name as an argument.

```powershell
python inventory_manager.py myitems.txt
```

On Windows, use `py` in place of `python` if your system uses the Python launcher.

At startup, the program loads `items.txt` or the file you named and shows the menu. If the starting file cannot be opened, the menu opens with an empty inventory.

```text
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
| 1. Display all items | Prints every item and its cost in a table, followed by the item count | `inventory.items()`, `len(inventory)` |
| 2. Search for an item | Looks up an item by name and prints its cost | `inventory.get(name)` |
| 3. Add or update an item | Adds a new item or replaces the cost of an existing one | `inventory.get(name)`, then `inventory[name] = cost` |
| 4. Remove an item | Deletes an item by name and prints its former cost | `inventory.pop(name, None)` |
| 5. Load items from a file | Reads `Name,Cost` lines and adds or updates each valid entry | Calls `add_item()` for each valid row |
| 6. Quit | Exits the program | — |

### Data file format

Each line contains one item name and cost separated by a comma. Blank lines and lines starting with `#` are ignored. A leading dollar sign is allowed.

```text
# Name,Cost
Bread,2.49
Canned beans,$1.29
Apples, organic,3.99
```

The program splits at the last comma, so names can contain commas. Invalid rows are skipped with a message that includes the line number. Adds, updates, and removals are kept in memory until the program exits.

## Implementation

- **Key type `str`** for case-sensitive item names.
- **Value type `float`** for item costs. The program displays costs with two decimal places.
- `InventoryManager` creates the associative array as an empty Python dictionary with `self.inventory = {}`. The dictionary preserves insertion order. Assigning a new cost to an existing key replaces its value without moving the key.

### Core methods

| Method | Implementation | Notes |
|--------|----------------|-------|
| `add_item(name, cost)` | Gets the old value with `self.inventory.get(name)`, then sets `self.inventory[name] = cost` | Returns the previous cost, or `None` for a new item. The menu uses this to tell an add from an update. |
| `find_item(name)` | `self.inventory.get(name)` | Returns the cost or `None` if the key is absent. |
| `remove_item(name)` | `self.inventory.pop(name, None)` | Returns the removed cost or `None` if the key is absent. |
| `display_all()` | Loops over `self.inventory.items()` | Prints each name and cost, then uses `len(self.inventory)` to show the total. |
| `load_from_file(file_name)` | Opens the file with `with open(...)` and calls `add_item()` for each valid row | Closes the file automatically and returns the number of valid rows processed. |
