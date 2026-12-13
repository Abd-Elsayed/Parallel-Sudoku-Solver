package sudoku;

// Validator: checks a board against the Sudoku rules.
// It does not use the solvers, so it can be used to verify their results.
public class SudokuValidator {

    // True if no digit is repeated in any row, column or 3x3 box (empty cells are ignored)
    public static boolean hasNoConflicts(SudokuBoard board) {

        if (board == null) {
            return false;
        }

        for (int i = 0; i < 9; i++) {

            boolean[] inRow = new boolean[10];
            boolean[] inColumn = new boolean[10];
            boolean[] inBox = new boolean[10];

            for (int j = 0; j < 9; j++) {

                // Row i, column i and box i (boxes are numbered 0 to 8)
                int rowValue = board.get(i, j);
                int columnValue = board.get(j, i);
                int boxValue = board.get((i / 3) * 3 + j / 3, (i % 3) * 3 + j % 3);

                if (!markDigit(inRow, rowValue)
                        || !markDigit(inColumn, columnValue)
                        || !markDigit(inBox, boxValue)) {
                    return false;
                }
            }
        }

        return true;
    }

    // True if the board is completely filled and every row, column and box has the digits 1-9 once
    public static boolean isFullySolved(SudokuBoard board) {

        if (!hasNoConflicts(board)) {
            return false;
        }

        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                if (board.get(row, col) == 0) {
                    return false;
                }
            }
        }

        return true;
    }

    // True if "solved" is a correct solution of "puzzle": fully solved and the given numbers are kept
    public static boolean isValidSolution(SudokuBoard puzzle, SudokuBoard solved) {

        if (puzzle == null || solved == null) {
            return false;
        }

        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {

                int given = puzzle.get(row, col);

                if (given != 0 && given != solved.get(row, col)) {
                    return false;
                }
            }
        }

        return isFullySolved(solved);
    }

    // Mark a digit as used; false if it is invalid or was already used (0 = empty, ignored)
    private static boolean markDigit(boolean[] used, int digit) {

        if (digit == 0) {
            return true;
        }

        if (digit < 1 || digit > 9 || used[digit]) {
            return false;
        }

        used[digit] = true;

        return true;
    }
}
