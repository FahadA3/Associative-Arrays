import sys


def parse_cost(text):
    return float(text.replace("$", ""))


def format_cost(cost):
    return f"${cost:.2f}"


class InventoryManager:
    def __init__(self):
        # The associative array maps item names (str) to costs (float).
        self.inventory = {}

    def add_item(self, name, cost):
        """Store the cost and return the previous cost, if any."""
        old_cost = self.inventory.get(name)
        self.inventory[name] = cost
        return old_cost

    def find_item(self, name):
        return self.inventory.get(name)

    def remove_item(self, name):
        return self.inventory.pop(name, None)

    def display_all(self):
        if not self.inventory:
            print("The inventory is empty.")
            return

        print()
        print(f"{'Item':20} {'Cost':>8}")
        print("-----------------------------")
        for name, cost in self.inventory.items():
            print(f"{name:20} {format_cost(cost):>8}")
        print(f"{len(self.inventory)} item(s) in inventory.")

    def load_from_file(self, file_name):
        loaded = 0
        with open(file_name, encoding="utf-8", errors="replace") as reader:
            for line_number, line in enumerate(reader, start=1):
                line = line.strip()
                if not line or line.startswith("#"):
                    continue

                # Split at the last comma so names can contain commas.
                name, comma, cost_text = line.rpartition(",")
                if not comma or not name:
                    print(f"  Skipping line {line_number} (expected Name,Cost): {line}")
                    continue

                try:
                    cost = parse_cost(cost_text)
                except ValueError:
                    print(f"  Skipping line {line_number} (bad cost): {line}")
                    continue

                self.add_item(name.strip(), cost)
                loaded += 1
        return loaded


def prompt(message):
    try:
        return input(message).strip()
    except EOFError:
        print()
        raise


def read_cost():
    while True:
        text = prompt("Cost (e.g. 2.49): ")
        try:
            cost = parse_cost(text)
        except ValueError:
            print("That is not a valid number.")
            continue

        if cost >= 0:
            return cost
        print("Cost cannot be negative.")


def run_menu(manager):
    while True:
        print()
        print("    Inventory Menu  ")
        print("1. Display all items")
        print("2. Search for an item")
        print("3. Add or update an item")
        print("4. Remove an item")
        print("5. Load items from a file")
        print("6. Quit")
        choice = prompt("Choose an option (1-6): ")

        if choice == "1":
            manager.display_all()
        elif choice == "2":
            name = prompt("Item name to search for: ")
            cost = manager.find_item(name)
            if cost is not None:
                print(f"Found: {name} costs {format_cost(cost)}")
            else:
                print(f'"{name}" is not in the inventory. (Keys are case-sensitive.)')
        elif choice == "3":
            name = prompt("Item name: ")
            if not name:
                print("Item name cannot be empty.")
                continue

            cost = read_cost()
            old_cost = manager.add_item(name, cost)
            if old_cost is None:
                print(f"Added {name} at {format_cost(cost)}.")
            else:
                print(
                    f"Updated {name}: {format_cost(old_cost)} -> {format_cost(cost)}"
                    " (same key, so assignment replaced the value)."
                )
        elif choice == "4":
            name = prompt("Item name to remove: ")
            removed = manager.remove_item(name)
            if removed is not None:
                print(f"Removed {name} ({format_cost(removed)}).")
            else:
                print(f'"{name}" is not in the inventory.')
        elif choice == "5":
            file_name = prompt("File name (Name,Cost per line): ")
            try:
                count = manager.load_from_file(file_name)
                print(f"Loaded {count} item(s) from {file_name}.")
            except (OSError, ValueError) as error:
                print(f"Could not read {file_name}: {error}")
        elif choice == "6":
            return
        else:
            print("Please enter a number from 1 to 6.")


def main():
    # Load the starting inventory before showing the menu.
    manager = InventoryManager()
    start_file = sys.argv[1] if len(sys.argv) > 1 else "items.txt"
    try:
        count = manager.load_from_file(start_file)
        print(f"Loaded {count} item(s) from {start_file}.")
    except (OSError, ValueError):
        print(f"No starting file loaded ({start_file} not found). Starting empty.")

    try:
        run_menu(manager)
    except EOFError:
        pass
    print("Goodbye")


# Start the program when this file is run directly.
if __name__ == "__main__":
    main()
