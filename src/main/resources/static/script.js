// Current state of the board (2D array)
// 0 represents the empty tile
let board = [
    [1, 2, 3],
    [4, 5, 6],
    [7, 8, 0]
];

// The solved state for comparison
const GOAL = [
    [1, 2, 3],
    [4, 5, 6],
    [7, 8, 0]
];

// Count of moves made by the player
let moveCount = 0;

// Row and column of the blank (empty) tile
let blankRow = 2;
let blankCol = 2;

// Is an animation currently playing (solver stepping through moves)?
let isAnimating = false;

// =====================================================
// Initialize the board when the page loads
// =====================================================
function init() {
    renderBoard();
}

// =====================================================
// Render the board to the HTML grid
// =====================================================
function renderBoard() {
    const boardEl = document.getElementById('board');
    boardEl.innerHTML = '';

    // Get positions of tiles adjacent to the blank
    const adjacentPositions = getAdjacentPositions();

    for (let i = 0; i < 3; i++) {
        for (let j = 0; j < 3; j++) {
            const tile = document.createElement('div');
            tile.classList.add('tile');

            if (board[i][j] === 0) {
                // Empty tile
                tile.classList.add('empty');
            } else {
                tile.textContent = board[i][j];

                // Check if this tile is adjacent to the blank
                const isAdjacent = adjacentPositions.some(
                    pos => pos[0] === i && pos[1] === j
                );
                if (isAdjacent) {
                    tile.classList.add('clickable');
                    // Click to move this tile into the blank space
                    tile.addEventListener('click', () => moveTile(i, j));
                }
            }

            boardEl.appendChild(tile);
        }
    }
}

// =====================================================
// Get positions of tiles adjacent to the blank tile
// Returns array of [row, col] pairs
// =====================================================
function getAdjacentPositions() {
    const positions = [];
    const directions = [[-1, 0], [1, 0], [0, -1], [0, 1]];

    for (const [dr, dc] of directions) {
        const newRow = blankRow + dr;
        const newCol = blankCol + dc;
        if (newRow >= 0 && newRow < 3 && newCol >= 0 && newCol < 3) {
            positions.push([newRow, newCol]);
        }
    }

    return positions;
}

// =====================================================
// Move a tile at the given position into the blank space
// =====================================================
function moveTile(row, col) {
    // Only allow moves when not animating the solver
    if (isAnimating) return;

    // Only allow moving tiles adjacent to the blank
    const isAdjacent =
        (Math.abs(row - blankRow) + Math.abs(col - blankCol)) === 1;
    if (!isAdjacent) return;

    // Swap the tile with the blank
    board[blankRow][blankCol] = board[row][col];
    board[row][col] = 0;

    // Update blank position
    blankRow = row;
    blankCol = col;

    // Increment move counter
    moveCount++;

    // Update the display
    updateMoveCount();
    renderBoard();
    checkSolved();
}

// =====================================================
// Update the move count display
// =====================================================
function updateMoveCount() {
    document.getElementById('moveCount').textContent = 'Moves: ' + moveCount;
}

// =====================================================
// Update the status message
// =====================================================
function setStatus(message) {
    document.getElementById('status').textContent = message;
}

// =====================================================
// Check if the puzzle is solved (matches goal state)
// =====================================================
function checkSolved() {
    for (let i = 0; i < 3; i++) {
        for (let j = 0; j < 3; j++) {
            if (board[i][j] !== GOAL[i][j]) {
                return false;
            }
        }
    }
    setStatus('Puzzle Solved!');
    return true;
}

// =====================================================
// Find the position of a value in the board
// =====================================================
function findPosition(value) {
    for (let i = 0; i < 3; i++) {
        for (let j = 0; j < 3; j++) {
            if (board[i][j] === value) {
                return [i, j];
            }
        }
    }
    return null;
}

// =====================================================
// Shuffle the board using random valid moves
// This guarantees the puzzle is solvable
// =====================================================
function shuffleBoard() {
    if (isAnimating) return;

    setStatus('');
    moveCount = 0;
    updateMoveCount();

    // Perform 200 random moves from the goal state to create a solvable puzzle
    // Start from goal and move backwards
    board = GOAL.map(row => [...row]);
    blankRow = 2;
    blankCol = 2;

    const directions = [[-1, 0], [1, 0], [0, -1], [0, 1]];
    let lastDir = -1;

    for (let i = 0; i < 200; i++) {
        // Pick a random direction (avoid undoing the last move)
        let dir;
        do {
            dir = Math.floor(Math.random() * 4);
        } while (dir === lastDir);

        // Reverse direction to undo: if we moved blank Up last time, now move blank Down
        const reverseDir = [1, 0, 3, 2][dir];
        lastDir = dir;

        const dr = directions[reverseDir][0];
        const dc = directions[reverseDir][1];
        const newRow = blankRow + dr;
        const newCol = blankCol + dc;

        if (newRow >= 0 && newRow < 3 && newCol >= 0 && newCol < 3) {
            // Swap tile into blank
            board[blankRow][blankCol] = board[newRow][newCol];
            board[newRow][newCol] = 0;
            blankRow = newRow;
            blankCol = newCol;
        }
    }

    renderBoard();
}

// =====================================================
// Reset the board to the goal (solved) state
// =====================================================
function resetBoard() {
    if (isAnimating) return;

    board = GOAL.map(row => [...row]);
    blankRow = 2;
    blankCol = 2;
    moveCount = 0;

    setStatus('');
    updateMoveCount();
    renderBoard();
}

// =====================================================
// Solve the puzzle using BFS via the backend API
// Sends the current board to /solve and gets back the solution
// Then animates the solution step by step
// =====================================================
async function solveBFS() {
    if (isAnimating) return;

    // Check if already solved
    if (checkSolved()) return;

    setStatus('Solving...');
    setButtonsDisabled(true);

    try {
        // Send the current board state to the backend
        const response = await fetch('/solve', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ board: board })
        });

        const data = await response.json();

        // Check if a solution was found
        if (!data.solution || data.solution.length === 0) {
            setStatus('No solution found!');
            setButtonsDisabled(false);
            return;
        }

        // Animate the solution step by step
        isAnimating = true;
        setStatus('Solution found! Playing...');

        for (let i = 1; i < data.solution.length; i++) {
            // Apply each board state from the solution
            board = data.solution[i].map(row => [...row]);

            // Find the blank position in the new board
            for (let r = 0; r < 3; r++) {
                for (let c = 0; c < 3; c++) {
                    if (board[r][c] === 0) {
                        blankRow = r;
                        blankCol = c;
                    }
                }
            }

            moveCount = i;
            updateMoveCount();
            renderBoard();

            // Wait 300ms between each step
            await sleep(300);
        }

        setStatus('Puzzle Solved!');
    } catch (error) {
        setStatus('Error connecting to server!');
        console.error('Error:', error);
    }

    isAnimating = false;
    setButtonsDisabled(false);
}

// =====================================================
// Helper: sleep for a given number of milliseconds
// =====================================================
function sleep(ms) {
    return new Promise(resolve => setTimeout(resolve, ms));
}

// =====================================================
// Enable or disable all buttons
// =====================================================
function setButtonsDisabled(disabled) {
    document.getElementById('shuffleBtn').disabled = disabled;
    document.getElementById('solveBtn').disabled = disabled;
    document.getElementById('resetBtn').disabled = disabled;
}

// Start the game when the page loads
init();
