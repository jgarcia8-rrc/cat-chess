package com.catches.model;

public class Board {

    public static final int SIZE = 8;
    public static final int KING_START_COL = 4;
    public static final int QUEENSIDE_ROOK_COL = 0;
    public static final int KINGSIDE_ROOK_COL = 7;

    private static final int NO_EN_PASSANT = -1;
    private static final int BLACK_BACK_ROW = 0;
    private static final int BLACK_PAWN_ROW = 1;
    private static final int WHITE_PAWN_ROW = 6;
    private static final int WHITE_BACK_ROW = 7;

    private final Piece[][] squares = new Piece[SIZE][SIZE];

    private boolean whiteCanCastleKingSide = true;
    private boolean whiteCanCastleQueenSide = true;
    private boolean blackCanCastleKingSide = true;
    private boolean blackCanCastleQueenSide = true;

    // The square a pawn just skipped over with a two-square step (or -1 if none).
    private int enPassantRow = NO_EN_PASSANT;
    private int enPassantCol = NO_EN_PASSANT;

    public Board() {
        setUpStartingPosition();
    }

    private Board(Board other) {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                squares[row][col] = other.squares[row][col];
            }
        }
        whiteCanCastleKingSide = other.whiteCanCastleKingSide;
        whiteCanCastleQueenSide = other.whiteCanCastleQueenSide;
        blackCanCastleKingSide = other.blackCanCastleKingSide;
        blackCanCastleQueenSide = other.blackCanCastleQueenSide;
        enPassantRow = other.enPassantRow;
        enPassantCol = other.enPassantCol;
    }

    public Board copy() {
        return new Board(this);
    }

    public static int getBackRow(PieceColor color) {
        return color == PieceColor.WHITE ? WHITE_BACK_ROW : BLACK_BACK_ROW;
    }

    public Piece getPieceAt(int row, int col) {
        return squares[row][col];
    }

    public void setPieceAt(int row, int col, Piece piece) {
        squares[row][col] = piece;
    }

    public boolean canCastleKingSide(PieceColor color) {
        return color == PieceColor.WHITE ? whiteCanCastleKingSide : blackCanCastleKingSide;
    }

    public boolean canCastleQueenSide(PieceColor color) {
        return color == PieceColor.WHITE ? whiteCanCastleQueenSide : blackCanCastleQueenSide;
    }

    public int getEnPassantRow() {
        return enPassantRow;
    }

    public int getEnPassantCol() {
        return enPassantCol;
    }

    // A text "fingerprint" of the position. Two positions with the same key count as
    // the same position for the repetition rule.
    public String getPositionKey(PieceColor turnToMove) {
        StringBuilder key = new StringBuilder();

        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                key.append(getPieceLetter(squares[row][col]));
            }
        }

        key.append(turnToMove == PieceColor.WHITE ? 'w' : 'b');
        key.append(whiteCanCastleKingSide ? 'K' : '-');
        key.append(whiteCanCastleQueenSide ? 'Q' : '-');
        key.append(blackCanCastleKingSide ? 'k' : '-');
        key.append(blackCanCastleQueenSide ? 'q' : '-');
        key.append(enPassantRow).append(enPassantCol);
        return key.toString();
    }

    private char getPieceLetter(Piece piece) {
        if (piece == null) {
            return '.';
        }

        char letter = switch (piece.type()) {
            case PAWN -> 'P';
            case KNIGHT -> 'N';
            case BISHOP -> 'B';
            case ROOK -> 'R';
            case QUEEN -> 'Q';
            case KING -> 'K';
        };
        return piece.color() == PieceColor.WHITE ? letter : Character.toLowerCase(letter);
    }

    public void movePiece(int fromRow, int fromCol, int toRow, int toCol) {
        Piece piece = squares[fromRow][fromCol];

        if (isEnPassantCapture(piece, fromCol, toRow, toCol)) {
            squares[fromRow][toCol] = null; // remove the captured pawn beside us
        }
        if (isCastlingMove(piece, fromCol, toCol)) {
            moveRookForCastling(fromRow, fromCol, toCol);
        }

        squares[toRow][toCol] = piece;
        squares[fromRow][fromCol] = null;

        updateCastlingRights(piece, fromRow, fromCol, toRow, toCol);
        updateEnPassantTarget(piece, fromRow, fromCol, toRow);
    }

    private boolean isEnPassantCapture(Piece piece, int fromCol, int toRow, int toCol) {
        return piece.type() == PieceType.PAWN
                && fromCol != toCol
                && squares[toRow][toCol] == null;
    }

    private boolean isCastlingMove(Piece piece, int fromCol, int toCol) {
        return piece.type() == PieceType.KING && Math.abs(toCol - fromCol) == 2;
    }

    private void moveRookForCastling(int row, int kingFromCol, int kingToCol) {
        boolean kingSide = kingToCol > kingFromCol;
        int rookFromCol = kingSide ? KINGSIDE_ROOK_COL : QUEENSIDE_ROOK_COL;
        int rookToCol = kingSide ? kingToCol - 1 : kingToCol + 1;

        squares[row][rookToCol] = squares[row][rookFromCol];
        squares[row][rookFromCol] = null;
    }

    private void updateCastlingRights(Piece piece, int fromRow, int fromCol, int toRow, int toCol) {
        if (piece.type() == PieceType.KING) {
            clearBothCastlingRights(piece.color());
        }
        // A rook leaving its corner, or being captured on it, ends castling on that side.
        clearCastlingRightForCorner(fromRow, fromCol);
        clearCastlingRightForCorner(toRow, toCol);
    }

    private void clearBothCastlingRights(PieceColor color) {
        if (color == PieceColor.WHITE) {
            whiteCanCastleKingSide = false;
            whiteCanCastleQueenSide = false;
        } else {
            blackCanCastleKingSide = false;
            blackCanCastleQueenSide = false;
        }
    }

    private void clearCastlingRightForCorner(int row, int col) {
        if (row == WHITE_BACK_ROW && col == KINGSIDE_ROOK_COL) {
            whiteCanCastleKingSide = false;
        } else if (row == WHITE_BACK_ROW && col == QUEENSIDE_ROOK_COL) {
            whiteCanCastleQueenSide = false;
        } else if (row == BLACK_BACK_ROW && col == KINGSIDE_ROOK_COL) {
            blackCanCastleKingSide = false;
        } else if (row == BLACK_BACK_ROW && col == QUEENSIDE_ROOK_COL) {
            blackCanCastleQueenSide = false;
        }
    }

    private void updateEnPassantTarget(Piece piece, int fromRow, int fromCol, int toRow) {
        enPassantRow = NO_EN_PASSANT;
        enPassantCol = NO_EN_PASSANT;

        if (piece.type() == PieceType.PAWN && Math.abs(toRow - fromRow) == 2) {
            enPassantRow = (fromRow + toRow) / 2;
            enPassantCol = fromCol;
        }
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