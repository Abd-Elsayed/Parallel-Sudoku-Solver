
package sudoku;

public class SudokuBoard {

    // The 9x9 board (0 = empty cell)
    private int[][] grid;

    // Constructor: copies the values
    public SudokuBoard(int[][] values) {
        grid = new int[9][9];

        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                grid[row][col] = values[row][col];
            }
        }
    }

    // Get value from a cell
    public int get(int row, int col) {
        return grid[row][col];
    }

    // Set value in a cell
    public void set(int row, int col, int value) {
        grid[row][col] = value;
    }

    // Check if a number can be placed in this cell
    public boolean isValidMove(int row, int col, int number) {

        for (int i = 0; i < 9; i++) {
            if (grid[row][i] == number) {
                return false;
            }
        }

        for (int i = 0; i < 9; i++) {
            if (grid[i][col] == number) {
                return false;
            }
        }

        // Top-left corner of the 3x3 box
        int boxRow = (row / 3) * 3;
        int boxCol = (col / 3) * 3;

        // Check the 3x3 box
        for (int r = boxRow; r < boxRow + 3; r++) {
            for (int c = boxCol; c < boxCol + 3; c++) {

                if (grid[r][c] == number) {
                    return false;
                }
            }
        }

        return true;
    }

    // Find the first empty cell (null if there is none)
    public int[] findEmptyCell() {

        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {

                if (grid[row][col] == 0) {
                    return new int[]{row, col};
                }
            }
        }

        return null;
    }

    // Check that no number is repeated in a row, column or box
    public boolean isValidBoard() {

        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {

                int number = grid[row][col];

                if (number != 0) {

                    grid[row][col] = 0;

                    boolean valid = isValidMove(row, col, number);

                    grid[row][col] = number;

                    if (!valid) {
                        return false;
                    }
                }
            }
        }

        return true;
    }

    // Complete = no empty cell and no rule broken
    public boolean isComplete() {
        return findEmptyCell() == null && isValidBoard();
    }

    // Independent copy of the board
    public SudokuBoard clone() {
        return new SudokuBoard(grid);
    }

    // Copy another board into this board
    public void copyFrom(SudokuBoard other) {

        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                grid[row][col] = other.grid[row][col];
            }
        }
    }

    // Print the board
    public void print() {

        for (int row = 0; row < 9; row++) {

            if (row % 3 == 0 && row != 0) {
                System.out.println("------+-------+------");
            }

            for (int col = 0; col < 9; col++) {

                if (col % 3 == 0 && col != 0) {
                    System.out.print("| ");
                }

                if (grid[row][col] == 0) {
                    System.out.print(". ");
                } else {
                    System.out.print(grid[row][col] + " ");
                }
            }

            System.out.println();
        }
    }
}
