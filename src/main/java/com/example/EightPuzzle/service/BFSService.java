package com.example.EightPuzzle.service;

import com.example.EightPuzzle.model.PuzzleResponse;
import com.example.EightPuzzle.model.PuzzleState;
import com.example.EightPuzzle.util.BoardUtils;
import org.springframework.stereotype.Service;

import java.util.*;

// Service that solves the 8-puzzle using Breadth First Search (BFS)
@Service
public class BFSService {

    // Directions: Up, Down, Left, Right
    // Each direction has a row change and column change
    private static final String[] DIRECTION_NAMES = {"Up", "Down", "Left", "Right"};
    private static final int[] ROW_CHANGE = {-1, 1, 0, 0};
    private static final int[] COL_CHANGE = {0, 0, -1, 1};

    // Main solve method - uses BFS to find the shortest solution
    public PuzzleResponse solve(int[][] board) {
        // Create the initial state from the given board
        PuzzleState startState = new PuzzleState(board);

        // Check if the puzzle is already solved
        if (BoardUtils.isGoal(board)) {
            List<int[][]> solution = new ArrayList<>();
            solution.add(BoardUtils.copyBoard(board));
            return new PuzzleResponse(0, solution);
        }

        // BFS queue - holds states to explore
        Queue<PuzzleState> queue = new LinkedList<>();

        // Visited set - stores serialized board strings we have already seen
        HashSet<String> visited = new HashSet<>();

        // Add the starting state to the queue and mark it as visited
        queue.add(startState);
        visited.add(BoardUtils.serialize(board));

        // BFS loop - explore states level by level
        while (!queue.isEmpty()) {
            // Get the next state from the front of the queue
            PuzzleState current = queue.poll();

            // Generate all possible next states (Up, Down, Left, Right)
            List<PuzzleState> nextStates = generateNextStates(current);

            // Check each next state
            for (PuzzleState next : nextStates) {
                String serialized = BoardUtils.serialize(next.board);

                // Skip if we have already visited this board configuration
                if (visited.contains(serialized)) {
                    continue;
                }

                // Mark as visited
                visited.add(serialized);

                // Set the parent reference so we can trace back the path
                next.parent = current;

                // Check if this state is the goal
                if (BoardUtils.isGoal(next.board)) {
                    // Reconstruct the full path from goal back to start
                    return reconstructPath(next);
                }

                // Add this state to the queue for further exploration
                queue.add(next);
            }
        }

        // If the queue is empty and we didn't find the goal, no solution exists
        return new PuzzleResponse(-1, new ArrayList<>());
    }

    // Generate all valid next states by moving tiles into the blank space
    // Moves: Up, Down, Left, Right
    private List<PuzzleState> generateNextStates(PuzzleState state) {
        List<PuzzleState> nextStates = new ArrayList<>();

        // Try all 4 directions
        for (int i = 0; i < 4; i++) {
            // Calculate new position for the blank tile
            int newBlankRow = state.blankRow + ROW_CHANGE[i];
            int newBlankCol = state.blankCol + COL_CHANGE[i];

            // Check if the new position is within the board bounds
            if (newBlankRow >= 0 && newBlankRow < 3 && newBlankCol >= 0 && newBlankCol < 3) {
                // Create a new board with the swap
                int[][] newBoard = BoardUtils.swap(
                    state.board,
                    state.blankRow, state.blankCol,
                    newBlankRow, newBlankCol
                );

                // Create a new PuzzleState for this board
                PuzzleState newState = new PuzzleState(newBoard);
                newState.move = DIRECTION_NAMES[i];

                nextStates.add(newState);
            }
        }

        return nextStates;
    }

    // Reconstruct the solution path by following parent references from goal to start
    // Then reverse it so it goes from start to goal
    private PuzzleResponse reconstructPath(PuzzleState goalState) {
        List<int[][]> path = new ArrayList<>();

        // Follow parent references from goal back to start
        PuzzleState current = goalState;
        while (current != null) {
            // Add a copy of the board (not a reference)
            path.add(BoardUtils.copyBoard(current.board));
            current = current.parent;
        }

        // Reverse the path so it goes from start to goal
        Collections.reverse(path);

        // The number of moves is one less than the number of states in the path
        int moveCount = path.size() - 1;

        return new PuzzleResponse(moveCount, path);
    }
}
