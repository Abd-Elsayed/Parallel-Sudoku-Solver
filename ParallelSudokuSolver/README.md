# Parallel Sudoku Solver (Project 5)

Sudoku solver in Java using **backtracking**, plus a **parallel version using Fork/Join**
(`ForkJoinPool` + `RecursiveTask`). Requires Java 17 or newer.

## Classes

| Class | Job |
|---|---|
| `SudokuBoard` | The 9x9 board: `get`, `set`, `isValidMove`, `isComplete`, `clone` ... |
| `SudokuSolver` | Interface: `boolean solve(SudokuBoard board)` |
| `SequentialSudokuSolver` | Pure recursive backtracking |
| `ParallelSudokuSolver` | Fork/Join: splits the search tree at the first `maxDepth` levels, then solves sequentially |
| `SudokuIO` | Load a puzzle from a file / strings, save a board to a file |
| `SudokuExperiment` | Original experiment (5 puzzles, sequential vs parallel table) |
| `PuzzleLibrary` | 6 real puzzles: 2 Easy, 2 Medium, 2 Hard |
| `SudokuBatchExperiment` | Easy/Medium/Hard table, aggregate statistics, threshold tuning, generated batch, saves `results.csv` |
| `PuzzleGenerator` | **Bonus**: generates random puzzles with exactly one solution |
| `SudokuGUI` | **Bonus**: Swing window - load, generate, solve, save |
| `SudokuValidator` | Checks a board against the Sudoku rules (used to verify the solver results) |
| `SudokuTests` | Simple self-checking tests (PASS / FAIL) |

## How the parallel solver works

1. Find the first empty cell and try every valid digit (1-9).
2. For each valid digit create a new `SolveTask` (with a **copy** of the board) and `fork()` it.
3. This is repeated until `depth >= maxDepth` (**the threshold**). After that each task
   finishes the puzzle with the normal sequential backtracking (no more tiny tasks).
4. The first task that finds a solution stores it in a shared `AtomicReference`.
   All other tasks check this reference (also inside the backtracking loop) and stop.

## How to run

### NetBeans
Open the folder as a Maven project, then right-click a file -> **Run File**:
`SudokuExperiment`, `SudokuBatchExperiment`, `SudokuGUI`, or `SudokuTests`.

### Command line
```
mkdir out
javac -d out src/main/java/sudoku/*.java
java -cp out sudoku.SudokuExperiment
java -cp out sudoku.SudokuBatchExperiment
java -cp out sudoku.SudokuTests
java -cp out sudoku.SudokuGUI
```
Run these from the project folder (so the `puzzles` folder and `results.csv` are found).

## Puzzle file format

9 lines, 9 characters each. `0` or `.` = empty cell. Lines starting with `#` are ignored.
Examples are in the `puzzles` folder (`easy1.txt` ... `hard2.txt`).

## Documentation, bonus features and environment

- Report: `Project_Report.pdf` (backtracking, design, parallel split rationale, results).
- Bonus features: GUI (`SudokuGUI`), puzzle generator (`PuzzleGenerator`), batch solving with statistics (`SudokuBatchExperiment`).
- Environment: Java 17 or newer, Maven project, NetBeans IDE, Java Swing GUI. No external libraries.
- Evidence: screenshots in the `Evidence` folder.
