/**
 * Task 6: the main game and player command loop.
 *
 * Build your own narrative with at least 10 rooms, 2 inventory-based puzzles
 * and 4 items. Implement the required commands listed in the handout.
 * Use Position, Room, Map, Inventory and Score in your program.
 *
 * This is deliberately an unfinished starter, not a working game.
 */

import java.util.Scanner;

public class Game {
    private static final int STARTING_SCORE = 100;
    private static final int MAX_MOVES = 40;    
    private static final int KING_PENALTY = 5;        // every time the player walks past the King with no cake
    private static final int STRAWBERRY_PENALTY = 30; // penalty for giving the king a strawberry cake
    private static final int THRONE_PENALTY = 20;     // penalty for sitting on the King's throne
    private static final int SLEEP_COST = 5;         // moves wasted per sleep in the cellar

    private boolean running = true;
    private final Scanner scanner = new Scanner(System.in);
    private final Inventory inventory = new Inventory();
    private final Score score = new Score(STARTING_SCORE);
    private final Map map = new Map(4, 5);
    private final Position throneSecondCell = new Position(1, 1);   // throne is 2 cells wide
    private int movesLeft = MAX_MOVES;

    private Room currentRoom;
    private Room greatHall, throneRoom, library, study, cellar,
                 conservatory, kitchen, pantry, garden, henhouse;

    // puzzle progress
    private boolean pantryUnlocked = false;
    private boolean cupboardOpened = false;
    private boolean fridgeOpened = false;
    private boolean boxOpened = false;
    private boolean paintingMoved = false;
    private boolean henFed = false;
    private boolean butterFound = false;
    private boolean bookTraded = false;
    private boolean cellarEscaped = false;
    private boolean strawberryCake = false;
    private int timesSlept = 0;

    public static void main(String[] args) {
        new Game().play();
    }

    // main loop

