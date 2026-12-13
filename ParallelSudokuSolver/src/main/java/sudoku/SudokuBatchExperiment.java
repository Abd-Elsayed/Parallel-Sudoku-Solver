
package sudoku;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

// Experiments for the report: 
public class SudokuBatchExperiment {

    
    private static final int RUNS = 3;

 
    private static final int MAX_DEPTH = 2;

    
    private static final int[] DEPTHS_TO_TEST = {0, 1, 2, 3, 4, 5};

    
    private static final int GENERATED_COUNT = 10;

    
    private static final int GENERATED_BLANKS = 50;

    public static void main(String[] args) {

        System.out.println("========================================");
        System.out.println("   PARALLEL SUDOKU - BATCH EXPERIMENTS");
        System.out.println("========================================");
        System.out.println("Available processors: "
                + Runtime.getRuntime().availableProcessors());
        System.out.println("Runs per puzzle     : " + RUNS);
        System.out.println();

        SudokuSolver sequential = new SequentialSudokuSolver();
        SudokuSolver parallel = new ParallelSudokuSolver(MAX_DEPTH);

        
        warmUp(sequential, parallel);

        
        List<String> levels = new ArrayList<>();
        List<Double> seqTimes = new ArrayList<>();
        List<Double> parTimes = new ArrayList<>();

        
        System.out.println("PART 1: Easy / Medium / Hard puzzles (maxDepth = "
                + MAX_DEPTH + ")");
        System.out.println();

        System.out.printf("%-10s %-8s %-16s %-16s %-9s %-8s%n",
                "Puzzle", "Level", "Sequential (ms)", "Parallel (ms)",
                "Speedup", "Correct");

        StringBuilder csv = new StringBuilder(
                "puzzle,level,sequential_ms,parallel_ms,speedup\n");

        for (int i = 0; i < PuzzleLibrary.count(); i++) {

            SudokuBoard puzzle = PuzzleLibrary.get(i);

            double seqMs = measureAverageMs(sequential, puzzle);
            double parMs = measureAverageMs(parallel, puzzle);
            double speedup = seqMs / parMs;

            
            boolean correct = sameSolution(sequential, parallel, puzzle);

            System.out.printf("%-10s %-8s %-16.3f %-16.3f %-9.2f %-8s%n",
                    PuzzleLibrary.NAMES[i],
                    PuzzleLibrary.LEVELS[i],
                    seqMs, parMs, speedup,
                    correct ? "YES" : "NO");

            csv.append(PuzzleLibrary.NAMES[i]).append(",")
                    .append(PuzzleLibrary.LEVELS[i]).append(",")
                    .append(String.format("%.3f,%.3f,%.2f%n", seqMs, parMs, speedup));

            levels.add(PuzzleLibrary.LEVELS[i]);
            seqTimes.add(seqMs);
            parTimes.add(parMs);
        }

        System.out.println();
        // Part 2: aggregate statistics
        System.out.println("PART 2: Aggregate statistics");
        System.out.println();

        printStatistics("All puzzles", levels, seqTimes, parTimes, null);
        printStatistics("Easy", levels, seqTimes, parTimes, "Easy");
        printStatistics("Medium", levels, seqTimes, parTimes, "Medium");
        printStatistics("Hard", levels, seqTimes, parTimes, "Hard");

        System.out.println();
        // Part 3: threshold (maxDepth) tuning
        System.out.println("PART 3: Threshold tuning on puzzle \""
                + PuzzleLibrary.NAMES[4] + "\"");
        System.out.println("(maxDepth 0 = no splitting, one task only)");
        System.out.println();

        SudokuBoard hard = PuzzleLibrary.get(4);

        double seqHard = measureAverageMs(sequential, hard);

        System.out.printf("%-10s %-16s %-9s%n",
                "maxDepth", "Parallel (ms)", "Speedup");

        csv.append("\nmaxDepth,parallel_ms,speedup_vs_sequential\n");

        int bestDepth = 0;
        double bestTime = Double.MAX_VALUE;

        for (int depth : DEPTHS_TO_TEST) {

            double parMs = measureAverageMs(new ParallelSudokuSolver(depth), hard);

            System.out.printf("%-10d %-16.3f %-9.2f%n",
                    depth, parMs, seqHard / parMs);

            csv.append(String.format("%d,%.3f,%.2f%n", depth, parMs, seqHard / parMs));

            if (parMs < bestTime) {
                bestTime = parMs;
                bestDepth = depth;
            }
        }

        System.out.println();
        System.out.println("Sequential time: " + String.format("%.3f", seqHard) + " ms");
        System.out.println("Best threshold : maxDepth = " + bestDepth);

        System.out.println();
        // Part 4: batch of generated puzzles
        System.out.println("PART 4: Batch of " + GENERATED_COUNT
                + " generated puzzles (" + GENERATED_BLANKS + " blanks each)");
        System.out.println();

        PuzzleGenerator generator = new PuzzleGenerator(2026);

        double totalSeq = 0;
        double totalPar = 0;

        for (int i = 0; i < GENERATED_COUNT; i++) {

            SudokuBoard puzzle = generator.generate(GENERATED_BLANKS);

            totalSeq += measureAverageMs(sequential, puzzle);
            totalPar += measureAverageMs(parallel, puzzle);
        }

        System.out.printf("Average sequential time: %.3f ms%n", totalSeq / GENERATED_COUNT);
        System.out.printf("Average parallel time  : %.3f ms%n", totalPar / GENERATED_COUNT);
        System.out.printf("Total sequential time  : %.3f ms%n", totalSeq);
        System.out.printf("Total parallel time    : %.3f ms%n", totalPar);

        try {
            Files.writeString(Path.of("results.csv"), csv.toString());
            System.out.println();
            System.out.println("Results saved to results.csv");
        } catch (IOException e) {
            System.out.println("Could not save results.csv: " + e.getMessage());
        }
    }

    
    private static void warmUp(SudokuSolver sequential, SudokuSolver parallel) {

        for (int i = 0; i < 5; i++) {

            sequential.solve(PuzzleLibrary.get(2));
            parallel.solve(PuzzleLibrary.get(2));
        }
    }

    
    private static double measureAverageMs(SudokuSolver solver, SudokuBoard original) {

        long totalTime = 0;

        for (int i = 0; i < RUNS; i++) {

            // Fresh copy for each run
            SudokuBoard board = original.clone();

            long start = System.nanoTime();

            boolean result = solver.solve(board);

            long end = System.nanoTime();

            if (!result || !board.isComplete()) {
                throw new RuntimeException("Sudoku solving failed!");
            }

            totalTime += end - start;
        }

        return totalTime / (double) RUNS / 1_000_000.0;
    }

