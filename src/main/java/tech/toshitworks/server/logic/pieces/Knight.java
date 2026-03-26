package tech.toshitworks.server.logic.pieces;

import tech.toshitworks.common.ChessPiece;
import tech.toshitworks.common.GameState;

import java.util.ArrayList;
import java.util.List;

public class Knight extends Piece {

    private static final int[][] JUMPS = {
        {-2,-1},{-2,1},{-1,-2},{-1,2},
        { 1,-2},{ 1,2},{ 2,-1},{ 2,1}
    };

    @Override
    public List<int[]> getLegalMoves(int row, int col, GameState state) {
        List<int[]> moves = new ArrayList<>();
        ChessPiece piece = state.board[row][col];
        for (int[] j : JUMPS) {
            int r = row + j[0], c = col + j[1];
            if (inBounds(r, c) && !isFriendly(r, c, piece, state))
                moves.add(new int[]{r, c});
        }
        return moves;
    }
}
