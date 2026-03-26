package tech.toshitworks.client.gui;

import tech.toshitworks.common.*;
import tech.toshitworks.server.logic.CheckDetector;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class ChessBoardPanel extends JPanel {

    private final SquarePanel[][]  squares = new SquarePanel[8][8];
    private final ChessService     service;
    private final String           playerId;
    private final String           gameId;
    private final boolean          isWhite;

    private GameState   currentState;
    private int[]       selectedSquare = null;
    private List<int[]> legalMoveCache = new ArrayList<>();

    private StatusCallback statusCallback;

    public interface StatusCallback {
        void update(String message);
    }

    public ChessBoardPanel(ChessService service, String playerId,
                            String gameId, boolean isWhite,
                            StatusCallback statusCallback) {
        this.service        = service;
        this.playerId       = playerId;
        this.gameId         = gameId;
        this.isWhite        = isWhite;
        this.statusCallback = statusCallback;

        System.out.println("[Board] Created. isWhite=" + isWhite
                           + " playerId=" + playerId
                           + " gameId=" + gameId);

        setLayout(new GridLayout(8, 8));
        initSquares();
    }

    private void initSquares() {
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                int displayR = isWhite ? r : 7 - r;
                int displayC = isWhite ? c : 7 - c;
                SquarePanel sq = new SquarePanel(displayR, displayC);
                squares[r][c]  = sq;
                addClickListener(sq);
                add(sq);
            }
        }
    }

    private void addClickListener(SquarePanel sq) {
        sq.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleSquareClick(sq.getRow(), sq.getCol());
            }
        });
    }

    private void handleSquareClick(int row, int col) {
        if (currentState == null) return;

        boolean myTurn = currentState.whiteTurn == isWhite;

        System.out.println("[Board] Click (" + row + "," + col + ")"
                + " isWhite=" + isWhite
                + " whiteTurn=" + currentState.whiteTurn
                + " myTurn=" + myTurn);

        if (!myTurn) {
            statusCallback.update("⏳ Opponent's turn...");
            return;
        }

        if (currentState.status == GameStatus.CHECKMATE ||
            currentState.status == GameStatus.STALEMATE  ||
            currentState.status == GameStatus.RESIGNED) return;

        ChessPiece clicked = currentState.board[row][col];

        if (selectedSquare == null) {
            if (clicked == null || clicked == ChessPiece.EMPTY) return;

            // ✅ Check piece color matches player color
            if (clicked.isWhite() != isWhite) {
                System.out.println("[Board] Clicked enemy piece — ignoring");
                return;
            }

            selectedSquare = new int[]{row, col};
            highlightLegalMoves(row, col);

        } else {
            int selR = selectedSquare[0];
            int selC = selectedSquare[1];

            if (selR == row && selC == col) {
                clearHighlights();
                selectedSquare = null;
                return;
            }

            // Clicked another own piece — re-select
            if (clicked != null && clicked != ChessPiece.EMPTY
                    && clicked.isWhite() == isWhite) {
                clearHighlights();
                selectedSquare = new int[]{row, col};
                highlightLegalMoves(row, col);
                return;
            }

            attemptMove(selR, selC, row, col);
        }
    }

    private void attemptMove(int fromR, int fromC, int toR, int toC) {
        boolean isLegal = legalMoveCache.stream()
                .anyMatch(m -> m[0] == toR && m[1] == toC);

        if (!isLegal) {
            statusCallback.update("❌ Illegal move!");
            clearHighlights();
            selectedSquare = null;
            return;
        }

        ChessPiece piece  = currentState.board[fromR][fromC];
        Move move         = new Move(fromR, fromC, toR, toC, playerId);
        int  promoRow     = isWhite ? 0 : 7;

        if ((piece == ChessPiece.WHITE_PAWN || piece == ChessPiece.BLACK_PAWN)
                && toR == promoRow) {
            move.promotionPiece = askPromotion();
        }

        clearHighlights();
        selectedSquare = null;

        new Thread(() -> {
            try {
                service.makeMove(gameId, move);
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() ->
                    statusCallback.update("❌ Move failed: " + ex.getMessage()));
                ex.printStackTrace();
            }
        }).start();
    }

    private ChessPiece askPromotion() {
        String[] options = {"Queen", "Rook", "Bishop", "Knight"};
        int choice = JOptionPane.showOptionDialog(
                this, "Promote pawn to:", "Pawn Promotion",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                null, options, options[0]);
        return switch (choice) {
            case 1  -> isWhite ? ChessPiece.WHITE_ROOK   : ChessPiece.BLACK_ROOK;
            case 2  -> isWhite ? ChessPiece.WHITE_BISHOP : ChessPiece.BLACK_BISHOP;
            case 3  -> isWhite ? ChessPiece.WHITE_KNIGHT : ChessPiece.BLACK_KNIGHT;
            default -> isWhite ? ChessPiece.WHITE_QUEEN  : ChessPiece.BLACK_QUEEN;
        };
    }

    private void highlightLegalMoves(int row, int col) {
        clearHighlights();
        legalMoveCache.clear();

        ChessPiece piece = currentState.board[row][col];
        if (piece == null || piece == ChessPiece.EMPTY) return;

        tech.toshitworks.server.logic.pieces.Piece logic =
                CheckDetector.getPieceLogic(piece);
        if (logic == null) return;

        List<int[]> raw = logic.getLegalMoves(row, col, currentState);

        // ✅ KEY FIX — use piece's own color, not player's isWhite
        boolean pieceIsWhite = piece.isWhite();

        for (int[] m : raw) {
            GameState sim = CheckDetector
                    .simulateMove(currentState, row, col, m[0], m[1]);
            if (!CheckDetector.isInCheck(sim, pieceIsWhite))
                legalMoveCache.add(m);
        }

        System.out.println("[Board] Legal moves for (" + row + "," + col
                + "): " + legalMoveCache.size());

        setSquareSelected(row, col, true);
        for (int[] m : legalMoveCache)
            setSquareLegal(m[0], m[1], true);
        repaintBoard();
    }

    private void clearHighlights() {
        for (int r = 0; r < 8; r++)
            for (int c = 0; c < 8; c++) {
                squares[r][c].setSelected(false);
                squares[r][c].setLegalMove(false);
            }
        repaintBoard();
    }

    private void setSquareSelected(int row, int col, boolean v) {
        getSquareAt(row, col).setSelected(v);
    }

    private void setSquareLegal(int row, int col, boolean v) {
        getSquareAt(row, col).setLegalMove(v);
    }

    public void updateBoard(GameState state) {
        this.currentState = state;
        SwingUtilities.invokeLater(() -> {
            clearHighlights();
            for (int r = 0; r < 8; r++)
                for (int c = 0; c < 8; c++) {
                    SquarePanel sq = getSquareAt(r, c);
                    sq.setPiece(state.board[r][c]);
                    sq.setInCheck(false);
                    sq.setLastMove(false);
                }

            if (state.status == GameStatus.CHECK ||
                state.status == GameStatus.CHECKMATE) {
                int[] kingPos = CheckDetector
                        .findKing(state, state.whiteTurn);
                if (kingPos != null)
                    getSquareAt(kingPos[0], kingPos[1]).setInCheck(true);
            }

            repaintBoard();
            updateStatusBar(state);
        });
    }

    private void updateStatusBar(GameState state) {
        String msg = switch (state.status) {
            case IN_PROGRESS -> state.whiteTurn
                    ? (isWhite ? "♟ Your turn (White)" : "⏳ White's turn")
                    : (isWhite ? "⏳ Black's turn"     : "♟ Your turn (Black)");
            case CHECK       -> state.whiteTurn
                    ? (isWhite ? "⚠️ You are in CHECK!" : "⚫ Black is in CHECK!")
                    : (isWhite ? "⚪ White is in CHECK!" : "⚠️ You are in CHECK!");
            case CHECKMATE   -> "♚ CHECKMATE! "
                    + (state.whiteTurn ? "Black" : "White") + " wins!";
            case STALEMATE   -> "🤝 STALEMATE! Draw!";
            case RESIGNED    -> "🏳️ A player resigned.";
            case WAITING     -> "⏳ Waiting for opponent...";
        };
        statusCallback.update(msg);
    }

    private void repaintBoard() {
        for (int r = 0; r < 8; r++)
            for (int c = 0; c < 8; c++)
                squares[r][c].repaint();
    }

    private SquarePanel getSquareAt(int logicalRow, int logicalCol) {
        int displayR = isWhite ? logicalRow : 7 - logicalRow;
        int displayC = isWhite ? logicalCol : 7 - logicalCol;
        return squares[displayR][displayC];
    }
}
