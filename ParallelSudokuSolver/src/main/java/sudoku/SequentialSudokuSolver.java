
package sudoku;

import java.util.concurrent.atomic.AtomicReference;

// Sequential solver: recursive backtracking
public class SequentialSudokuSolver implements SudokuSolver {

    // Solve the board; false if it is invalid or has no solution
    @Override
    public boolean solve(SudokuBoard board) {

        if (board == null || !board.isValidBoard()) {
            return false;
        }

        return solveBacktracking(board);
    }

    // Recursive backtracking
    private boolean solveBacktracking(SudokuBoard board) {

        // Find an empty cell
        int[] emptyCell = board.findEmptyCell();

        // No empty cell means the Sudoku is solved
        if (emptyCell == null) {
            return board.isComplete();
        }

        int row = emptyCell[0];
        int col = emptyCell[1];

        // Try the digits 1 to 9
        for (int number = 1; number <= 9; number++) {

            if (board.isValidMove(row, col, number)) {

                // Put the digit
                board.set(row, col, number);

                // Try to solve the rest
                if (solveBacktracking(board)) {
                    return true;
                }

                // Undo the digit (backtrack)
                board.set(row, col, 0);
            }
        }

        return false;
    }

    // Same as solve(board) but stops early when "stop" already holds a solution (used by the parallel solver)
    public boolean solve(SudokuBoard board, AtomicReference<SudokuBoard> stop) {

        if (board == null || !board.isValidBoard()) {
            return false;
        }

        return solveBacktracking(board, stop);
    }

    // Backtracking with an early-stop check
    private boolean solveBacktracking(SudokuBoard board,
                                      AtomicReference<SudokuBoard> stop) {

        // Another task already found the solution: stop searching
        if (stop != null && stop.get() != null) {
            return false;
        }

        // Find an empty cell
        int[] emptyCell = board.findEmptyCell();

        // No empty cell means the Sudoku is solved
        if (emptyCell == null) {
            return board.isComplete();
        }

        int row = emptyCell[0];
        int col = emptyCell[1];

        // Try the digits 1 to 9
        for (int number = 1; number <= 9; number++) {

            if (board.isValidMove(row, col, number)) {

                // Put the digit
                board.set(row, col, number);

                // Try to solve the rest
                if (solveBacktracking(board, stop)) {
                    return true;
                }

                // Undo the digit (backtrack)
                board.set(row, col, 0);
            }
        }

        return false;
    }
}
