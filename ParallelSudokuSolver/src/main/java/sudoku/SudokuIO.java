
package sudoku;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class SudokuIO {

    // Convert 9 strings into a board (0 or . = empty cell)
    public static SudokuBoard fromStrings(String[] rows) {

        int[][] values = new int[9][9];

        for (int row = 0; row < 9; row++) {

            for (int col = 0; col < 9; col++) {

                char ch = rows[row].charAt(col);

                if (ch == '0' || ch == '.') {

                    values[row][col] = 0;

                } else {

                    values[row][col] = ch - '0';
                }
            }
        }

        return new SudokuBoard(values);
    }

    // Print the board
    public static void printBoard(SudokuBoard board) {

        board.print();
    }

    // Load a puzzle from a text file (9 lines of 9 characters)
    public static SudokuBoard fromFile(String path) throws IOException {

        List<String> rows = new ArrayList<>();

        for (String line : Files.readAllLines(Path.of(path))) {

            // Remove spaces; empty lines and # lines are skipped
            line = line.replace(" ", "").trim();

            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }

            rows.add(line);
        }

        // The file must have exactly 9 rows
        if (rows.size() != 9) {
            throw new IllegalArgumentException(
                    "Puzzle file must contain 9 rows, found " + rows.size());
        }

        for (String row : rows) {

            // Each row must have 9 characters
            if (row.length() != 9) {
                throw new IllegalArgumentException(
                        "Each row must have 9 characters: " + row);
            }

            for (char ch : row.toCharArray()) {

                // Only digits and . are allowed
                if (ch != '.' && (ch < '0' || ch > '9')) {
                    throw new IllegalArgumentException(
                            "Invalid character '" + ch + "' in row: " + row);
                }
            }
        }

        return fromStrings(rows.toArray(new String[0]));
    }

    // Save a board to a text file
    public static void toFile(SudokuBoard board, String path) throws IOException {

        List<String> lines = new ArrayList<>();

        for (int row = 0; row < 9; row++) {

            StringBuilder line = new StringBuilder();

            for (int col = 0; col < 9; col++) {
                line.append(board.get(row, col));
            }

            lines.add(line.toString());
        }

        Files.write(Path.of(path), lines);
    }
}
