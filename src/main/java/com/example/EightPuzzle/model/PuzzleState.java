package com.example.EightPuzzle.model;

// Represents one state of the puzzle board during BFS exploration
public class PuzzleState {

    // The 3x3 board (0 = empty tile)
    public int[][] board;

    // Row and column of the blank (empty) tile
    public int blankRow;
    public int blankCol;

    // Reference to the parent state (used to reconstruct the solution path)
    public PuzzleState parent;

    // The direction move that led to this state (e.g., "Up", "Down")
    public String move;

    // Default constructor
    public PuzzleState() {
    }

    // Constructor that copies a board and finds the blank position
    public PuzzleState(int[][] board) {
        this.board = new int[3][3];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                this.board[i][j] = board[i][j];
                if (board[i][j] == 0) {
                    this.blankRow = i;
                    this.blankCol = j;
                }
            }
        }
    }

    // Deep copy constructor - creates an independent copy of another state
    public PuzzleState(PuzzleState other) {
        this.board = new int[3][3];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                this.board[i][j] = other.board[i][j];
            }
        }
        this.blankRow = other.blankRow;
        this.blankCol = other.blankCol;
        this.parent = other.parent;
        this.move = other.move;
    }
}
