package tech.toshitworks.common;

import java.io.Serializable;

public class GameState implements Serializable {
    private static final long serialVersionUID = 1L;

    public ChessPiece[][] board;
    public boolean whiteTurn;
    public String gameId;
    public String whitePlayerId;
    public String blackPlayerId;
    public GameStatus status;
    public String lastMoveInfo;

    // En passant target square (-1 if none)
    public int enPassantRow = -1;
    public int enPassantCol = -1;

    // Castling rights
    public boolean whiteKingSideCastle  = true;
    public boolean whiteQueenSideCastle = true;
    public boolean blackKingSideCastle  = true;
    public boolean blackQueenSideCastle = true;

    public GameState() {
        board = new ChessPiece[8][8];
        whiteTurn = true;
        status = GameStatus.WAITING;
    }

    public GameState deepCopy() {
        GameState copy = new GameState();
        copy.whiteTurn        = this.whiteTurn;
        copy.gameId           = this.gameId;
        copy.whitePlayerId    = this.whitePlayerId;
        copy.blackPlayerId    = this.blackPlayerId;
        copy.status           = this.status;
        copy.lastMoveInfo     = this.lastMoveInfo;
        copy.enPassantRow     = this.enPassantRow;
        copy.enPassantCol     = this.enPassantCol;
        copy.whiteKingSideCastle  = this.whiteKingSideCastle;
        copy.whiteQueenSideCastle = this.whiteQueenSideCastle;
        copy.blackKingSideCastle  = this.blackKingSideCastle;
        copy.blackQueenSideCastle = this.blackQueenSideCastle;
        for (int r = 0; r < 8; r++)
            for (int c = 0; c < 8; c++)
                copy.board[r][c] = this.board[r][c];
        return copy;
    }
}