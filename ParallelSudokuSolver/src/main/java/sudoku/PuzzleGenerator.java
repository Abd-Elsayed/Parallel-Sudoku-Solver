
package sudoku;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

// Bonus: puzzle generator. Every puzzle it makes has exactly one solution
public class PuzzleGenerator {

    private final Random random;

    public PuzzleGenerator() {
        this.random = new Random();
    }

    // Same seed = same puzzles
    public PuzzleGenerator(long seed) {
        this.random = new Random(seed);
    }

    // Make a puzzle with (at most) this many blank cells
    public SudokuBoard generate(int blanks) {

        SudokuBoard board = generateSolved();

        List<Integer> positions = new ArrayList<>();

        for (int i = 0; i < 81; i++) {
            positions.add(i);
        }

        // Remove cells in random order
        Collections.shuffle(positions, random);

        int removed = 0;

        for (int position : positions) {

            if (removed >= blanks) {
                break;
            }

            int row = position / 9;
            int col = position % 9;

            // Remove the number (keep it to put it back if needed)
            int oldValue = board.get(row, col);

            board.set(row, col, 0);

            // Still exactly one solution? Then keep the cell empty
            if (countSolutions(board.clone(), 2) == 1) {
                removed++;
            } else {
                board.set(row, col, oldValue);
            }
        }

        return board;
    }

    // Random complete valid board
    public SudokuBoard generateSolved() {

        SudokuBoard board = new SudokuBoard(new int[9][9]);

        fill(board);

        return board;
    }

    // Fill the board with backtracking, trying digits in random order
    private boolean fill(SudokuBoard board) {

        int[] emptyCell = board.findEmptyCell();

        if (emptyCell == null) {
            return true;
        }

        int row = emptyCell[0];
        int col = emptyCell[1];

        List<Integer> numbers = new ArrayList<>();

        for (int n = 1; n <= 9; n++) {
            numbers.add(n);
        }

        // Random order of the digits
        Collections.shuffle(numbers, random);

        for (int number : numbers) {

            if (board.isValidMove(row, col, number)) {

                board.set(row, col, number);

                if (fill(board)) {
                    return true;
                }

                board.set(row, col, 0);
            }
        }

        return false;
    }

    // Count the solutions (stops at "limit"); it works on the cell with the fewest choices
    public static int countSolutions(SudokuBoard board, int limit) {

        int bestRow = -1;
        int bestCol = -1;
        int bestCount = 10;

        for (int row = 0; row < 9; row++) {

            for (int col = 0; col < 9; col++) {

                if (board.get(row, col) == 0) {

                    int count = 0;

                    for (int n = 1; n <= 9; n++) {
                        if (board.isValidMove(row, col, n)) {
                            count++;
                        }
                    }

                    if (count < bestCount) {
                        bestCount = count;
                        bestRow = row;
                        bestCol = col;
                    }
                }
            }
        }

        // No empty cell: one complete solution
        if (bestRow == -1) {
            return 1;
        }

        // An empty cell with no valid digit: dead end
        if (bestCount == 0) {
            return 0;
        }

        int solutions = 0;

        for (int n = 1; n <= 9; n++) {

            if (board.isValidMove(bestRow, bestCol, n)) {

                board.set(bestRow, bestCol, n);

                solutions += countSolutions(board, limit - solutions);

                board.set(bestRow, bestCol, 0);

                if (solutions >= limit) {
                    return solutions;
                }
            }
        }

        return solutions;
    }
}
