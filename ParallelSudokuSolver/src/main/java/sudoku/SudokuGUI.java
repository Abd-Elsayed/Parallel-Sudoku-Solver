
package sudoku;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.File;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

// Bonus: Swing GUI.
public class SudokuGUI extends JFrame {

    // The 81 text fields of the board
    private final JTextField[][] cells = new JTextField[9][9];

    private final JLabel statusLabel = new JLabel("Load or generate a puzzle, then press Solve.");

    private final JComboBox<String> levelBox =
            new JComboBox<>(new String[]{"Easy", "Medium", "Hard"});

    private final JButton loadButton = new JButton("Load");
    private final JButton saveButton = new JButton("Save");
    private final JButton generateButton = new JButton("Generate");
    private final JButton sequentialButton = new JButton("Solve (Sequential)");
    private final JButton parallelButton = new JButton("Solve (Parallel)");
    private final JButton clearButton = new JButton("Clear");

    // Build the window
    public SudokuGUI() {

        super("Parallel Sudoku Solver");

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        add(createBoardPanel(), BorderLayout.CENTER);
        add(createButtonPanel(), BorderLayout.SOUTH);

        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(statusLabel, BorderLayout.NORTH);

        // Button actions
        loadButton.addActionListener(e -> loadPuzzle());
        saveButton.addActionListener(e -> savePuzzle());
        generateButton.addActionListener(e -> generatePuzzle());
        sequentialButton.addActionListener(e -> solve(new SequentialSudokuSolver(), "Sequential"));
        parallelButton.addActionListener(e -> solve(new ParallelSudokuSolver(2), "Parallel"));
        clearButton.addActionListener(e -> clearBoard());

        pack();
        setLocationRelativeTo(null);
    }

