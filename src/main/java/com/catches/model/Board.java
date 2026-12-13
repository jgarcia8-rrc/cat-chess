package com.catches.model;

public class Board {

    public static final int SIZE = 8;

    private static final int BLACK_BACK_ROW = 0;
    private static final int BLACK_PAWN_ROW = 1;
    private static final int WHITE_PAWN_ROW = 6;
    private static final int WHITE_BACK_ROW = 7;

    private final Piece[][] squares = new Piece[SIZE][SIZE];

    public Board() {
        setUpStartingPosition();
    }

    private Board(Piece[][] source) {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                squares[row][col] = source[row][col];
            }
        }
    }

    public Board copy() {
        return new Board(squares);
    }

    public Piece getPieceAt(int row, int col) {
        return squares[row][col];
    }

    public void movePiece(int fromRow, int fromCol, int toRow, int toCol) {
        squares[toRow][toCol] = squares[fromRow][fromCol];
        squares[fromRow][fromCol] = null;
    }

    private void setUpStartingPosition() {
        PieceType[] backRankOrder = {
                PieceType.ROOK, PieceType.KNIGHT, PieceType.BISHOP, PieceType.QUEEN,
                PieceType.KING, PieceType.BISHOP, PieceType.KNIGHT, PieceType.ROOK
        };

        for (int col = 0; col < SIZE; col++) {
            squares[BLACK_BACK_ROW][col] = new Piece(backRankOrder[col], PieceColor.BLACK);
            squares[BLACK_PAWN_ROW][col] = new Piece(PieceType.PAWN, PieceColor.BLACK);
            squares[WHITE_PAWN_ROW][col] = new Piece(PieceType.PAWN, PieceColor.WHITE);
            squares[WHITE_BACK_ROW][col] = new Piece(backRankOrder[col], PieceColor.WHITE);
        }
    }
}