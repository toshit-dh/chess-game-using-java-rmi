package tech.toshitworks.common;

import java.io.Serializable;

public class Move implements Serializable {
    private static final long serialVersionUID = 1L;

    public final int fromRow, fromCol, toRow, toCol;
    public final String playerId;
    public ChessPiece promotionPiece; // for pawn promotion

    public Move(int fromRow, int fromCol, int toRow, int toCol, String playerId) {
        this.fromRow = fromRow;
        this.fromCol = fromCol;
        this.toRow = toRow;
        this.toCol = toCol;
        this.playerId = playerId;
        this.promotionPiece = null;
    }

    @Override
    public String toString() {
        return String.format("Move[%d,%d -> %d,%d] by %s", fromRow, fromCol, toRow, toCol, playerId);
    }
}