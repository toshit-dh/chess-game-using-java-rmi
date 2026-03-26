package tech.toshitworks.server.logic.pieces;

import tech.toshitworks.common.ChessPiece;
import tech.toshitworks.common.GameState;
import java.util.ArrayList;
import java.util.List;

public class King extends Piece {

    private static final int[][] DIRS = {
        {-1,-1},{-1,0},{-1,1},
        { 0,-1},       { 0,1},
        { 1,-1},{ 1,0},{ 1,1}
    };

    @Override
    public List<int[]> getLegalMoves(int row, int col, GameState state) {
        List<int[]> moves = new ArrayList<>();
        ChessPiece piece = state.board[row][col];

        for (int[] d : DIRS) {
            int r = row + d[0], c = col + d[1];
            if (inBounds(r, c) && !isFriendly(r, c, piece, state))
                moves.add(new int[]{r, c});
        }

        // Castling
        if (piece.isWhite() && row == 7 && col == 4) {
            // King-side
            if (state.whiteKingSideCastle
                    && isEmpty(7, 5, state)
                    && isEmpty(7, 6, state)
                    && state.board[7][7] == ChessPiece.WHITE_ROOK)
                moves.add(new int[]{7, 6, 1}); // flag=1 means castling

            // Queen-side
            if (state.whiteQueenSideCastle
                    && isEmpty(7, 3, state)
                    && isEmpty(7, 2, state)
                    && isEmpty(7, 1, state)
                    && state.board[7][0] == ChessPiece.WHITE_ROOK)
                moves.add(new int[]{7, 2, 2});
        }

        if (piece.isBlack() && row == 0 && col == 4) {
            // King-side
            if (state.blackKingSideCastle
                    && isEmpty(0, 5, state)
                    && isEmpty(0, 6, state)
                    && state.board[0][7] == ChessPiece.BLACK_ROOK)
                moves.add(new int[]{0, 6, 1});

            // Queen-side
            if (state.blackQueenSideCastle
                    && isEmpty(0, 3, state)
                    && isEmpty(0, 2, state)
                    && isEmpty(0, 1, state)
                    && state.board[0][0] == ChessPiece.BLACK_ROOK)
                moves.add(new int[]{0, 2, 2});
        }

        return moves;
    }
}