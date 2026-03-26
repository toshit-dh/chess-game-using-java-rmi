package tech.toshitworks.server.logic.pieces;

import tech.toshitworks.common.ChessPiece;
import tech.toshitworks.common.GameState;

import java.util.ArrayList;
import java.util.List;

public class Pawn extends Piece {

    @Override
    public List<int[]> getLegalMoves(int row, int col, GameState state) {
        List<int[]> moves = new ArrayList<>();
        ChessPiece piece = state.board[row][col];
        boolean isWhite = piece.isWhite();
        int dir = isWhite ? -1 : 1;      // white moves up (row-1), black moves down (row+1)
        int startRow = isWhite ? 6 : 1;

        // Single step forward
        if (inBounds(row + dir, col) && isEmpty(row + dir, col, state)) {
            moves.add(new int[]{row + dir, col});

            // Double step from starting position
            if (row == startRow && isEmpty(row + 2 * dir, col, state))
                moves.add(new int[]{row + 2 * dir, col});
        }

        // Diagonal captures
        for (int dc : new int[]{-1, 1}) {
            int r = row + dir, c = col + dc;
            if (inBounds(r, c)) {
                // Normal capture
                if (isEnemy(r, c, piece, state))
                    moves.add(new int[]{r, c});

                // En passant
                if (r == state.enPassantRow && c == state.enPassantCol)
                    moves.add(new int[]{r, c, 3}); // flag=3 means en passant
            }
        }

        return moves;
    }
}
