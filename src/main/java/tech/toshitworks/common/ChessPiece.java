package tech.toshitworks.common;

public enum ChessPiece {

    WHITE_PAWN, WHITE_ROOK, WHITE_KNIGHT, WHITE_BISHOP, WHITE_QUEEN, WHITE_KING,
    BLACK_PAWN, BLACK_ROOK, BLACK_KNIGHT, BLACK_BISHOP, BLACK_QUEEN, BLACK_KING,
    EMPTY;

    public boolean isWhite() {
        return name().startsWith("WHITE");
    }

    public boolean isBlack() {
        return name().startsWith("BLACK");
    }

    public boolean isEmpty() {
        return this == EMPTY;
    }

    public boolean isOpponent(ChessPiece other) {
        if (this.isEmpty() || other.isEmpty()) return false;
        return this.isWhite() != other.isWhite();
    }
}