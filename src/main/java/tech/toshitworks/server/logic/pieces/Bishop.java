package tech.toshitworks.server.logic.pieces;

import tech.toshitworks.common.ChessPiece;
import tech.toshitworks.common.GameState;

import java.util.ArrayList;
import java.util.List;

public class Bishop extends Piece {

    private static final int[][] DIRS = {{-1,-1},{-1,1},{1,-1},{1,1}};

    @Override
    public List<int[]> getLegalMoves(int row, int col, GameState state) {
        List<int[]> moves = new ArrayList<>();
        ChessPiece piece = state.board[row][col];
        for (int[] d : DIRS)
            addSlidingMoves(row, col, d[0], d[1], piece, state, moves);
        return moves;
    }
}