    private void play() {
        createRooms();
        printIntro();
        currentRoom = greatHall;
        markVisited(greatHall);   // no king penalty on the very first visit
        describeRoom();

        while ( running ) {
            System.out.print("\n[" + movesLeft + " moves left] > ");
            if (!scanner.hasNextLine()) {
                break;
            }
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                continue;
            }

            processCommand( new Command(input) );

            if ( running && movesLeft <= 0 ) {
                System.out.println("\nThe King's patience has run out. 'GUARDS!'");
                System.out.println("You join the chef in the cellar. GAME OVER.");
                running = false;
            }
        }
        System.out.println("\nFinal score: " + (int) score.getScore());
    }

    private void processCommand(Command command) {
        String verb = command.getVerb();
        String noun = command.getNoun();

        boolean usesMove = true;
        switch (verb) {
            case "go", "walk":
                go(noun);
                break;
            case "n", "s", "e", "w", "north", "south", "east", "west":
                go(verb);
                break;
            case "look":
                look(noun);
                break;
            case "take", "grab":
                take(noun);
                break;
            case "open":
                open(noun);
                break;
            case "move", "search":
                search(noun);
                break;
            case "use":
                use(noun);
                break;
            case "unlock":
                use("key");
                break;
            case "read":
                read(noun);
                break;
            case "sit":
                sit();
                break;
            case "talk":
                talk();
                break;
            case "give":
                give(noun);
                break;
            case "bake":
                bake();
                break;

            case "sleep": { 
                sleep();
                usesMove = false; // doesnt use move since the moves penalty is 5 
                break;
            } 
            case "inventory", "i": {
                showInventory();
                usesMove = false;
                break;
            }
            case "map", "m": {
                showMap();
                usesMove = false;
                break;
            }
            case "help": {
                printHelp();
                usesMove = false;
                break;
            }
            case "score": {
                showScore();
                usesMove = false;
                break;
            }
            case "quit": {
                running = false;
                usesMove = false;
                break;
            }
            default: {
                System.out.println("I don't know how to '" + verb + "'. Type 'help' for commands.");
                usesMove = false;
                break;
            }
        }
        if (usesMove) {
            movesLeft--;
        }
    }

    // game setup

    private void createRooms() {

        // map (from notes)

        //        .         .           garden      henhouse
        //        throne    throne      conservatory      .
        //        library   great hall  kitchen     .
        //        study     .           pantry      .
        //        cellar     .                       .

        

        henhouse = new Room("Henhouse",
                "It stinks. Hens cluck around everywhere, you notice one especially fat hen sitting firmly on an egg.",
                'h', new Position(3, 0));
        garden = new Room("Garden",
                "Neat rows of vegetables. A wooden box sits by the path. A henhouse is to the east.",
                'G', new Position(2, 0));
        throneRoom = new Room("Throne Room",
                "A butter-coloured golden throne sits on a raised platform. It looks VERY comfortable. A guard lurks in the corner.",
                'T', new Position(0, 1));   // also fills (1, 1) - see placeOnMap()
        conservatory = new Room("The Conservatory",
                "A glass-roofed room full of potted plants and ferns. The Gardener sits in a wicker chair with his boots up.",
                'C', new Position(2, 1));
        library = new Room("Library",
                "Shelves of dusty books line the walls. A grand painting of the King hangs slightly crooked.",
                'L', new Position(0, 2));
        greatHall = new Room("Great Hall",
                "A long hall hung with banners. The King sits at the head of the table, drumming his fingers.",
                'H', new Position(1, 2));
        kitchen = new Room("Kitchen",
                "Pots and pans everywhere. There's a cupboard, a fridge, an oven, and an empty milk carton on the side.",
                'K', new Position(2, 2));
        study = new Room("Study",
                "A grandiose study with a writing desk. A letter lies open on it.",
                'S', new Position(0, 3));
        pantry = new Room("Pantry",
                "Shelves of jars and sacks.",
                'P', new Position(2, 3));
        cellar = new Room("Cellar",
                "Damp, dark and smelling of burnt toast. The chef sits slumped against the wall.",
                'X', new Position(0, 4));

        henhouse.setExit("west", garden);
        garden.setExit("east", henhouse);
        garden.setExit("south", conservatory);
        throneRoom.setExit("east", conservatory);
        throneRoom.setExit("south", library);
        conservatory.setExit("north", garden);
        conservatory.setExit("west", throneRoom);
        conservatory.setExit("south", kitchen);
        library.setExit("north", throneRoom);
        library.setExit("east", greatHall);
        library.setExit("south", study);
        greatHall.setExit("west", library);
        greatHall.setExit("east", kitchen);
        kitchen.setExit("north", conservatory);
        kitchen.setExit("west", greatHall);
        kitchen.setExit("south", pantry);
        pantry.setExit("north", kitchen);
        study.setExit("north", library);
        study.setExit("south", cellar);
        cellar.setExit("north", study);

        // items lying around from the start that dont require puzzles
        library.getItems().addItem(new Item("book", "A thick leather book titled 'Weeds and Why I Hate Them'. Exactly the Gardener's kind of reading."));
        pantry.getItems().addItem(new Item("sugar", "A bag of caster sugar."));
    }

    // movement

    private void go( String direction ) {
        direction = switch (direction) {
            case "n" -> "north";
            case "s" -> "south";
            case "e" -> "east";
            case "w" -> "west";
            default -> direction;
        };
        if (direction.isEmpty()) {
            System.out.println("Go where?");
            return;
        }

        Room next = currentRoom.getExit(direction);
        if ( next == null ) {
            System.out.println("You can't go that way.");
            return;
        }
        if ( next == pantry && !pantryUnlocked ) {
            System.out.println("The pantry door is locked.");
            return;
        }
        if ( currentRoom == cellar && !cellarEscaped ) {
            System.out.println("The door is bolted from the outside. You rattle it. Nothing.");
            return;
        }
        if ( next == cellar && !cellarEscaped ) {
            System.out.println("A heavy door is bolted shut. You hear faint sobbing from below.");
            return;
        }
        enterRoom(next);
    }

    private void enterRoom( Room room ) {
        currentRoom = room;
        markVisited(room);
        describeRoom();
        if (room == greatHall) {
            kingDemandsCake();
        }
    }

    private void markVisited ( Room room ) {
        if (!room.isVisited()) {
            room.markVisited();
            score.visitRoom();
            placeOnMap(room, room.getSymbol());
        }
    }

    // draws a room on the map,, two spaces for throne room to fix the connection issue
    private void placeOnMap( Room room, char symbol ) {
        map.placeRoom(room.getPosition(), symbol);
        if (room == throneRoom) {
            map.placeRoom(throneSecondCell, symbol);
        }
    }

    private void kingDemandsCake() {
        if (inventory.hasItem("cake")) {
            System.out.println("\nThe King's eyes light up. 'Is that my cake?! Well, GIVE it here!'");
        } else {
            System.out.println("\nThe King slams his fist on the table. 'WHERE IS MY CAKE?!' (-"
                    + KING_PENALTY + " points)");
            score.addPenalty(KING_PENALTY);
        }
    }

    // actions

    private void look( String noun ) {
        if (noun.isEmpty() || noun.equals("around")) {
            describeRoom();
            return;
        }
        if (noun.startsWith("behind ") || noun.startsWith("under ")) {
            search(noun);
            return;
        }

        Item item = inventory.getItem(noun);
        if (item == null) {
            item = currentRoom.getItems().getItem(noun);
        }
        if (item != null) {
            System.out.println(item.getDescription());
            return;
        }

        if ( currentRoom == library && noun.contains("painting") ) {
            System.out.println("A grand portrait of the King. It hangs crooked, as if something's behind it.");
        } else if (currentRoom == kitchen && noun.contains("carton")) {
            System.out.println("Empty. There's a folded piece of paper tucked inside.");
        } else if (currentRoom == throneRoom && noun.contains("throne")) {
            System.out.println("Plush velvet cushions. Something glints behind it.");
        } else if (currentRoom == cellar && noun.contains("chef")) {
            System.out.println("He's still wearing his hat. There's soot on his nose.");
        } else if (currentRoom == henhouse && noun.contains("hen")) {
            System.out.println(henFed ? "She's busy pecking at the feed."
                                      : "She's sitting firmly on an egg, glaring at you.");
        } else if (currentRoom == garden && noun.contains("box")) {
            System.out.println("A wooden box with a loose lid.");
        } else {
            System.out.println("You don't see anything special about that.");
        }
    }

    private void search( String noun ) {
        if (currentRoom == library && noun.contains("painting")) {
            if (paintingMoved) {
                System.out.println("Nothing else behind it.");
                return;
            }
            paintingMoved = true;
            library.getItems().addItem(new Item("key", "A small brass key with a 'P' scratched on it."));
            System.out.println("You shift the painting aside. A small brass key drops to the floor!");
        } else if (currentRoom == throneRoom && noun.contains("throne")) {
            if (butterFound) {
                System.out.println("Nothing else back there.");
                return;
            }
            butterFound = true;
            throneRoom.getItems().addItem(new Item("butter", "A slab of butter. Why was it behind the throne?"));
            System.out.println("Behind the throne you find... a slab of butter. Royal snacks, presumably.");
        } else {
            System.out.println("You search but find nothing.");
        }
    }

    private void take(String noun) {
        if (noun.isEmpty()) {
            System.out.println("Take what?");
            return;
        }
        if (noun.equals("eggs")) {
            noun = "egg";
        }
        if (currentRoom == henhouse && noun.equals("egg") && !henFed) {
            System.out.println("The hen pecks your hand. She's not moving off that egg.");
            return;
        }

        Item item = currentRoom.getItems().getItem(noun);
        if (item == null) {
            System.out.println("You don't see that here.");
            return;
        }
        if (inventory.isFull()) {
            System.out.println("Your hands are full.");
            return;
        }
        currentRoom.getItems().removeItem(item.getName());
        inventory.addItem(item);
        System.out.println("You take the " + item.getName() + ".");

        // the Gardener only lets you have one
        if (currentRoom == conservatory) {
            if (item.getName().equals("chocolate") && conservatory.getItems().hasItem("strawberries")) {
                conservatory.getItems().removeItem("strawberries");
                System.out.println("The Gardener shrugs and pockets the strawberries.");
            } else if (item.getName().equals("strawberries") && conservatory.getItems().hasItem("chocolate")) {
                conservatory.getItems().removeItem("chocolate");
                System.out.println("The Gardener shrugs and eats the chocolate himself.");
            }
        }
    }

    private void open(String noun) {
        if (currentRoom == kitchen && noun.contains("cupboard")) {
            if (cupboardOpened) {
                System.out.println("It's already open.");
                return;
            }
            cupboardOpened = true;
            kitchen.getItems().addItem(new Item("flour", "A bag of self-raising flour."));
            System.out.println("Inside the cupboard is a bag of flour.");
        } else if (currentRoom == kitchen && noun.contains("fridge")) {
            if (fridgeOpened) {
                System.out.println("It's already open.");
                return;
            }
            fridgeOpened = true;
            kitchen.getItems().addItem(new Item("milk", "A fresh bottle of milk."));
            score.solvePuzzle();
            System.out.println("The fridge door sticks, then pops open. There's a fresh bottle of milk!");
        } else if (currentRoom == kitchen && (noun.contains("pantry") || noun.contains("door"))) {
            use("key");
        } else if (currentRoom == garden && noun.contains("box")) {
            if (boxOpened) {
                System.out.println("It's already open.");
                return;
            }
            boxOpened = true;
            garden.getItems().addItem(new Item("feed", "A scoop of chicken feed."));
            System.out.println("The box is full of chicken feed.");
        } else {
            System.out.println("You can't open that.");
        }
    }

    private void use(String noun) {
        if (noun.isEmpty()) {
            System.out.println("Use what?");
            return;
        }
        String itemName = noun.split(" ")[0];   // "use key on door" -> "key"
        if (!inventory.hasItem(itemName)) {
            System.out.println("You don't have a " + itemName + ".");
            return;
        }

        if (itemName.equals("key") && currentRoom == kitchen && !pantryUnlocked) {
            pantryUnlocked = true;
            inventory.removeItem("key");
            score.solvePuzzle();
            System.out.println("The key turns with a click. The pantry door swings open to the south.");
        } else if (itemName.equals("feed") && currentRoom == henhouse && !henFed) {
            henFed = true;
            inventory.removeItem("feed");
            henhouse.getItems().addItem(new Item("egg", "A large brown egg, still warm."));
            score.solvePuzzle();
            System.out.println("You scatter the feed. The hen hops off to eat it, leaving the egg behind!");
        } else {
            System.out.println("You can't use that here.");
        }
    }

    private void read(String noun) {
        if ( currentRoom == kitchen && (noun.isEmpty() || noun.contains("paper") || noun.contains("carton") || noun.contains("recipe")) ) {
            System.out.println("In the chef's scrawl: 'CAKE - flour, sugar, egg, milk, butter.\nPlus something the King loves. DON'T get it wrong.'");
        } else if (currentRoom == study && (noun.isEmpty() || noun.contains("letter") || noun.contains("paper"))) {
            System.out.println("'Note to self: the King ADORES chocolate. He LOATHES strawberries.\nThe last chef who used strawberries was never seen again.'");
        } else if (inventory.hasItem("book") && noun.contains("book")) {
            System.out.println("Chapter 1: She trimmed the hedge slowly, deliberately... you put it down.");
        } else {
            System.out.println("There's nothing to read.");
        }
    }

    private void sit() {
        if (currentRoom != throneRoom) {
            System.out.println("Now's not the time to sit down.");
            return;
        }
        System.out.println("You sink into the throne. Ooh, velvet. You wave regally at nobody.");
        System.out.println("A guard bursts out of the corner. 'OI! That's the KING'S seat!'");
        System.out.println("He drags you down the stairs and hurls you into the cellar. (-"
                + THRONE_PENALTY + " points)");
        score.addPenalty(THRONE_PENALTY);
        cellarEscaped = false;   
        timesSlept = 0;
        enterRoom(cellar);
    }

    private void talk() {
        if ( currentRoom == cellar ) {
            System.out.println("'You too, eh?' sniffs the chef. 'I only burnt the toast a LITTLE.'\n'That guard's a creature of habit. Have a kip and he'll let you out eventually... just don't keep the King waiting too long.'");
        } else if ( currentRoom == conservatory ) {
            if (bookTraded) {
                System.out.println("The Gardener is engrossed in his book and ignores you.");
            } else {
                System.out.println("'Bored stiff, I am. Bring me something to read and I'll give you\nsomething from my stash - chocolate or strawberries. Your pick.'");
            }
        } else if ( currentRoom == greatHall ) {
            System.out.println("'CAKE,' says the King. 'Now.'");
        } else if ( currentRoom == henhouse ) {
            System.out.println("The hen does not want to talk.");
        } else {
            System.out.println("There's no one here to talk to.");
        }
    }

    private void give(String noun) {
        if (noun.isEmpty()) {
            System.out.println("Give what?");
            return;
        }
        String itemName = noun.split(" ")[0];   // "give book to gardener" -> "book"
        if (!inventory.hasItem(itemName)) {
            System.out.println("You don't have a " + itemName + ".");
            return;
        }

        if ( itemName.equals("book") && currentRoom == conservatory && !bookTraded ) {
            bookTraded = true;
            inventory.removeItem("book");
            conservatory.getItems().addItem(new Item("chocolate", "A bar of dark chocolate."));
            conservatory.getItems().addItem(new Item("strawberries", "A punnet of ripe strawberries."));
            score.solvePuzzle();
            System.out.println("The Gardener grins. 'Lovely. Chocolate or strawberries - only one, mind!'");
        } else if ( itemName.equals("cake") && currentRoom == greatHall ) {
            finishGame();
        } else {
            System.out.println("No one here wants that.");
        }
    }

    private void sleep() {
        if ( currentRoom != cellar || cellarEscaped ) {
            System.out.println("No time for a nap - the King wants his cake!");
            return;
        }
        timesSlept++;
        movesLeft -= SLEEP_COST;
        if ( timesSlept < 2 ) {
            System.out.println("You curl up on the damp floor. The chef snores. Loudly. (-"
                    + SLEEP_COST + " moves)");
        } else {
            cellarEscaped = true;
            System.out.println("You wake to the door creaking open. 'Learnt your lesson? Go on, out,'");
            System.out.println("grunts the guard. 'And keep your bum off that throne.' (-" + SLEEP_COST + " moves)");
        }
    }

    private void bake() {
        if ( currentRoom != kitchen ) {
            System.out.println("You need the oven in the kitchen.");
            return;
        }
        if ( inventory.hasItem("cake") ) {
            System.out.println("You've already baked it! Take it to the King.");
            return;
        }

        String[] needed = {"flour", "sugar", "egg", "milk", "butter"};
        String missing = "";
        for (String ingredient : needed) {
            if ( !inventory.hasItem(ingredient) ) {
                missing += ingredient + " ";
            }
        }
        boolean hasChocolate = inventory.hasItem("chocolate");
        boolean hasStrawberries = inventory.hasItem("strawberries");
        if (!hasChocolate && !hasStrawberries) {
            missing += "(something the King loves)";
        }
        if ( !missing.isEmpty() ) {
            System.out.println("You're still missing: " + missing.trim());
            return;
        }

        for (String ingredient : needed) {
            inventory.removeItem(ingredient);
        }
        strawberryCake = !hasChocolate;
        inventory.removeItem(strawberryCake ? "strawberries" : "chocolate");

        String flavour = strawberryCake ? "strawberry" : "chocolate";
        inventory.addItem(new Item("cake", "A " + flavour + " cake, fresh from the oven."));
        score.solvePuzzle();
        System.out.println("You mix, pour and bake. Out comes a golden " + flavour + " cake!");
    }

    private void finishGame() {
        inventory.removeItem("cake");
        score.solvePuzzle();
        if ( strawberryCake ) {
            System.out.println("The King takes a bite... and turns purple. 'STRAWBERRIES?!'");
            System.out.println("He eats it anyway, scowling the whole time. (-" + STRAWBERRY_PENALTY + " points)");
            score.addPenalty(STRAWBERRY_PENALTY);
        } else {
            System.out.println("The King takes a bite and sighs happily. 'Magnificent. You're my new head chef!'");
        }
        System.out.println("\n*** YOU WIN *** (with " + movesLeft + " moves to spare)");
        running = false;
    }

    // display commands

    private void describeRoom() {
        System.out.println("\n== " + currentRoom.getName() + " ==");
        System.out.println(currentRoom.getDescription());
        if ( !currentRoom.getItems().isEmpty() ) {
            System.out.println("You see: " + currentRoom.getItems().displayInventory().trim());
        }
        System.out.println("Exits: " + currentRoom.getExitList());
    }

    private void showInventory() {
        if (inventory.isEmpty()) {
            System.out.println("You're not carrying anything.");
        } else {
            System.out.println("You're carrying: " + inventory.displayInventory().trim());
        }
    }

    private void showScore() {
        System.out.println("Current score: " + (int) score.getScore());
    }

    private void showMap() {
        placeOnMap(currentRoom, '@');
        System.out.print(map.display());
        placeOnMap(currentRoom, currentRoom.getSymbol());
        System.out.println("@ = you. Rooms appear once you've visited them.");
    }

    private void printIntro() {
        System.out.println("=== GIVE THE KING HIS CAKE ===");
        System.out.println("The royal chef has been thrown in the cellar for burning the toast.");
        System.out.println("You, a lowly kitchen hand, are summoned to the Great Hall.");
        System.out.println("'I want a CAKE,' booms the King. 'An if I have to ask again, there'll be trouble.'");
        System.out.println("You have " + MAX_MOVES + " moves. Type 'help' for commands.");
    }

    private void printHelp() {
        System.out.println("Commands:");
        System.out.println("go [north/south/east/west]  (or just n/s/e/w)");
        System.out.println("look [thing] | take <item> | open <thing> | move <thing> | use <item> | read <thing> | give <item>");
        System.out.println("talk | sit | sleep | bake | inventory (i) | map | help | quit");
    }
}