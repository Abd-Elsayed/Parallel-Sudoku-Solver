
package sudoku;

// Every solver must provide solve()
public interface SudokuSolver {

    // Returns true if the board was solved (the solution is written into the board)
    boolean solve(SudokuBoard board);

}
