/**
 * Task 4 (15 marks): keeps an array of the player's item names.
 * Complete the constructor and all required methods.
 */
public class Inventory {
    // Required constant: do not rename it or change its value.
    final int MAX_ITEMS = 10;
    
    // TODO: add an array to hold items and a count of stored items.

    public Inventory() {
        // TODO: initialise the inventory.
    }

    public void addItem(String item) {
        // TODO: add the item only if the inventory has capacity.
    }

    public int hasItem(String item) {
        // TODO: return the item's array index, or -1 if absent.
        return -1;
    }

    public void removeItem(String item) {
        // TODO: remove the item without leaving gaps in the array.
    }

    public String displayInventory() {
        // TODO: return item names separated by spaces.
        // Important: include a trailing space after the final item.
        return "";
    }
}
