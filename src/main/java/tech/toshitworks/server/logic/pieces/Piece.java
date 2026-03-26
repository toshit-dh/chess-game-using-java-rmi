package tech.toshitworks.server.logic.pieces;

import tech.toshitworks.common.ChessPiece;
import tech.toshitworks.common.GameState;

import java.util.List;

public abstract class Piece {

    public abstract List<int[]> getLegalMoves(int row, int col, GameState state);

    protected boolean inBounds(int r, int c) {
        return r >= 0 && r < 8 && c >= 0 && c < 8;
    }

    protected boolean isEmpty(int r, int c, GameState state) {
        return state.board[r][c] == ChessPiece.EMPTY;
    }

    protected boolean isEnemy(int r, int c, ChessPiece myPiece, GameState state) {
        return !isEmpty(r, c, state) && myPiece.isOpponent(state.board[r][c]);
    }

    protected boolean isFriendly(int r, int c, ChessPiece myPiece, GameState state) {
        if (!inBounds(r, c)) return false;
        ChessPiece target = state.board[r][c];
        if (target == ChessPiece.EMPTY) return false;
        return myPiece.isWhite() == target.isWhite();
    }

    // Slide in a direction until blocked
    protected void addSlidingMoves(int row, int col, int dr, int dc,
                                    ChessPiece piece, GameState state,
                                    List<int[]> moves) {
        int r = row + dr;
        int c = col + dc;
        while (inBounds(r, c)) {
            if (isEmpty(r, c, state)) {
                moves.add(new int[]{r, c});
            } else if (isEnemy(r, c, piece, state)) {
                moves.add(new int[]{r, c});
                break;
            } else {
                break; // blocked by friendly
            }
            r += dr;
            c += dc;
        }
    }
}