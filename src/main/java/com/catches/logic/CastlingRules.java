package com.catches.logic;

import com.catches.model.Board;
import com.catches.model.Piece;
import com.catches.model.PieceColor;
import com.catches.model.PieceType;

public class CastlingRules {

    public static boolean isLegalCastling(Board board, int fromRow, int fromCol, int toRow, int toCol) {
        Piece king = board.getPieceAt(fromRow, fromCol);
        if (king == null || king.type() != PieceType.KING) {
            return false;
        }

        boolean isOnStartSquare = fromRow == Board.getBackRow(king.color())
                && fromCol == Board.KING_START_COL;
        boolean isTwoSquaresSideways = toRow == fromRow && Math.abs(toCol - fromCol) == 2;
        if (!isOnStartSquare || !isTwoSquaresSideways) {
            return false;
        }

        boolean kingSide = toCol > fromCol;
        return hasCastlingRight(board, king.color(), kingSide)
                && areSquaresBetweenEmpty(board, fromRow, kingSide)
                && isKingSafeAlongPath(board, king.color(), fromRow, kingSide);
    }

    private static boolean hasCastlingRight(Board board, PieceColor color, boolean kingSide) {
        return kingSide ? board.canCastleKingSide(color) : board.canCastleQueenSide(color);
    }

    private static boolean areSquaresBetweenEmpty(Board board, int row, boolean kingSide) {
        int step = kingSide ? 1 : -1;
        int rookCol = kingSide ? Board.KINGSIDE_ROOK_COL : Board.QUEENSIDE_ROOK_COL;

        for (int col = Board.KING_START_COL + step; col != rookCol; col += step) {
            if (board.getPieceAt(row, col) != null) {
                return false;
            }
        }
        return true;
    }

    // The king may not castle out of check, through check, or into check.
    private static boolean isKingSafeAlongPath(Board board, PieceColor color, int row, boolean kingSide) {
        int step = kingSide ? 1 : -1;
        PieceColor enemy = color.opposite();

        for (int distance = 0; distance <= 2; distance++) {
            int col = Board.KING_START_COL + distance * step;
            if (CheckRules.isAttackedBy(board, row, col, enemy)) {
                return false;
            }
        }
        return true;
    }
}