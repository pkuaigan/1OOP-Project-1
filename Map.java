/**
 * Task 3 (10 marks): maintains the text-based map of explored rooms.
 * Complete the constructor, room placement and display methods.
 * The top-left is the reference corner, as specified in the handout.
 */
public class Map {
    // Required constant: do not rename it or change its value.
    final private char EMPTY = '.';
 
    private int width;
    private int height;
    private char[][] map;
 
    public Map(int width, int height) {
        this.width = width;
        this.height = height;
        map = new char[height][width];
 
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                map[y][x] = EMPTY;
            }
        }
    }
 
    public void placeRoom(Position pos, char symbol) {
        map[pos.y][pos.x] = symbol;
    }
 
    public String display() {
        String mapOutput = "";
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                mapOutput += map[y][x] + " ";
            }
            mapOutput += "\n";
        }
        return mapOutput;
    }
}
 
