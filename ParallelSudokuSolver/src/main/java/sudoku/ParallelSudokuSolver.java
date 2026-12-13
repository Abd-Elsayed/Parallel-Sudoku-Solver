
package sudoku;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveTask;
import java.util.concurrent.atomic.AtomicReference;

// Parallel solver using Fork/Join: one task for each valid digit at the first levels
public class ParallelSudokuSolver implements SudokuSolver {

    // Threshold: below this depth we split, after it we solve sequentially
    private final int maxDepth;

    public ParallelSudokuSolver(int maxDepth) {
        this.maxDepth = maxDepth;
    }

    // Solve the board in parallel; the solution is copied into "board"
    @Override
    public boolean solve(SudokuBoard board) {

        // Reject null or invalid boards
        if (board == null || !board.isValidBoard()) {
            return false;
        }

        // Shared place for the first solution found
        AtomicReference<SudokuBoard> solution = new AtomicReference<>();

        // Pool of worker threads (one per core)
        ForkJoinPool pool = new ForkJoinPool();

        try {
            // Root task works on its own copy of the board
            SolveTask task = new SolveTask(
                    board.clone(),
                    solution,
                    0
            );

            SudokuBoard result = pool.invoke(task);

            if (result != null) {
                // Give the solution back to the caller
                board.copyFrom(result);
                return true;
            }

            return false;

        } finally {
            // Always close the pool
            pool.shutdown();
        }
    }

    // One task = continue solving one copy of the board
    private class SolveTask extends RecursiveTask<SudokuBoard> {

        private final SudokuBoard board;
        private final AtomicReference<SudokuBoard> solution;
        private final int depth;

        public SolveTask(
                SudokuBoard board,
                AtomicReference<SudokuBoard> solution,
                int depth) {

            this.board = board;
            this.solution = solution;
            this.depth = depth;
        }

        @Override
        protected SudokuBoard compute() {

            // Stop if another task already found a solution
            if (solution.get() != null) {
                return solution.get();
            }

            // This board is a full valid grid: it is the solution
            if (board.isComplete()) {
                SudokuBoard result = board.clone();
                solution.compareAndSet(null, result);
                return solution.get();
            }

            // Next empty cell = next decision point
            int[] emptyCell = board.findEmptyCell();

            if (emptyCell == null) {
                return null;
            }

            int row = emptyCell[0];
            int col = emptyCell[1];

            // Threshold reached: stop splitting and use sequential backtracking
            if (depth >= maxDepth) {

                SudokuBoard result = board.clone();

                SequentialSudokuSolver solver =
                        new SequentialSudokuSolver();

                if (solver.solve(result, solution)) {
                    solution.compareAndSet(null, result.clone());
                    return solution.get();
                }

                return null;
            }

            // Split: one task for each valid digit
            List<SolveTask> tasks = new ArrayList<>();

            for (int num = 1; num <= 9; num++) {

                if (board.isValidMove(row, col, num)) {

                    // Each task gets its own copy (no shared board)
                    SudokuBoard newBoard = board.clone();
                    newBoard.set(row, col, num);

                    SolveTask newTask = new SolveTask(
                            newBoard,
                            solution,
                            depth + 1
                    );

                    tasks.add(newTask);
                }
            }

            // (fork: start all tasks, then join: wait for all of them)
            for (SolveTask task : tasks) {
                task.fork();
            }

            // (fork: start all tasks, then join: wait for all of them)
            for (SolveTask task : tasks) {
                task.join();
            }

            return solution.get();
        }
    }
}
