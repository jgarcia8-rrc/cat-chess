package com.catches.logic;

import com.catches.model.Board;
import com.catches.model.GameStatus;
import com.catches.model.Piece;
import com.catches.model.PieceColor;
import com.catches.model.PieceType;

public class Game {

    private final Board board = new Board();
    private PieceColor currentTurn = PieceColor.WHITE;
    private GameStatus status = GameStatus.IN_PROGRESS;

    public Board getBoard() {
        return board;
    }

    public PieceColor getCurrentTurn() {
        return currentTurn;
    }

    public GameStatus getStatus() {
        return status;
    }

    public boolean isGameOver() {
        return status == GameStatus.CHECKMATE || status == GameStatus.STALEMATE;
    }

    public boolean isLegalMove(int fromRow, int fromCol, int toRow, int toCol) {
        if (isGameOver()) {
            return false;
        }

        Piece piece = board.getPieceAt(fromRow, fromCol);
        if (piece == null || piece.color() != currentTurn) {
            return false;
        }
        return CheckRules.isLegalMove(board, fromRow, fromCol, toRow, toCol)
                || CastlingRules.isLegalCastling(board, fromRow, fromCol, toRow, toCol);
    }

    public boolean isPromotionMove(int fromRow, int fromCol, int toRow) {
        Piece piece = board.getPieceAt(fromRow, fromCol);
        if (piece == null || piece.type() != PieceType.PAWN) {
            return false;
        }
        return toRow == Board.getBackRow(piece.color().opposite());
    }

    // promotionType is only used when the move is a promotion; otherwise pass null.
    public boolean makeMove(int fromRow, int fromCol, int toRow, int toCol, PieceType promotionType) {
        if (!isLegalMove(fromRow, fromCol, toRow, toCol)) {
            return false;
        }

        boolean isPromotion = isPromotionMove(fromRow, fromCol, toRow);
        board.movePiece(fromRow, fromCol, toRow, toCol);

        if (isPromotion) {
            PieceType chosenType = promotionType == null ? PieceType.QUEEN : promotionType;
            board.setPieceAt(toRow, toCol, new Piece(chosenType, currentTurn));
        }

        currentTurn = currentTurn.opposite();
        updateStatus();
        return true;
    }

    private void updateStatus() {
        boolean inCheck = CheckRules.isInCheck(board, currentTurn);
        boolean hasMove = CheckRules.hasAnyLegalMove(board, currentTurn);

        if (!hasMove) {
            status = inCheck ? GameStatus.CHECKMATE : GameStatus.STALEMATE;
        } else {
            status = inCheck ? GameStatus.CHECK : GameStatus.IN_PROGRESS;
        }
    }
}