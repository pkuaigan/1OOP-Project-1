/**
 * Task 5 (10 marks): tracks visited rooms and solved puzzles.
 * Implement the scoring rule from the assignment handout.
 */
public class Score {
    // Required constant: do not rename it or change its value.
    private final int PUZZLE_VALUE = 10;

    // TODO: add fields for the starting score, rooms visited and puzzles solved.

    public Score(int startingScore) {
        // TODO: record the starting score and initialise counts.
    }

    public void visitRoom() {
        // TODO: update the number of rooms visited.
    }

    public void solvePuzzle() {
        // TODO: update the number of puzzles solved.
    }

    public double getScore() {
        // TODO: starting score - rooms visited + puzzles solved * PUZZLE_VALUE.
        return 0.0;
    }
}
