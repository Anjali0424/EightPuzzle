package com.example.EightPuzzle.controller;

import com.example.EightPuzzle.model.PuzzleRequest;
import com.example.EightPuzzle.model.PuzzleResponse;
import com.example.EightPuzzle.service.BFSService;
import org.springframework.web.bind.annotation.*;

// REST controller that handles puzzle solve requests
@RestController
public class PuzzleController {

    private final BFSService bfsService;

    // Constructor injection of the BFS service
    public PuzzleController(BFSService bfsService) {
        this.bfsService = bfsService;
    }

    // POST /solve - accepts a puzzle board and returns the BFS solution
    @PostMapping("/solve")
    public PuzzleResponse solve(@RequestBody PuzzleRequest request) {
        // Pass the board to the BFS service and return the result
        return bfsService.solve(request.getBoard());
    }
}
