/**
 * Task 4 (15 marks): keeps an array of the player's item names.
 * Complete the constructor and all required methods.
 */
public class Inventory {
    // Required constant: do not rename it or change its value.
    final int MAX_ITEMS = 10;

    private Item[] items;
    private int itemCount;

    public Inventory() {
        items = new Item[MAX_ITEMS];
        itemCount = 0;
    }

    public void addItem(Item item) {
        if (itemCount < MAX_ITEMS) {
            items[itemCount] = item;
            itemCount++;
        }
    }

    // returns the slot the item is in, or -1 if it isn't there
    public int indexOf(String name) {
        for (int i = 0; i < itemCount; i++) {
            if (items[i].getName().equalsIgnoreCase(name)) {
                return i;
            }
        }
        return -1;
    }

    public boolean hasItem(String name) {
        return indexOf(name) != -1;
    }

    public Item getItem(String name) {
        int index = indexOf(name);
        return index == -1 ? null : items[index];
    }

    public void removeItem(String name) {
        int index = indexOf(name);
        if (index == -1) {
            return; // not in inventory
        }
        // shift everything after it one place left so there are no gaps
        for (int i = index; i < itemCount - 1; i++) {
            items[i] = items[i + 1];
        }
        items[itemCount - 1] = null;
        itemCount--;
    }

    public boolean isEmpty() {
        return itemCount == 0;
    }

    public boolean isFull() {
        return itemCount >= MAX_ITEMS;
    }

    public String displayInventory() {
        String output = "";
        for (int i = 0; i < itemCount; i++) {
            output += items[i].getName() + " ";
        }
        return output; // keeps the trailing space
    }
}