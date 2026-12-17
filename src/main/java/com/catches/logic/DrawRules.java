package com.catches.logic;

import com.catches.model.Board;
import com.catches.model.Piece;
import com.catches.model.PieceType;

public class DrawRules {

    // True when neither side has enough pieces to ever deliver checkmate.
    public static boolean isInsufficientMaterial(Board board) {
        int knights = 0;
        int bishops = 0;
        boolean bishopOnLightSquare = false;
        boolean bishopOnDarkSquare = false;

        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                Piece piece = board.getPieceAt(row, col);
                if (piece == null || piece.type() == PieceType.KING) {
                    continue;
                }

                if (piece.type() == PieceType.KNIGHT) {
                    knights++;
                } else if (piece.type() == PieceType.BISHOP) {
                    bishops++;
                    if ((row + col) % 2 == 0) {
                        bishopOnLightSquare = true;
                    } else {
                        bishopOnDarkSquare = true;
                    }
                } else {
                    return false; // A pawn, rook or queen can always lead to mate.
                }
            }
        }

        int minorPieces = knights + bishops;
        if (minorPieces <= 1) {
            return true; // King vs king, or king + one knight/bishop vs king.
        }
        // Only bishops left, and all on the same square color: mate is impossible.
        return knights == 0 && !(bishopOnLightSquare && bishopOnDarkSquare);
    }
}