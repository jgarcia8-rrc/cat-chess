package com.catches.logic;

import com.catches.model.Board;
import com.catches.model.GameStatus;
import com.catches.model.Piece;
import com.catches.model.PieceColor;
import com.catches.model.PieceType;

import java.util.HashMap;
import java.util.Map;

public class Game {

    private static final int FIFTY_MOVE_LIMIT_IN_HALF_MOVES = 100;
    private static final int REPETITIONS_FOR_DRAW = 3;

    private final Board board = new Board();
    private final Map<String, Integer> positionCounts = new HashMap<>();
    private PieceColor currentTurn = PieceColor.WHITE;
    private GameStatus status = GameStatus.IN_PROGRESS;
    private int halfMovesSinceCaptureOrPawnMove = 0;

    public Game() {
        recordCurrentPosition();
    }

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
        return status.isGameOver();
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

        Piece movingPiece = board.getPieceAt(fromRow, fromCol);
        boolean isCapture = board.getPieceAt(toRow, toCol) != null;
        boolean isPawnMove = movingPiece.type() == PieceType.PAWN;
        boolean isPromotion = isPromotionMove(fromRow, fromCol, toRow);

        board.movePiece(fromRow, fromCol, toRow, toCol);

        if (isPromotion) {
            PieceType chosenType = promotionType == null ? PieceType.QUEEN : promotionType;
            board.setPieceAt(toRow, toCol, new Piece(chosenType, currentTurn));
        }

        currentTurn = currentTurn.opposite();
        updateDrawCounters(isCapture || isPawnMove);
        updateStatus();
        return true;
    }

    private void updateDrawCounters(boolean moveCannotBeUndone) {
        if (moveCannotBeUndone) {
            halfMovesSinceCaptureOrPawnMove = 0;
            positionCounts.clear();
        } else {
            halfMovesSinceCaptureOrPawnMove++;
        }
        recordCurrentPosition();
    }

    private void recordCurrentPosition() {
        String key = board.getPositionKey(currentTurn);
        positionCounts.merge(key, 1, Integer::sum);
    }

    private boolean isThreefoldRepetition() {
        String key = board.getPositionKey(currentTurn);
        return positionCounts.getOrDefault(key, 0) >= REPETITIONS_FOR_DRAW;
    }

    private void updateStatus() {
        boolean inCheck = CheckRules.isInCheck(board, currentTurn);
        boolean hasMove = CheckRules.hasAnyLegalMove(board, currentTurn);

        if (!hasMove) {
            status = inCheck ? GameStatus.CHECKMATE : GameStatus.STALEMATE;
        } else if (DrawRules.isInsufficientMaterial(board)) {
            status = GameStatus.DRAW_INSUFFICIENT_MATERIAL;
        } else if (isThreefoldRepetition()) {
            status = GameStatus.DRAW_REPETITION;
        } else if (halfMovesSinceCaptureOrPawnMove >= FIFTY_MOVE_LIMIT_IN_HALF_MOVES) {
            status = GameStatus.DRAW_FIFTY_MOVE;
        } else {
            status = inCheck ? GameStatus.CHECK : GameStatus.IN_PROGRESS;
        }
    }
}