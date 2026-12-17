package com.catches.model;

public enum GameStatus {
    IN_PROGRESS,
    CHECK,
    CHECKMATE,
    STALEMATE,
    DRAW_INSUFFICIENT_MATERIAL,
    DRAW_REPETITION,
    DRAW_FIFTY_MOVE;

    public boolean isGameOver() {
        return this != IN_PROGRESS && this != CHECK;
    }
}