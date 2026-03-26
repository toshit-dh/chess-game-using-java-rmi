package tech.toshitworks.server.logic;

import tech.toshitworks.common.ChessPiece;
import tech.toshitworks.common.GameState;

public class Board {

    public static GameState createInitialState(String gameId,
                                               String whiteId,
                                               String blackId) {
        GameState state = new GameState();
        state.gameId        = gameId;
        state.whitePlayerId = whiteId;
        state.blackPlayerId = blackId;
        state.whiteTurn     = true;

        ChessPiece[][] b = state.board;

        // Black back rank
        b[0][0] = ChessPiece.BLACK_ROOK;
        b[0][1] = ChessPiece.BLACK_KNIGHT;
        b[0][2] = ChessPiece.BLACK_BISHOP;
        b[0][3] = ChessPiece.BLACK_QUEEN;
        b[0][4] = ChessPiece.BLACK_KING;
        b[0][5] = ChessPiece.BLACK_BISHOP;
        b[0][6] = ChessPiece.BLACK_KNIGHT;
        b[0][7] = ChessPiece.BLACK_ROOK;

        // Black pawns
        for (int c = 0; c < 8; c++)
            b[1][c] = ChessPiece.BLACK_PAWN;

        // Empty rows
        for (int r = 2; r <= 5; r++)
            for (int c = 0; c < 8; c++)
                b[r][c] = ChessPiece.EMPTY;

        // White pawns
        for (int c = 0; c < 8; c++)
            b[6][c] = ChessPiece.WHITE_PAWN;

        // White back rank
        b[7][0] = ChessPiece.WHITE_ROOK;
        b[7][1] = ChessPiece.WHITE_KNIGHT;
        b[7][2] = ChessPiece.WHITE_BISHOP;
        b[7][3] = ChessPiece.WHITE_QUEEN;
        b[7][4] = ChessPiece.WHITE_KING;
        b[7][5] = ChessPiece.WHITE_BISHOP;
        b[7][6] = ChessPiece.WHITE_KNIGHT;
        b[7][7] = ChessPiece.WHITE_ROOK;

        return state;
    }
}