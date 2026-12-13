
package sudoku;

// Six real puzzles. Level = how much work backtracking needs (Easy / Medium / Hard)
public class PuzzleLibrary {

    public static final String[] NAMES = {
            "Easy 1", "Easy 2",
            "Medium 1", "Medium 2",
            "Hard 1", "Hard 2"
    };

    public static final String[] LEVELS = {
            "Easy", "Easy",
            "Medium", "Medium",
            "Hard", "Hard"
    };

    // Each puzzle is 81 characters, row by row (0 = empty cell)
    private static final String[] PUZZLES = {

            // Easy 1
            "003020600900305001001806400008102900700000008006708200002609500800203009005010300",

            // Easy 2
            "030050040008010500460000012070502080000603000040109030250000098001020600080060020",

            // Medium 1
            "100007090030020008009600500005300900010080002600004000300000010040000007007000300",

            // Medium 2
            "850002400720000009004000000000107002305000900040000000000080070017000000000036040",

            // Hard 1
            "000000010400000000020000000000050407008000300001090000300400200050100000000806000",

            // Hard 2
            "000000000000003085001020000000507000004000100090000000500000073002010000000040009"
    };

    // Number of puzzles
    public static int count() {
        return PUZZLES.length;
    }

    // Get puzzle number "index" as a board
    public static SudokuBoard get(int index) {

        String text = PUZZLES[index];

        String[] rows = new String[9];

        for (int row = 0; row < 9; row++) {
            rows[row] = text.substring(row * 9, row * 9 + 9);
        }

        return SudokuIO.fromStrings(rows);
    }
}
