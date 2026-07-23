package com.example.EightPuzzle.util;

// Utility class with helper methods for the puzzle board
public class BoardUtils {

    // The goal state of the puzzle: 1-8 in order, 0 at bottom-right
    private static final int[][] GOAL = {
        {1, 2, 3},
        {4, 5, 6},
        {7, 8, 0}
    };

    // Check if the current board matches the goal state
    public static boolean isGoal(int[][] board) {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (board[i][j] != GOAL[i][j]) {
                    return false;
                }
            }
        }
        return true;
    }

    // Convert a 3x3 board to a unique string for HashSet lookup
    // Format: "123456780" (row-major order)
    public static String serialize(int[][] board) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                sb.append(board[i][j]);
            }
        }
        return sb.toString();
    }

    // Create a deep copy of a 2D board array
    public static int[][] copyBoard(int[][] board) {
        int[][] copy = new int[3][3];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                copy[i][j] = board[i][j];
            }
        }
        return copy;
    }

    // Swap two cells in a board (used when generating next states)
    public static int[][] swap(int[][] board, int r1, int c1, int r2, int c2) {
        int[][] copy = copyBoard(board);
        int temp = copy[r1][c1];
        copy[r1][c1] = copy[r2][c2];
        copy[r2][c2] = temp;
        return copy;
    }
}
