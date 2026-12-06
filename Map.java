/**
 * Task 3 (10 marks): maintains the text-based map of explored rooms.
 * Complete the constructor, room placement and display methods.
 * The top-left is the reference corner, as specified in the handout.
 */
public class Map {
    // Required constant: do not rename it or change its value.
    final private char EMPTY = '.';

    // TODO: add fields for the map array, width and height.

    public Map(int width, int height) {
        // TODO: create and initialise the map. ✔
        this.width = width
        this.height = height
    }

    public void placeRoom(Position pos, char symbol) {
        // TODO: place a room symbol at the given position.
        
    }

    public String display() {
        // TODO: return the map as a multi-line String.
        return "";
    }
}
