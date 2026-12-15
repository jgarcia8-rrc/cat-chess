package com.catches.logic;

import com.catches.model.Board;
import com.catches.model.Piece;
import com.catches.model.PieceColor;
import com.catches.model.PieceType;

public class CheckRules {

    public static boolean isInCheck(Board board, PieceColor color) {
        int[] kingSquare = findKing(board, color);
        if (kingSquare == null) {
            return false; // Can't happen in a real game; keeps the code safe.
        }
        return isAttackedBy(board, kingSquare[0], kingSquare[1], color.opposite());
    }

    public static boolean isLegalMove(Board board, int fromRow, int fromCol, int toRow, int toCol) {
        if (!MoveRules.isValidMove(board, fromRow, fromCol, toRow, toCol)) {
            return false;
        }

        PieceColor mover = board.getPieceAt(fromRow, fromCol).color();
        Board boardAfterMove = board.copy();
        boardAfterMove.movePiece(fromRow, fromCol, toRow, toCol);
        return !isInCheck(boardAfterMove, mover);
    }

    public static boolean hasAnyLegalMove(Board board, PieceColor color) {
        for (int fromRow = 0; fromRow < Board.SIZE; fromRow++) {
            for (int fromCol = 0; fromCol < Board.SIZE; fromCol++) {
                if (hasLegalMoveFrom(board, color, fromRow, fromCol)) {
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean isAttackedBy(Board board, int targetRow, int targetCol, PieceColor attacker) {
        Board testBoard = withDefenderOn(board, targetRow, targetCol, attacker);

        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                Piece piece = testBoard.getPieceAt(row, col);
                if (piece != null && piece.color() == attacker
                        && MoveRules.isValidMove(testBoard, row, col, targetRow, targetCol)) {
                    return true;
                }
            }
        }
        return false;
    }

    // Pawns only "capture" diagonally when something is there. To ask whether a pawn
    // attacks an EMPTY square, we pretend an enemy piece is standing on it.
    private static Board withDefenderOn(Board board, int row, int col, PieceColor attacker) {
        if (board.getPieceAt(row, col) != null) {
            return board;
        }
        Board copy = board.copy();
        copy.setPieceAt(row, col, new Piece(PieceType.PAWN, attacker.opposite()));
        return copy;
    }

    private static boolean hasLegalMoveFrom(Board board, PieceColor color, int fromRow, int fromCol) {
        Piece piece = board.getPieceAt(fromRow, fromCol);
        if (piece == null || piece.color() != color) {
            return false;
        }

        for (int toRow = 0; toRow < Board.SIZE; toRow++) {
            for (int toCol = 0; toCol < Board.SIZE; toCol++) {
                if (isLegalMove(board, fromRow, fromCol, toRow, toCol)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static int[] findKing(Board board, PieceColor color) {
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                Piece piece = board.getPieceAt(row, col);
                if (piece != null && piece.type() == PieceType.KING && piece.color() == color) {
                    return new int[]{row, col};
                }
            }
        }
        return null;
    }
}