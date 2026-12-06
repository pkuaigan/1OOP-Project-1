/**
 * Task 2 (10 marks): represents a room in your game.
 * Complete the constructor and all four getters.
 */


public class Room {
    // TODO: declare fields for name, description, symbol and position. ✔
    String name;
    String description;
    char symbol;
    Position position;

    public Room(String name, String description, char symbol, Position position) {
        // TODO: initialise the room's fields. ✔
        this.name = name;
        this.description = description;
        this.symbol = symbol;
        this.position = position;  

    }

    public String getName() {
        // TODO: return the room's name. ✔
        return name;
    }

    public String getDescription() {
        // TODO: return the room's description. ✔
        return description;
    }

    public char getSymbol() {
        // TODO: return the map symbol for this room. ✔
        return symbol;
    }

    public Position getPosition() {
        // TODO: return the room's Position object. ✔
        return position;
    }
}
