package tech.toshitworks.server.logic;

import tech.toshitworks.common.ChessPiece;
import tech.toshitworks.common.GameState;
import tech.toshitworks.server.logic.pieces.*;

import java.util.List;

public class CheckDetector {

    // Is the given color's king currently in check?
    public static boolean isInCheck(GameState state, boolean whiteKing) {
        int[] kingPos = findKing(state, whiteKing);
        if (kingPos == null) return false;
        return isSquareAttacked(state, kingPos[0], kingPos[1], !whiteKing);
    }

    // Is square (row,col) attacked by the given color?
    public static boolean isSquareAttacked(GameState state, int row, int col, boolean byWhite) {
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                ChessPiece piece = state.board[r][c];
                if (piece == ChessPiece.EMPTY) continue;
                if (piece.isWhite() != byWhite) continue;

                Piece p = getPieceLogic(piece);
                if (p == null) continue;

                List<int[]> moves = p.getLegalMoves(r, c, state);
                for (int[] m : moves) {
                    if (m[0] == row && m[1] == col)
                        return true;
                }
            }
        }
        return false;
    }

    // Find king position
    public static int[] findKing(GameState state, boolean white) {
        ChessPiece king = white ? ChessPiece.WHITE_KING : ChessPiece.BLACK_KING;
        for (int r = 0; r < 8; r++)
            for (int c = 0; c < 8; c++)
                if (state.board[r][c] == king)
                    return new int[]{r, c};
        return null;
    }

    // Has no legal moves?
    public static boolean hasNoLegalMoves(GameState state, boolean forWhite) {
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                ChessPiece piece = state.board[r][c];
                if (piece == ChessPiece.EMPTY) continue;
                if (piece.isWhite() != forWhite) continue;

                Piece p = getPieceLogic(piece);
                if (p == null) continue;

                List<int[]> moves = p.getLegalMoves(r, c, state);
                for (int[] m : moves) {
                    // Simulate move and check if still in check
                    GameState sim = simulateMove(state, r, c, m[0], m[1]);
                    if (!isInCheck(sim, forWhite))
                        return false;
                }
            }
        }
        return true;
    }

    // Simulate a move and return resulting state (for check validation)
    public static GameState simulateMove(GameState state, int fromR, int fromC,
                                          int toR, int toC) {
        GameState sim = state.deepCopy();
        sim.board[toR][toC]     = sim.board[fromR][fromC];
        sim.board[fromR][fromC] = ChessPiece.EMPTY;
        return sim;
    }

    // Map ChessPiece enum to Piece logic class
    public static Piece getPieceLogic(ChessPiece piece) {
        return switch (piece) {
            case WHITE_KING,   BLACK_KING   -> new King();
            case WHITE_QUEEN,  BLACK_QUEEN  -> new Queen();
            case WHITE_ROOK,   BLACK_ROOK   -> new Rook();
            case WHITE_BISHOP, BLACK_BISHOP -> new Bishop();
            case WHITE_KNIGHT, BLACK_KNIGHT -> new Knight();
            case WHITE_PAWN,   BLACK_PAWN   -> new Pawn();
            default -> null;
        };
    }
}