package com.example.EightPuzzle.model;

import java.util.List;

// Response sent back to the frontend with the solution
public class PuzzleResponse {

    // Total number of moves in the solution
    private int moves;

    // List of board states from start to goal
    private List<int[][]> solution;

    public PuzzleResponse() {
    }

    public PuzzleResponse(int moves, List<int[][]> solution) {
        this.moves = moves;
        this.solution = solution;
    }

    public int getMoves() {
        return moves;
    }

    public void setMoves(int moves) {
        this.moves = moves;
    }

    public List<int[][]> getSolution() {
        return solution;
    }

    public void setSolution(List<int[][]> solution) {
        this.solution = solution;
    }
}
