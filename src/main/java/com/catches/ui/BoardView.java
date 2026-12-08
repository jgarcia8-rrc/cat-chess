package com.catches.ui;

import com.catches.model.Board;
import com.catches.model.Piece;
import com.catches.model.PieceColor;
import com.catches.model.PieceType;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

public class BoardView extends GridPane {

    private static final double SQUARE_SIZE = 70;
    private static final double PIECE_FONT_SIZE = 46;
    private static final String LIGHT_SQUARE_COLOR = "#f0d9b5";
    private static final String DARK_SQUARE_COLOR = "#b58863";

    private final Board board;

    public BoardView(Board board) {
        this.board = board;

        setMaxSize(USE_PREF_SIZE, USE_PREF_SIZE);
        setStyle("-fx-border-color: #5a3e2b; -fx-border-width: 3;");
        drawBoard();
    }

    private void drawBoard() {
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                add(createSquare(row, col), col, row);
            }
        }
    }

    private StackPane createSquare(int row, int col) {
        StackPane square = new StackPane();
        square.setMinSize(SQUARE_SIZE, SQUARE_SIZE);
        square.setPrefSize(SQUARE_SIZE, SQUARE_SIZE);
        square.setMaxSize(SQUARE_SIZE, SQUARE_SIZE);

        String color = isLightSquare(row, col) ? LIGHT_SQUARE_COLOR : DARK_SQUARE_COLOR;
        square.setStyle("-fx-background-color: " + color + ";");

        Piece piece = board.getPieceAt(row, col);
        if (piece != null) {
            square.getChildren().add(createPieceSymbol(piece));
        }
        return square;
    }

    private boolean isLightSquare(int row, int col) {
        return (row + col) % 2 == 0;
    }

    private Text createPieceSymbol(Piece piece) {
        Text symbol = new Text(getSymbol(piece.type()));
        symbol.setFont(Font.font(PIECE_FONT_SIZE));
        symbol.setStroke(Color.BLACK);

        if (piece.color() == PieceColor.WHITE) {
            symbol.setFill(Color.WHITE);
        } else {
            symbol.setFill(Color.BLACK);
        }
        return symbol;
    }

    private String getSymbol(PieceType type) {
        return switch (type) {
            case KING -> "\u265A";
            case QUEEN -> "\u265B";
            case ROOK -> "\u265C";
            case BISHOP -> "\u265D";
            case KNIGHT -> "\u265E";
            case PAWN -> "\u265F";
        };
    }
}