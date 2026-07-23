package com.example.EightPuzzle.model;

// Holds the puzzle board sent by the frontend
public class PuzzleRequest {

    // The 3x3 board as a 2D array
    private int[][] board;

    public PuzzleRequest() {
    }

    public int[][] getBoard() {
        return board;
    }

    public void setBoard(int[][] board) {
        this.board = board;
    }
}
