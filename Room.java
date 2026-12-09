/**
 * Task 2 (10 marks): represents a room in your game.
 * Complete the constructor and all four getters.
 */


import java.util.LinkedHashMap;
 
public class Room {
    private String name;
    private String description;
    private char symbol;
    private Position position;
    private boolean visited = false;
 
    private LinkedHashMap<String, Room> exits = new LinkedHashMap<>();
    private Inventory items = new Inventory();
 
    public Room(String name, String description, char symbol, Position position) {
        this.name = name;
        this.description = description;
        this.symbol = symbol;
        this.position = position;
    }
 
    public String getName() {
        return name;
    }
 
    public String getDescription() {
        return description;
    }
 
    public char getSymbol() {
        return symbol;
    }
 
    public Position getPosition() {
        return position;
    }
 
    public boolean isVisited() {
        return visited;
    }
 
    public void markVisited() {
        visited = true;
    }
 
    public void setExit(String direction, Room room) {
        exits.put(direction, room);
    }
 
    public Room getExit(String direction) {
        return exits.get(direction);   // null if there's no door that way
    }
 
    public String getExitList() {
        return String.join(", ", exits.keySet());
    }
 
    public Inventory getItems() {
        return items;
    }
}