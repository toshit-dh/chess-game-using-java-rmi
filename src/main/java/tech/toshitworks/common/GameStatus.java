package tech.toshitworks.common;

public enum GameStatus {
    WAITING,       // waiting for second player
    IN_PROGRESS,   // game is live
    CHECK,         // current player is in check
    CHECKMATE,     // game over - checkmate
    STALEMATE,     // game over - stalemate
    RESIGNED       // a player resigned
}