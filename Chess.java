import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class Chess extends JFrame {
    private JButton[][] boardButtons = new JButton[8][8];
    private Piece[][] board = new Piece[8][8];
    private boolean playerTurn = true; // true for White (player), false for Black (computer)
    private int selectedRow = -1, selectedCol = -1;

    public Chess() {
        setTitle("Chess - Player (White) vs. Computer (Black)");
        setSize(950, 725);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(8, 8));
        initializeBoard();
        updateBoardUI();
        setVisible(true);
    }

    private class Piece {
        String type;
        boolean isWhite;

        public Piece(String type, boolean isWhite) {
            this.type = type;
            this.isWhite = isWhite;
        }

        public String getUnicode() {
            return switch (type) {
                case "K" -> isWhite ? "\u2654" : "\u265A"; // King
                case "Q" -> isWhite ? "\u2655" : "\u265B"; // Queen
                case "R" -> isWhite ? "\u2656" : "\u265C"; // Rook
                case "B" -> isWhite ? "\u2657" : "\u265D"; // Bishop
                case "N" -> isWhite ? "\u2658" : "\u265E"; // Knight
                case "P" -> isWhite ? "\u2659" : "\u265F"; // Pawn
                default -> "";
            };
        }
    }

    private void initializeBoard() {
        // Initialize Black pieces (row 0 and 1)
        board[0][0] = new Piece("R", false);
        board[0][1] = new Piece("N", false);
        board[0][2] = new Piece("B", false);
        board[0][3] = new Piece("Q", false);
        board[0][4] = new Piece("K", false);
        board[0][5] = new Piece("B", false);
        board[0][6] = new Piece("N", false);
        board[0][7] = new Piece("R", false);
        for (int i = 0; i < 8; i++) board[1][i] = new Piece("P", false);

        // Initialize White pieces (row 7 and 6)
        board[7][0] = new Piece("R", true);
        board[7][1] = new Piece("N", true);
        board[7][2] = new Piece("B", true);
        board[7][3] = new Piece("Q", true);
        board[7][4] = new Piece("K", true);
        board[7][5] = new Piece("B", true);
        board[7][6] = new Piece("N", true);
        board[7][7] = new Piece("R", true);
        for (int i = 0; i < 8; i++) board[6][i] = new Piece("P", true);

        // Create and add buttons to the frame
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                JButton btn = new JButton();
                btn.setFont(new Font("SansSerif", Font.PLAIN, 50));
                btn.setOpaque(true);
                btn.setBorderPainted(false);
                final int r = row, c = col;
                btn.addActionListener(e -> handleClick(r, c));
                boardButtons[row][col] = btn;
                add(btn);
            }
        }
    }

    private void updateBoardUI() {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                JButton btn = boardButtons[row][col];
                boolean isWhiteSquare = (row + col) % 2 == 0;
                // Set square color
                btn.setBackground(isWhiteSquare ? new Color(240, 217, 181) : new Color(181, 136, 99));

                // If a piece is selected, highlight valid moves
                if (selectedRow != -1 && selectedRow == row && selectedCol == col) {
                    btn.setBackground(Color.YELLOW);
                } else if (selectedRow != -1 && isValidMove(selectedRow, selectedCol, row, col, board[selectedRow][selectedCol].isWhite)) {
                    btn.setBackground(Color.GREEN); // Highlight valid move destinations
                }

                Piece p = board[row][col];
                btn.setText(p == null ? "" : p.getUnicode());

                // Set piece color (optional, as unicode characters are already black/white)
                if (p != null) {
                    btn.setForeground(p.isWhite ? Color.BLACK : Color.BLACK); // Keeps pieces black for better contrast on colored squares
                }
            }
        }
    }

    private void handleClick(int row, int col) {
        if (!playerTurn) return; // Ignore clicks if it's not the player's turn

        Piece clicked = board[row][col];

        if (selectedRow == -1) {
            // First click: Select a white piece
            if (clicked != null && clicked.isWhite) {
                selectedRow = row;
                selectedCol = col;
                updateBoardUI(); // Highlight selected piece and valid moves
            }
        } else {
            // Second click: Attempt to move the selected piece
            boolean isMoveValid = isValidMove(selectedRow, selectedCol, row, col, board[selectedRow][selectedCol].isWhite);

            if (isMoveValid) {
                // Execute move
                board[row][col] = board[selectedRow][selectedCol];
                board[selectedRow][selectedCol] = null;

                // Reset selection
                selectedRow = -1;
                selectedCol = -1;

                // End player's turn and start computer's turn
                playerTurn = false;
                updateBoardUI();
                SwingUtilities.invokeLater(this::computerMove);
            } else {
                // Invalid move or clicking a different white piece
                selectedRow = -1;
                selectedCol = -1;
                updateBoardUI(); // Reset UI state
            }
        }
    }

    // --- Core Chess Logic ---

    // The provided isValidMove was too basic. This one checks a move against ALL valid moves for a piece.
    private boolean isValidMove(int fromRow, int fromCol, int toRow, int toCol, boolean isWhite) {
        List<int[]> validMoves = getPieceValidMoves(fromRow, fromCol, isWhite);
        for (int[] move : validMoves) {
            if (move[0] == fromRow && move[1] == fromCol && move[2] == toRow && move[3] == toCol) {
                // NOTE: A proper chess engine would also check if the move leaves the king in check.
                return true;
            }
        }
        return false;
    }

    private List<int[]> generateAllMoves(boolean isWhite) {
        List<int[]> moves = new ArrayList<>();
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Piece p = board[r][c];
                if (p != null && p.isWhite == isWhite) {
                    moves.addAll(getPieceValidMoves(r, c, isWhite));
                }
            }
        }
        return moves;
    }

    // This is the CRUCIAL missing part: Chess-specific move validation
    private List<int[]> getPieceValidMoves(int r, int c, boolean isWhite) {
        List<int[]> moves = new ArrayList<>();
        Piece p = board[r][c];
        if (p == null) return moves;

        switch (p.type) {
            case "P":
                int direction = isWhite ? -1 : 1;
                int startRow = isWhite ? 6 : 1;

                // Single forward move
                if (r + direction >= 0 && r + direction < 8 && board[r + direction][c] == null) {
                    moves.add(new int[]{r, c, r + direction, c});
                    // Double forward move
                    if (r == startRow && board[r + 2 * direction][c] == null) {
                        moves.add(new int[]{r, c, r + 2 * direction, c});
                    }
                }

                // Captures
                for (int dc : new int[]{-1, 1}) {
                    int nc = c + dc;
                    int nr = r + direction;
                    if (nr >= 0 && nr < 8 && nc >= 0 && nc < 8) {
                        Piece target = board[nr][nc];
                        if (target != null && target.isWhite != isWhite) {
                            moves.add(new int[]{r, c, nr, nc});
                        }
                    }
                }
                break;
            case "R":
            case "B":
            case "Q":
                int[][] directions;
                if (p.type.equals("R")) directions = new int[][]{{0, 1}, {0, -1}, {1, 0}, {-1, 0}};
                else if (p.type.equals("B")) directions = new int[][]{{1, 1}, {1, -1}, {-1, 1}, {-1, -1}};
                else directions = new int[][]{{0, 1}, {0, -1}, {1, 0}, {-1, 0}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}};

                for (int[] dir : directions) {
                    for (int i = 1; i < 8; i++) {
                        int nr = r + dir[0] * i;
                        int nc = c + dir[1] * i;
                        if (nr >= 0 && nr < 8 && nc >= 0 && nc < 8) {
                            Piece target = board[nr][nc];
                            if (target == null) {
                                moves.add(new int[]{r, c, nr, nc});
                            } else {
                                if (target.isWhite != isWhite) {
                                    moves.add(new int[]{r, c, nr, nc}); // Capture
                                }
                                break; // Blocked by piece (friendly or enemy)
                            }
                        } else {
                            break; // Off board
                        }
                    }
                }
                break;
            case "N":
                int[][] knightMoves = new int[][]{{2, 1}, {2, -1}, {-2, 1}, {-2, -1}, {1, 2}, {1, -2}, {-1, 2}, {-1, -2}};
                for (int[] move : knightMoves) {
                    int nr = r + move[0];
                    int nc = c + move[1];
                    if (nr >= 0 && nr < 8 && nc >= 0 && nc < 8) {
                        Piece target = board[nr][nc];
                        if (target == null || target.isWhite != isWhite) {
                            moves.add(new int[]{r, c, nr, nc});
                        }
                    }
                }
                break;
            case "K":
                for (int dr = -1; dr <= 1; dr++) {
                    for (int dc = -1; dc <= 1; dc++) {
                        if (dr == 0 && dc == 0) continue;
                        int nr = r + dr;
                        int nc = c + dc;
                        if (nr >= 0 && nr < 8 && nc >= 0 && nc < 8) {
                            Piece target = board[nr][nc];
                            if (target == null || target.isWhite != isWhite) {
                                moves.add(new int[]{r, c, nr, nc});
                            }
                        }
                    }
                }
                // NOTE: Castling logic is omitted for simplicity in this basic example
                break;
        }
        // NOTE: En passant and check/checkmate logic are omitted for simplicity.
        return moves;
    }

    // --- Computer AI Logic (Minimax with Alpha-Beta) ---

    private void computerMove() {
        int[] bestMove = findBestMove();
        if (bestMove != null) {
            // bestMove format: {fromRow, fromCol, toRow, toCol}
            board[bestMove[2]][bestMove[3]] = board[bestMove[0]][bestMove[1]];
            board[bestMove[0]][bestMove[1]] = null;
        }
        playerTurn = true;
        updateBoardUI();
    }

    private int[] findBestMove() {
        // Computer is Black (false), Maximize its score (Positive scores favor Black)
        int bestValue = Integer.MIN_VALUE;
        int[] move = null;
        List<int[]> allMoves = generateAllMoves(false); // Generate all Black moves
        
        // Randomize the order to avoid predictable play for equal evaluations
        Collections.shuffle(allMoves); 
        
        for (int[] m : allMoves) {
            // Make the move
            Piece temp = board[m[2]][m[3]];
            board[m[2]][m[3]] = board[m[0]][m[1]];
            board[m[0]][m[1]] = null;

            // Evaluate the position after this move
            // Start MiniMax/AlphaBeta: Current player is White (Minimizing player)
            int moveValue = alphaBeta(1, Integer.MIN_VALUE, Integer.MAX_VALUE, false, 3); // depth 3

            // Undo the move
            board[m[0]][m[1]] = board[m[2]][m[3]];
            board[m[2]][m[3]] = temp;

            if (moveValue > bestValue) {
                bestValue = moveValue;
                move = m;
            }
        }
        return move;
    }

    private int alphaBeta(int depth, int alpha, int beta, boolean isMax, int maxDepth) {
        if (depth == maxDepth) return evaluateBoard();

        // Max player is Black (computer)
        if (isMax) {
            int best = Integer.MIN_VALUE;
            List<int[]> moves = generateAllMoves(false); // Black moves
            for (int[] m : moves) {
                // Make the move
                Piece temp = board[m[2]][m[3]];
                board[m[2]][m[3]] = board[m[0]][m[1]];
                board[m[0]][m[1]] = null;

                best = Math.max(best, alphaBeta(depth + 1, alpha, beta, false, maxDepth));

                // Undo the move
                board[m[0]][m[1]] = board[m[2]][m[3]];
                board[m[2]][m[3]] = temp;

                alpha = Math.max(alpha, best);
                if (beta <= alpha) break; // Beta cut-off
            }
            return best;
        } 
        // Min player is White (human)
        else {
            int best = Integer.MAX_VALUE;
            List<int[]> moves = generateAllMoves(true); // White moves
            for (int[] m : moves) {
                // Make the move
                Piece temp = board[m[2]][m[3]];
                board[m[2]][m[3]] = board[m[0]][m[1]];
                board[m[0]][m[1]] = null;

                best = Math.min(best, alphaBeta(depth + 1, alpha, beta, true, maxDepth));

                // Undo the move
                board[m[0]][m[1]] = board[m[2]][m[3]];
                board[m[2]][m[3]] = temp;

                beta = Math.min(beta, best);
                if (beta <= alpha) break; // Alpha cut-off
            }
            return best;
        }
    }

    private int evaluateBoard() {
        int score = 0;
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Piece p = board[r][c];
                if (p != null) {
                    int val = switch (p.type) {
                        case "K" -> 900;
                        case "Q" -> 90;
                        case "R" -> 50;
                        case "B" -> 30;
                        case "N" -> 30;
                        case "P" -> 10;
                        default -> 0;
                    };
                    // Black (computer) wants a positive score, White (player) wants a negative score
                    score += p.isWhite ? -val : val;
                }
            }
        }
        return score;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Chess::new);
    }
}