
package sudoku;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

// Simple tests (no JUnit needed): run it and look for PASS / FAIL
public class SudokuTests {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws IOException {

        testBoardRules();
        testSolversOnLibraryPuzzles();
        testInvalidAndUnsolvable();
        testFileInputOutput();
        testGenerator();
        testLibraryPuzzlesHaveOneSolution();
        testValidator();

        System.out.println();
        System.out.println("Passed: " + passed + "   Failed: " + failed);

        if (failed > 0) {
            System.exit(1);
        }
    }

    // Print PASS or FAIL for one test
    private static void check(String name, boolean condition) {

        if (condition) {
            passed++;
            System.out.println("PASS  " + name);
        } else {
            failed++;
            System.out.println("FAIL  " + name);
        }
    }

    // Rules of the board
    private static void testBoardRules() {

        SudokuBoard board = PuzzleLibrary.get(0);

        check("isValidMove rejects a number already in the row", !board.isValidMove(0, 0, 3));
        check("isValidMove rejects a number already in the column", !board.isValidMove(0, 0, 9));
        check("isValidMove rejects a number already in the 3x3 box", !board.isValidMove(0, 0, 1));
        check("isValidMove accepts a valid number", board.isValidMove(0, 0, 4));

        SudokuBoard copy = board.clone();
        copy.set(0, 0, 4);
        check("clone() is independent from the original", board.get(0, 0) == 0);

        check("a puzzle with blanks is not complete", !board.isComplete());
    }

    // Both solvers on the library puzzles (the hard ones are skipped to stay fast)
    private static void testSolversOnLibraryPuzzles() {

        SudokuSolver sequential = new SequentialSudokuSolver();
        SudokuSolver parallel = new ParallelSudokuSolver(2);

        for (int i = 0; i < 4; i++) {

            SudokuBoard puzzle = PuzzleLibrary.get(i);

            SudokuBoard a = puzzle.clone();
            SudokuBoard b = puzzle.clone();

            boolean okA = sequential.solve(a);
            boolean okB = parallel.solve(b);

            check(PuzzleLibrary.NAMES[i] + ": sequential solves it", okA && a.isComplete());
            check(PuzzleLibrary.NAMES[i] + ": parallel solves it", okB && b.isComplete());
            check(PuzzleLibrary.NAMES[i] + ": both give the same solution", sameBoard(a, b));
            check(PuzzleLibrary.NAMES[i] + ": given numbers are kept", keepsGivens(puzzle, a));
        }
    }

    // Invalid, unsolvable and null boards must be rejected
    private static void testInvalidAndUnsolvable() {

        SudokuSolver sequential = new SequentialSudokuSolver();
        SudokuSolver parallel = new ParallelSudokuSolver(2);

        SudokuBoard invalid = SudokuIO.fromStrings(new String[]{
                "550000000", "000000000", "000000000",
                "000000000", "000000000", "000000000",
                "000000000", "000000000", "000000000"});

        check("sequential rejects an invalid board", !sequential.solve(invalid.clone()));
        check("parallel rejects an invalid board", !parallel.solve(invalid.clone()));

        SudokuBoard unsolvable = SudokuIO.fromStrings(new String[]{
                "516849732", "307605000", "809700065",
                "135060907", "472591006", "968370050",
                "253186074", "684207500", "791050608"});

        check("sequential returns false for an unsolvable puzzle", !sequential.solve(unsolvable.clone()));
        check("parallel returns false for an unsolvable puzzle", !parallel.solve(unsolvable.clone()));

        check("sequential returns false for null", !sequential.solve(null));
        check("parallel returns false for null", !parallel.solve(null));
    }

    // Save / load round trip and a bad file
    private static void testFileInputOutput() throws IOException {

        Path file = Files.createTempFile("sudoku-test", ".txt");

        SudokuBoard original = PuzzleLibrary.get(2);

        SudokuIO.toFile(original, file.toString());
        SudokuBoard loaded = SudokuIO.fromFile(file.toString());

        check("save then load gives the same board", sameBoard(original, loaded));

        Files.writeString(file, "123\n456\n");

        boolean rejected = false;

        try {
            SudokuIO.fromFile(file.toString());
        } catch (IllegalArgumentException e) {
            rejected = true;
        }

        check("a file with the wrong number of rows is rejected", rejected);

        Files.delete(file);
    }

    // The generator makes puzzles with exactly one solution
    private static void testGenerator() {

        PuzzleGenerator generator = new PuzzleGenerator(1);

        SudokuBoard solved = generator.generateSolved();
        check("generated solved board is complete and valid", solved.isComplete());

        SudokuBoard puzzle = generator.generate(45);

        int blanks = 0;

        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                if (puzzle.get(row, col) == 0) {
                    blanks++;
                }
            }
        }

        check("generated puzzle has blank cells", blanks > 0);
        check("generated puzzle has exactly one solution",
                PuzzleGenerator.countSolutions(puzzle.clone(), 2) == 1);

        SudokuBoard solution = puzzle.clone();
        check("generated puzzle can be solved",
                new ParallelSudokuSolver(2).solve(solution) && keepsGivens(puzzle, solution));
    }

    // Every library puzzle has exactly one solution
    private static void testLibraryPuzzlesHaveOneSolution() {

        for (int i = 0; i < PuzzleLibrary.count(); i++) {

            check(PuzzleLibrary.NAMES[i] + " has exactly one solution",
                    PuzzleGenerator.countSolutions(PuzzleLibrary.get(i), 2) == 1);
        }
    }

    // True if both boards have the same numbers
    private static boolean sameBoard(SudokuBoard a, SudokuBoard b) {

        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                if (a.get(row, col) != b.get(row, col)) {
                    return false;
                }
            }
        }

        return true;
    }

    // True if the solution keeps the original numbers
    private static boolean keepsGivens(SudokuBoard puzzle, SudokuBoard solution) {

        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                if (puzzle.get(row, col) != 0
                        && puzzle.get(row, col) != solution.get(row, col)) {
                    return false;
                }
            }
        }

        return true;
    }

    // The validator accepts correct solutions and rejects wrong boards
    private static void testValidator() {

        SudokuBoard puzzle = PuzzleLibrary.get(0);
        SudokuBoard solved = puzzle.clone();
        new SequentialSudokuSolver().solve(solved);

        check("validator: puzzle has no conflicts", SudokuValidator.hasNoConflicts(puzzle));
        check("validator: puzzle with blanks is not fully solved", !SudokuValidator.isFullySolved(puzzle));
        check("validator: accepts the solver result", SudokuValidator.isValidSolution(puzzle, solved));

        // Repeat a number in the first row
        SudokuBoard broken = solved.clone();
        broken.set(0, 0, broken.get(0, 1));
        check("validator: rejects a repeated number", !SudokuValidator.hasNoConflicts(broken));
        check("validator: rejects a broken solution", !SudokuValidator.isValidSolution(puzzle, broken));

        // A complete valid board that does not keep the given numbers
        SudokuBoard other = new PuzzleGenerator(5).generateSolved();
        check("validator: rejects a solution that changes the given numbers",
                !SudokuValidator.isValidSolution(puzzle, other));

        check("validator: rejects null", !SudokuValidator.isValidSolution(puzzle, null));
    }
}