    // Check: same complete solution and the given numbers are kept
    private static boolean sameSolution(SudokuSolver a, SudokuSolver b,
                                        SudokuBoard original) {

        SudokuBoard boardA = original.clone();
        SudokuBoard boardB = original.clone();

        if (!a.solve(boardA) || !b.solve(boardB)) {
            return false;
        }

        for (int row = 0; row < 9; row++) {

            for (int col = 0; col < 9; col++) {

                if (boardA.get(row, col) != boardB.get(row, col)) {
                    return false;
                }

                int given = original.get(row, col);

                if (given != 0 && given != boardA.get(row, col)) {
                    return false;
                }
            }
        }

        // Final check with the validator
        return SudokuValidator.isValidSolution(original, boardA);
    }

    // Print averages and speedup (level == null means all puzzles)
    private static void printStatistics(String title, List<String> levels,
                                        List<Double> seqTimes, List<Double> parTimes,
                                        String level) {

        int count = 0;
        double sumSeq = 0;
        double sumPar = 0;
        double sumSpeedup = 0;
        double bestSpeedup = 0;
        double worstSpeedup = Double.MAX_VALUE;

        for (int i = 0; i < levels.size(); i++) {

            if (level != null && !levels.get(i).equals(level)) {
                continue;
            }

            double speedup = seqTimes.get(i) / parTimes.get(i);

            count++;
            sumSeq += seqTimes.get(i);
            sumPar += parTimes.get(i);
            sumSpeedup += speedup;
            bestSpeedup = Math.max(bestSpeedup, speedup);
            worstSpeedup = Math.min(worstSpeedup, speedup);
        }

        System.out.printf("%-12s puzzles=%d  avgSeq=%.3f ms  avgPar=%.3f ms  "
                        + "avgSpeedup=%.2f  best=%.2f  worst=%.2f%n",
                title, count, sumSeq / count, sumPar / count,
                sumSpeedup / count, bestSpeedup, worstSpeedup);
    }
}
