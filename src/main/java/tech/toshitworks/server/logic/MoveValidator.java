package tech.toshitworks.server.logic;

import tech.toshitworks.common.ChessPiece;
import tech.toshitworks.common.GameState;
import tech.toshitworks.common.GameStatus;
import tech.toshitworks.common.Move;
import tech.toshitworks.server.logic.pieces.Piece;

import java.util.List;

public class MoveValidator {

    // Validate and apply move, returns updated state or null if invalid
    public static GameState applyMove(GameState state, Move move) {

        int fR = move.fromRow, fC = move.fromCol;
        int tR = move.toRow,   tC = move.toCol;

        ChessPiece piece = state.board[fR][fC];

        // Basic validations
        if (piece == ChessPiece.EMPTY)              return null;
        if (piece.isWhite() != state.whiteTurn)     return null;
        if (!isCorrectPlayer(state, move))          return null;

        // Get raw moves for this piece
        Piece logic = CheckDetector.getPieceLogic(piece);
        if (logic == null) return null;

        List<int[]> rawMoves = logic.getLegalMoves(fR, fC, state);
        int[] matched = findMatch(rawMoves, tR, tC);
        if (matched == null) return null;

        // Simulate move and ensure king not in check
        GameState next = state.deepCopy();
        int moveFlag = matched.length > 2 ? matched[2] : 0;

        applyMoveToState(next, fR, fC, tR, tC, piece, moveFlag, move);

        // After move, own king must not be in check
        if (CheckDetector.isInCheck(next, piece.isWhite())) return null;

        // Update castling rights
        updateCastlingRights(next, piece, fR, fC);

        // Toggle turn
        next.whiteTurn = !next.whiteTurn;

        // Update game status
        updateGameStatus(next);

        return next;
    }

    // ─── Private helpers ────────────────────────────────────────────────────

    private static boolean isCorrectPlayer(GameState state, Move move) {
        if (state.whiteTurn)
            return move.playerId.equals(state.whitePlayerId);
        else
            return move.playerId.equals(state.blackPlayerId);
    }

    private static int[] findMatch(List<int[]> moves, int toR, int toC) {
        for (int[] m : moves)
            if (m[0] == toR && m[1] == toC)
                return m;
        return null;
    }

    private static void applyMoveToState(GameState state,
                                          int fR, int fC, int tR, int tC,
                                          ChessPiece piece, int flag, Move move) {
        // Reset en passant
        state.enPassantRow = -1;
        state.enPassantCol = -1;

        switch (flag) {
            case 1 -> applyCastle(state, piece.isWhite(), true);   // kingside
            case 2 -> applyCastle(state, piece.isWhite(), false);  // queenside
            case 3 -> applyEnPassant(state, fR, fC, tR, tC, piece);
            default -> {
                // Normal move
                state.board[tR][tC]   = piece;
                state.board[fR][fC]   = ChessPiece.EMPTY;

                // Pawn double push — set en passant target
                if ((piece == ChessPiece.WHITE_PAWN || piece == ChessPiece.BLACK_PAWN)
                        && Math.abs(tR - fR) == 2) {
                    state.enPassantRow = (fR + tR) / 2;
                    state.enPassantCol = fC;
                }

                // Pawn promotion
                handlePromotion(state, tR, tC, piece, move);
            }
        }

        state.lastMoveInfo = piece + ": (" + fR + "," + fC + ") -> (" + tR + "," + tC + ")";
    }

    private static void applyCastle(GameState state, boolean white, boolean kingSide) {
        int row = white ? 7 : 0;
        if (kingSide) {
            state.board[row][6] = white ? ChessPiece.WHITE_KING : ChessPiece.BLACK_KING;
            state.board[row][5] = white ? ChessPiece.WHITE_ROOK : ChessPiece.BLACK_ROOK;
            state.board[row][4] = ChessPiece.EMPTY;
            state.board[row][7] = ChessPiece.EMPTY;
        } else {
            state.board[row][2] = white ? ChessPiece.WHITE_KING : ChessPiece.BLACK_KING;
            state.board[row][3] = white ? ChessPiece.WHITE_ROOK : ChessPiece.BLACK_ROOK;
            state.board[row][4] = ChessPiece.EMPTY;
            state.board[row][0] = ChessPiece.EMPTY;
        }
    }

    private static void applyEnPassant(GameState state,
                                        int fR, int fC, int tR, int tC,
                                        ChessPiece piece) {
        state.board[tR][tC]   = piece;
        state.board[fR][fC]   = ChessPiece.EMPTY;
        state.board[fR][tC]   = ChessPiece.EMPTY; // remove captured pawn
    }

    private static void handlePromotion(GameState state, int tR, int tC,
                                         ChessPiece piece, Move move) {
        boolean isWhite = piece.isWhite();
        int promoRow = isWhite ? 0 : 7;

        if ((piece == ChessPiece.WHITE_PAWN || piece == ChessPiece.BLACK_PAWN)
                && tR == promoRow) {
            // Default to Queen if no promotion piece specified
            if (move.promotionPiece != null)
                state.board[tR][tC] = move.promotionPiece;
            else
                state.board[tR][tC] = isWhite ? ChessPiece.WHITE_QUEEN : ChessPiece.BLACK_QUEEN;
        }
    }

    private static void updateCastlingRights(GameState state, ChessPiece piece,
                                              int fR, int fC) {
        // King moved
        if (piece == ChessPiece.WHITE_KING) {
            state.whiteKingSideCastle  = false;
            state.whiteQueenSideCastle = false;
        }
        if (piece == ChessPiece.BLACK_KING) {
            state.blackKingSideCastle  = false;
            state.blackQueenSideCastle = false;
        }
        // Rook moved
        if (piece == ChessPiece.WHITE_ROOK) {
            if (fR == 7 && fC == 7) state.whiteKingSideCastle  = false;
            if (fR == 7 && fC == 0) state.whiteQueenSideCastle = false;
        }
        if (piece == ChessPiece.BLACK_ROOK) {
            if (fR == 0 && fC == 7) state.blackKingSideCastle  = false;
            if (fR == 0 && fC == 0) state.blackQueenSideCastle = false;
        }
    }

    private static void updateGameStatus(GameState state) {
        boolean currentWhite = state.whiteTurn;

        boolean inCheck    = CheckDetector.isInCheck(state, currentWhite);
        boolean noMoves    = CheckDetector.hasNoLegalMoves(state, currentWhite);

        if (inCheck && noMoves)
            state.status = GameStatus.CHECKMATE;
        else if (!inCheck && noMoves)
            state.status = GameStatus.STALEMATE;
        else if (inCheck)
            state.status = GameStatus.CHECK;
        else
            state.status = GameStatus.IN_PROGRESS;
    }
}
