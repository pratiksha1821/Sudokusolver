import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class SudokuSolver extends JFrame {
    private JTextField[][] gridCells = new JTextField[9][9];
    private JButton solveButton, clearButton, createButton;
    private JPanel sudokuPanel, buttonPanel;
    private JLabel titleLabel;
    private boolean[][] isGiven = new boolean[9][9]; // Track fixed cells from puzzle

    public SudokuSolver() {
        setTitle("Sudoku Solver");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 650);
        setLocationRelativeTo(null);
        setResizable(false);

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        initComponents();
        layoutComponents();
    }

    private void initComponents() {
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                gridCells[row][col] = new JTextField(1);
                gridCells[row][col].setHorizontalAlignment(JTextField.CENTER);
                gridCells[row][col].setFont(new Font("Arial", Font.BOLD, 20));
                gridCells[row][col].setBackground(((row / 3 + col / 3) % 2 == 0) ? new Color(240, 240, 240) : Color.WHITE);
            }
        }

        solveButton = new JButton("Solve");
        solveButton.setBackground(new Color(76, 175, 80));
        solveButton.setForeground(Color.WHITE);
        solveButton.setFont(new Font("Arial", Font.BOLD, 14));
        solveButton.setFocusPainted(false);
        solveButton.setOpaque(true);
        solveButton.setBorderPainted(false);

        clearButton = new JButton("Clear");
        clearButton.setBackground(new Color(244, 67, 54));
        clearButton.setForeground(Color.WHITE);
        clearButton.setFont(new Font("Arial", Font.BOLD, 14));
        clearButton.setFocusPainted(false);
        clearButton.setOpaque(true);
        clearButton.setBorderPainted(false);

        createButton = new JButton("Create Puzzle");
        createButton.setBackground(new Color(33, 150, 243));
        createButton.setForeground(Color.BLACK);
        clearButton.setFont(new Font("Arial", Font.BOLD, 14));
        clearButton.setFocusPainted(false);
        clearButton.setOpaque(true);
        clearButton.setBorderPainted(false);
        

        titleLabel = new JLabel("SUDOKU SOLVER", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(33, 150, 243));

        solveButton.addActionListener(e -> solveSudoku());
        clearButton.addActionListener(e -> clearGrid());
        createButton.addActionListener(e -> createPuzzle());
    }

    private void layoutComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        sudokuPanel = new JPanel(new GridLayout(9, 9, 1, 1));
        sudokuPanel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));

        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                JPanel cellPanel = new JPanel(new BorderLayout());
                cellPanel.setBorder(BorderFactory.createMatteBorder(
                        row % 3 == 0 ? 2 : 1,
                        col % 3 == 0 ? 2 : 1,
                        1,
                        1,
                        Color.BLACK));
                cellPanel.add(gridCells[row][col]);
                sudokuPanel.add(cellPanel);
            }
        }

        mainPanel.add(sudokuPanel, BorderLayout.CENTER);

        buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.add(createButton);
        buttonPanel.add(solveButton);
        buttonPanel.add(clearButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        add(mainPanel);
    }

    private void solveSudoku() {
        int[][] board = new int[9][9];

        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                String text = gridCells[row][col].getText().trim();
                try {
                    if (!text.isEmpty()) {
                        int num = Integer.parseInt(text);
                        if (num < 1 || num > 9) {
                            JOptionPane.showMessageDialog(this, "Invalid number at (" + (row + 1) + ", " + (col + 1) + ")");
                            return;
                        }
                        board[row][col] = num;
                    } else {
                        board[row][col] = 0;
                    }
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(this, "Invalid input at (" + (row + 1) + ", " + (col + 1) + ")");
                    return;
                }
            }
        }

        if (!isValidBoard(board)) {
            JOptionPane.showMessageDialog(this, "Invalid board. Check for duplicates.");
            return;
        }

        if (solve(board)) {
            for (int row = 0; row < 9; row++) {
                for (int col = 0; col < 9; col++) {
                    gridCells[row][col].setText(String.valueOf(board[row][col]));
                    if (!isGiven[row][col]) {
                        gridCells[row][col].setForeground(Color.BLUE); // Highlight solved cells
                    }
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "No solution found!");
        }
    }

    private boolean solve(int[][] board) {
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                if (board[row][col] == 0) {
                    for (int num = 1; num <= 9; num++) {
                        if (isValid(board, row, col, num)) {
                            board[row][col] = num;
                            if (solve(board)) return true;
                            board[row][col] = 0;
                        }
                    }
                    return false;
                }
            }
        }
        return true;
    }

    private boolean isValid(int[][] board, int row, int col, int num) {
        for (int c = 0; c < 9; c++)
            if (board[row][c] == num) return false;
        for (int r = 0; r < 9; r++)
            if (board[r][col] == num) return false;

        int boxRow = row - row % 3;
        int boxCol = col - col % 3;
        for (int r = boxRow; r < boxRow + 3; r++)
            for (int c = boxCol; c < boxCol + 3; c++)
                if (board[r][c] == num) return false;

        return true;
    }

    private boolean isValidBoard(int[][] board) {
        for (int i = 0; i < 9; i++) {
            boolean[] rowCheck = new boolean[10], colCheck = new boolean[10];
            for (int j = 0; j < 9; j++) {
                int rowVal = board[i][j];
                int colVal = board[j][i];
                if (rowVal != 0 && rowCheck[rowVal]) return false;
                if (colVal != 0 && colCheck[colVal]) return false;
                rowCheck[rowVal] = true;
                colCheck[colVal] = true;
            }
        }

        for (int boxRow = 0; boxRow < 3; boxRow++) {
            for (int boxCol = 0; boxCol < 3; boxCol++) {
                boolean[] boxCheck = new boolean[10];
                for (int row = boxRow * 3; row < boxRow * 3 + 3; row++) {
                    for (int col = boxCol * 3; col < boxCol * 3 + 3; col++) {
                        int val = board[row][col];
                        if (val != 0 && boxCheck[val]) return false;
                        boxCheck[val] = true;
                    }
                }
            }
        }

        return true;
    }

    private void clearGrid() {
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                gridCells[row][col].setText("");
                gridCells[row][col].setForeground(Color.BLACK);
                isGiven[row][col] = false;
            }
        }
    }

    private void createPuzzle() {
    clearGrid();
    int[][] fullSolution = new int[9][9];
    solve(fullSolution); // Generate a full solved board

    // Shuffle a bit and remove cells
    Random rand = new Random();
    int cellsToRemove = 40 + rand.nextInt(15); // Random difficulty

    boolean[][] removed = new boolean[9][9];
    while (cellsToRemove > 0) {
        int r = rand.nextInt(9);
        int c = rand.nextInt(9);
        if (!removed[r][c]) {
            fullSolution[r][c] = 0;
            removed[r][c] = true;
            cellsToRemove--;
        }
    }

    for (int row = 0; row < 9; row++) {
        for (int col = 0; col < 9; col++) {
            int val = fullSolution[row][col];
            if (val != 0) {
                gridCells[row][col].setText(String.valueOf(val));
                gridCells[row][col].setForeground(Color.BLACK);
                isGiven[row][col] = true;
            } else {
                gridCells[row][col].setText("");
                gridCells[row][col].setForeground(Color.BLUE);
                isGiven[row][col] = false;
            }
        }
    }
}


    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SudokuSolver().setVisible(true));
    }
} 