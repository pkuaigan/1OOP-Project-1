/**
 * Task 3 (10 marks): maintains the text-based map of explored rooms.
 * Complete the constructor, room placement and display methods.
 * The top-left is the reference corner, as specified in the handout.
 */
public class Map {
    // Required constant: do not rename it or change its value.
    final private char EMPTY = '.';

    // TODO: add fields for the map array, width and height. ✔
    int width;
    int height;
    private Array map; 

    public Map(int width, int height) {
        // TODO: create and initialise the map. ✔

        // constructors
        this.width = width;
        this.height = height;

        // building the map
        for (int y = 0; y < height; y++) { 
            for (int x = 0; x < width; x++) {
                map[y][x] = EMPTY;
            }
        }
    }

    public void placeRoom(Position pos, char symbol) {
        // TODO: place a room symbol at the given position. ✔
        map[pos.getY()][pos.getX()] = symbol;
    }

    public String display() {
        // TODO: return the map as a multi-line String.
        String mapOutput;
        for (int y; y < height; y++) {
            for (int i; i < width; i++) {
                mapOutput += map[i][j] + " ";
            }
            mapOutput += "\n"
        }

        return mapOutput;
    }
}
