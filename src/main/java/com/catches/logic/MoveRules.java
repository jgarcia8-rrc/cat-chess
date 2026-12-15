package com.catches.logic;

import com.catches.model.Board;
import com.catches.model.Piece;
import com.catches.model.PieceColor;
import com.catches.model.PieceType;

public class MoveRules {

    private static final int WHITE_PAWN_START_ROW = 6;
    private static final int BLACK_PAWN_START_ROW = 1;
    private static final int WHITE_PAWN_DIRECTION = -1;
    private static final int BLACK_PAWN_DIRECTION = 1;

    public static boolean isValidMove(Board board, int fromRow, int fromCol, int toRow, int toCol) {
        Piece piece = board.getPieceAt(fromRow, fromCol);
        if (piece == null) {
            return false;
        }
        if (fromRow == toRow && fromCol == toCol) {
            return false;
        }

        Piece target = board.getPieceAt(toRow, toCol);
        if (target != null && target.color() == piece.color()) {
            return false;
        }

        return switch (piece.type()) {
            case PAWN -> isValidPawnMove(board, piece, fromRow, fromCol, toRow, toCol);
            case KNIGHT -> isValidKnightMove(fromRow, fromCol, toRow, toCol);
            case BISHOP -> isValidBishopMove(board, fromRow, fromCol, toRow, toCol);
            case ROOK -> isValidRookMove(board, fromRow, fromCol, toRow, toCol);
            case QUEEN -> isValidBishopMove(board, fromRow, fromCol, toRow, toCol)
                    || isValidRookMove(board, fromRow, fromCol, toRow, toCol);
            case KING -> isValidKingMove(fromRow, fromCol, toRow, toCol);
        };
    }

    private static boolean isValidPawnMove(Board board, Piece pawn,
                                           int fromRow, int fromCol, int toRow, int toCol) {
        boolean isWhite = pawn.color() == PieceColor.WHITE;
        int direction = isWhite ? WHITE_PAWN_DIRECTION : BLACK_PAWN_DIRECTION;
        int startRow = isWhite ? WHITE_PAWN_START_ROW : BLACK_PAWN_START_ROW;

        int rowChange = toRow - fromRow;
        int colChange = Math.abs(toCol - fromCol);
        Piece target = board.getPieceAt(toRow, toCol);

        if (colChange == 0) {
            return isValidPawnForwardMove(board, fromRow, fromCol, rowChange, direction, startRow, target);
        }
        if (colChange == 1 && rowChange == direction) {
            return target != null || isEnPassantCapture(board, pawn, fromRow, toRow, toCol);
        }
        return false;
    }

    private static boolean isValidPawnForwardMove(Board board, int fromRow, int fromCol,
                                                  int rowChange, int direction, int startRow,
                                                  Piece target) {
        if (target != null) {
            return false;
        }
        if (rowChange == direction) {
            return true;
        }
        boolean isDoubleStep = rowChange == 2 * direction && fromRow == startRow;
        boolean squareInBetweenIsEmpty = board.getPieceAt(fromRow + direction, fromCol) == null;
        return isDoubleStep && squareInBetweenIsEmpty;
    }

    private static boolean isEnPassantCapture(Board board, Piece pawn, int fromRow, int toRow, int toCol) {
        if (toRow != board.getEnPassantRow() || toCol != board.getEnPassantCol()) {
            return false;
        }
        Piece besideUs = board.getPieceAt(fromRow, toCol);
        return besideUs != null
                && besideUs.type() == PieceType.PAWN
                && besideUs.color() != pawn.color();
    }

    private static boolean isValidKnightMove(int fromRow, int fromCol, int toRow, int toCol) {
        int rowDiff = Math.abs(toRow - fromRow);
        int colDiff = Math.abs(toCol - fromCol);
        return (rowDiff == 1 && colDiff == 2) || (rowDiff == 2 && colDiff == 1);
    }

    private static boolean isValidBishopMove(Board board, int fromRow, int fromCol, int toRow, int toCol) {
        int rowDiff = Math.abs(toRow - fromRow);
        int colDiff = Math.abs(toCol - fromCol);
        return rowDiff == colDiff && isPathClear(board, fromRow, fromCol, toRow, toCol);
    }

    private static boolean isValidRookMove(Board board, int fromRow, int fromCol, int toRow, int toCol) {
        boolean isStraightLine = fromRow == toRow || fromCol == toCol;
        return isStraightLine && isPathClear(board, fromRow, fromCol, toRow, toCol);
    }

    private static boolean isValidKingMove(int fromRow, int fromCol, int toRow, int toCol) {
        int rowDiff = Math.abs(toRow - fromRow);
        int colDiff = Math.abs(toCol - fromCol);
        return rowDiff <= 1 && colDiff <= 1;
    }

    // Only call this for straight or diagonal lines, so the stepping below always reaches the target.
    private static boolean isPathClear(Board board, int fromRow, int fromCol, int toRow, int toCol) {
        int rowStep = Integer.compare(toRow, fromRow);
        int colStep = Integer.compare(toCol, fromCol);

        int row = fromRow + rowStep;
        int col = fromCol + colStep;
        while (row != toRow || col != toCol) {
            if (board.getPieceAt(row, col) != null) {
                return false;
            }
            row += rowStep;
            col += colStep;
        }
        return true;
    }
}