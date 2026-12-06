public class MapTest {
    public static void main(String[] args) {
        Map map = new Map(5, 3);
        map.placeRoom(new Position(1, 0), 'K');
        map.placeRoom(new Position(3, 2), 'H');
        System.out.print(map.display());
    }
}