    // 9x9 grid of text fields
    private JPanel createBoardPanel() {

        JPanel panel = new JPanel(new GridLayout(9, 9));

        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));

        for (int row = 0; row < 9; row++) {

            for (int col = 0; col < 9; col++) {

                JTextField field = new JTextField();

                field.setHorizontalAlignment(SwingConstants.CENTER);
                field.setFont(new Font("SansSerif", Font.BOLD, 24));

                // Thick lines between the 3x3 boxes
                int top = (row % 3 == 0) ? 3 : 1;
                int left = (col % 3 == 0) ? 3 : 1;
                int bottom = (row == 8) ? 3 : 1;
                int right = (col == 8) ? 3 : 1;

                field.setBorder(BorderFactory.createMatteBorder(
                        top, left, bottom, right, Color.BLACK));

                field.setPreferredSize(new java.awt.Dimension(52, 52));

                cells[row][col] = field;
                panel.add(field);
            }
        }

        return panel;
    }

    // Row of buttons
    private JPanel createButtonPanel() {

        JPanel panel = new JPanel();

        panel.add(loadButton);
        panel.add(saveButton);
        panel.add(levelBox);
        panel.add(generateButton);
        panel.add(sequentialButton);
        panel.add(parallelButton);
        panel.add(clearButton);

        return panel;
    }

    // Read the board from the screen (null if the input is wrong)
    private SudokuBoard readBoard() {

        int[][] values = new int[9][9];

        for (int row = 0; row < 9; row++) {

            for (int col = 0; col < 9; col++) {

                String text = cells[row][col].getText().trim();

                if (text.isEmpty() || text.equals(".") || text.equals("0")) {
                    values[row][col] = 0;
                } else if (text.length() == 1 && text.charAt(0) >= '1' && text.charAt(0) <= '9') {
                    values[row][col] = text.charAt(0) - '0';
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Cell (" + (row + 1) + "," + (col + 1)
                            + ") must be empty or a digit from 1 to 9.",
                            "Invalid input", JOptionPane.ERROR_MESSAGE);
                    return null;
                }
            }
        }

        return new SudokuBoard(values);
    }

    // Show a board on the screen
    private void showBoard(SudokuBoard board) {

        for (int row = 0; row < 9; row++) {

            for (int col = 0; col < 9; col++) {

                int value = board.get(row, col);

                cells[row][col].setText(value == 0 ? "" : String.valueOf(value));
                cells[row][col].setForeground(Color.BLACK);
            }
        }
    }

    // Empty the board
    private void clearBoard() {

        showBoard(new SudokuBoard(new int[9][9]));

        statusLabel.setText("Board cleared.");
    }

    // Disable the buttons while a task is running
    private void setBusy(boolean busy) {

        loadButton.setEnabled(!busy);
        saveButton.setEnabled(!busy);
        generateButton.setEnabled(!busy);
        sequentialButton.setEnabled(!busy);
        parallelButton.setEnabled(!busy);
        clearButton.setEnabled(!busy);
    }

    // Load a puzzle from a file
    private void loadPuzzle() {

        JFileChooser chooser = new JFileChooser(new File("puzzles"));

        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        try {

            SudokuBoard board = SudokuIO.fromFile(chooser.getSelectedFile().getPath());

            showBoard(board);

            statusLabel.setText("Loaded: " + chooser.getSelectedFile().getName());

        } catch (IOException | IllegalArgumentException e) {

            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Could not load puzzle", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Save the board on the screen to a file
    private void savePuzzle() {

        SudokuBoard board = readBoard();

        if (board == null) {
            return;
        }

        JFileChooser chooser = new JFileChooser(new File("."));

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        try {

            SudokuIO.toFile(board, chooser.getSelectedFile().getPath());

            statusLabel.setText("Saved: " + chooser.getSelectedFile().getName());

        } catch (IOException e) {

            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Could not save", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Generate a random puzzle
    private void generatePuzzle() {

        // Blank cells for Easy / Medium / Hard
        int[] blanksPerLevel = {40, 48, 54};

        int blanks = blanksPerLevel[levelBox.getSelectedIndex()];

        setBusy(true);
        statusLabel.setText("Generating puzzle...");

        // Run in the background so the window does not freeze
        new SwingWorker<SudokuBoard, Void>() {

            @Override
            protected SudokuBoard doInBackground() {
                return new PuzzleGenerator().generate(blanks);
            }

            @Override
            protected void done() {

                try {
                    showBoard(get());
                    statusLabel.setText("New " + levelBox.getSelectedItem() + " puzzle generated.");
                } catch (Exception e) {
                    statusLabel.setText("Generation failed.");
                }

                setBusy(false);
            }

        }.execute();
    }

    // Solve the board on the screen with the chosen solver
    private void solve(SudokuSolver solver, String name) {

        SudokuBoard board = readBoard();

        if (board == null) {
            return;
        }

        // A repeated number breaks the Sudoku rules
        if (!board.isValidBoard()) {

            JOptionPane.showMessageDialog(this,
                    "This puzzle breaks the Sudoku rules (a number is repeated).",
                    "Invalid puzzle", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Remember the numbers given by the user
        SudokuBoard original = board.clone();

        setBusy(true);
        statusLabel.setText("Solving (" + name + ")...");

        // Solve in the background and measure the time
        new SwingWorker<Boolean, Void>() {

            private double timeMs;

            @Override
            protected Boolean doInBackground() {

                long start = System.nanoTime();

                boolean solved = solver.solve(board);

                timeMs = (System.nanoTime() - start) / 1_000_000.0;

                return solved;
            }

            @Override
            protected void done() {

                try {

                    if (get()) {

                        showBoard(board);

                        for (int row = 0; row < 9; row++) {
                            for (int col = 0; col < 9; col++) {
                                // Numbers found by the solver are shown in blue
                                if (original.get(row, col) == 0) {
                                    cells[row][col].setForeground(Color.BLUE);
                                }
                            }
                        }

                        statusLabel.setText(String.format("Solved (%s) in %.3f ms", name, timeMs));

                    } else {

                        statusLabel.setText("No solution exists for this puzzle.");
                    }

                } catch (Exception e) {

                    statusLabel.setText("Solving failed.");
                }

                setBusy(false);
            }

        }.execute();
    }

    // Start the program
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> new SudokuGUI().setVisible(true));
    }
}
