
package sudoku;

// Original experiment: sequential vs parallel on 5 easy puzzles
public class SudokuExperiment {

    // Number of runs for each puzzle
    private static final int RUNS = 3;

    // Maximum parallel splitting depth (the threshold)
    private static final int MAX_DEPTH = 2;

    public static void main(String[] args) {

        // Create the test puzzles
        SudokuBoard[] puzzles = createPuzzles();

        // Create the two solvers
        SudokuSolver sequential = new SequentialSudokuSolver();

        SudokuSolver parallel = new ParallelSudokuSolver(MAX_DEPTH);

        System.out.println("================================");
        System.out.println("     PARALLEL SUDOKU SOLVER");
        System.out.println("================================");

        System.out.println();

        // Print table header
        System.out.printf("%-10s %-18s %-18s %-10s%n",
                "Puzzle",
                "Sequential (ms)",
                "Parallel (ms)",
                "Speedup");

        // Test all puzzles
        for (int i = 0; i < puzzles.length; i++) {

            SudokuBoard original = puzzles[i];

            // Measure sequential time
            long sequentialTime =
                    measureTime(sequential, original);

            // Measure parallel time
            long parallelTime =
                    measureTime(parallel, original);

            // Convert nanoseconds to milliseconds
            double sequentialMs =
                    sequentialTime / 1_000_000.0;

            double parallelMs =
                    parallelTime / 1_000_000.0;

            // Speedup = sequential time / parallel time
            double speedup =
                    (double) sequentialTime / parallelTime;

            // Print results
            System.out.printf("%-10d %-18.3f %-18.3f %-10.2f%n",
                    i + 1,
                    sequentialMs,
                    parallelMs,
                    speedup);
        }

        System.out.println();
        // Display one puzzle and its solution
        System.out.println("Example Sudoku:");

        puzzles[0].print();

        SudokuBoard solution = puzzles[0].clone();

        if (parallel.solve(solution)) {

            System.out.println();
            System.out.println("Solved Sudoku:");

            solution.print();

        } else {

            System.out.println("No solution found.");
        }
    }

    // Measure average execution time
    private static long measureTime(
            SudokuSolver solver,
            SudokuBoard original) {

        long totalTime = 0;

        for (int i = 0; i < RUNS; i++) {

            // Fresh copy for each run
            SudokuBoard board = original.clone();

            long start = System.nanoTime();

            boolean result = solver.solve(board);

            long end = System.nanoTime();

            // Check correctness
            if (!result || !board.isComplete()) {
                throw new RuntimeException("Sudoku solving failed!");
            }

            totalTime += end - start;
        }

        return totalTime / RUNS;
    }

    // Create five test puzzles
    private static SudokuBoard[] createPuzzles() {

        // A completed Sudoku used to build the puzzles
        String[] solvedRows = {

                "534678912",
                "672195348",
                "198342567",
                "859761423",
                "426853791",
                "713924856",
                "961537284",
                "287419635",
                "345286179"
        };

        SudokuBoard[] puzzles = new SudokuBoard[5];

        puzzles[0] = makePuzzle(solvedRows, 12);
        puzzles[1] = makePuzzle(solvedRows, 14);
        puzzles[2] = makePuzzle(solvedRows, 16);
        puzzles[3] = makePuzzle(solvedRows, 18);
        puzzles[4] = makePuzzle(solvedRows, 20);

        return puzzles;
    }

    // Remove some numbers to create a puzzle
    private static SudokuBoard makePuzzle(
            String[] solvedRows, int blanks) {

        char[][] values = new char[9][9];

        for (int row = 0; row < 9; row++) {

            for (int col = 0; col < 9; col++) {

                values[row][col] = solvedRows[row].charAt(col);
            }
        }

        // Positions of the cells that will be emptied
        int[][] positions = {

                {0, 0}, {1, 3}, {2, 6}, {3, 1}, {4, 4},
                {5, 7}, {6, 2}, {7, 5}, {8, 8}, {0, 4},
                {1, 7}, {2, 1}, {3, 5}, {4, 8}, {5, 2},
                {6, 6}, {7, 0}, {8, 3}, {0, 7}, {2, 4}
        };

        // Make the selected cells empty
        for (int i = 0; i < blanks; i++) {

            int row = positions[i][0];
            int col = positions[i][1];

            values[row][col] = '0';
        }

        // Convert the board to strings
        String[] rows = new String[9];

        for (int row = 0; row < 9; row++) {

            rows[row] = new String(values[row]);
        }

        return SudokuIO.fromStrings(rows);
    }
}
