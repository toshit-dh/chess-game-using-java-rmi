package tech.toshitworks.common;

import tech.toshitworks.server.logic.CheckDetector;
import tech.toshitworks.server.logic.pieces.Piece;

import java.util.ArrayList;
import java.util.List;

public class LegalMoveHelper {

    // Get all legal moves for a piece at (row,col)
    // Filters out moves that leave own king in check
    public static List<int[]> getFilteredLegalMoves(GameState state,
                                                      int row, int col,
                                                      boolean isWhite) {
        List<int[]> result = new ArrayList<>();

        ChessPiece piece = state.board[row][col];
        if (piece == null || piece == ChessPiece.EMPTY) return result;

        Piece logic = CheckDetector.getPieceLogic(piece);
        if (logic == null) return result;

        List<int[]> raw = logic.getLegalMoves(row, col, state);

        for (int[] m : raw) {
            GameState sim = CheckDetector.simulateMove(state, row, col, m[0], m[1]);
            if (!CheckDetector.isInCheck(sim, isWhite))
                result.add(m);
        }

        return result;
    }

    // Find king position
    public static int[] findKing(GameState state, boolean white) {
        return CheckDetector.findKing(state, white);
    }
}