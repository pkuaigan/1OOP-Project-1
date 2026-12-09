/**
 * Task 5 (10 marks): tracks visited rooms and solved puzzles.
 * Implement the scoring rule from the assignment handout.
 */
public class Score {
    // Required constant: do not rename it or change its value.
    private final int PUZZLE_VALUE = 10;
 
    private int startingScore;
    private int roomsVisited;
    private int puzzlesSolved;
    private int penalties;   // NEW: the King getting angry, strawberry cake, etc.
 
    public Score(int startingScore) {
        this.startingScore = startingScore;
        roomsVisited = 0;
        puzzlesSolved = 0;
        penalties = 0;
    }
 
    public void visitRoom() {
        roomsVisited++;
    }
 
    public void solvePuzzle() {
        puzzlesSolved++;
    }
 
    public void addPenalty(int points) {
        penalties += points;
    }
 
    public double getScore() {
        return startingScore - roomsVisited + puzzlesSolved * PUZZLE_VALUE - penalties;
    }
}
 
