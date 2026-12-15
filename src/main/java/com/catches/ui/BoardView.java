package com.catches.ui;

import com.catches.logic.Game;
import com.catches.model.Board;
import com.catches.model.Piece;
import com.catches.model.PieceColor;
import com.catches.model.PieceType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

public class BoardView extends GridPane {

    private static final double SQUARE_SIZE = 70;
    private static final double PIECE_FONT_SIZE = 46;
    private static final double MOVE_DOT_RADIUS = 11;
    private static final Color MOVE_DOT_COLOR = Color.web("#707070", 0.65);
    private static final String LIGHT_SQUARE_COLOR = "#f0d9b5";
    private static final String DARK_SQUARE_COLOR = "#b58863";
    private static final String SELECTED_SQUARE_COLOR = "#f7ec74";
    private static final String CAPTURE_SQUARE_COLOR = "#e8a5a5";
    private static final int NO_SELECTION = -1;

    private final Game game;
    private final Board board;
    private final Runnable onGameChanged;
    private int selectedRow = NO_SELECTION;
    private int selectedCol = NO_SELECTION;

    public BoardView(Game game, Runnable onGameChanged) {
        this.game = game;
        this.board = game.getBoard();
        this.onGameChanged = onGameChanged;

        setMaxSize(USE_PREF_SIZE, USE_PREF_SIZE);
        setStyle("-fx-border-color: #5a3e2b; -fx-border-width: 3;");
        drawBoard();
    }

    private void drawBoard() {
        getChildren().clear();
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
        square.setStyle("-fx-background-color: " + getSquareColor(row, col) + ";");
        square.setOnMouseClicked(event -> handleSquareClick(row, col));

        Piece piece = board.getPieceAt(row, col);
        if (piece != null) {
            square.getChildren().add(createPieceSymbol(piece));
        } else if (isLegalMoveToEmptySquare(row, col)) {
            square.getChildren().add(new Circle(MOVE_DOT_RADIUS, MOVE_DOT_COLOR));
        }
        return square;
    }

    private String getSquareColor(int row, int col) {
        if (row == selectedRow && col == selectedCol) {
            return SELECTED_SQUARE_COLOR;
        }
        if (isLegalCapture(row, col)) {
            return CAPTURE_SQUARE_COLOR;
        }
        return isLightSquare(row, col) ? LIGHT_SQUARE_COLOR : DARK_SQUARE_COLOR;
    }

    private boolean isLightSquare(int row, int col) {
        return (row + col) % 2 == 0;
    }

    private boolean isLegalDestination(int row, int col) {
        return game.isLegalMove(selectedRow, selectedCol, row, col);
    }

    private boolean isLegalMoveToEmptySquare(int row, int col) {
        return hasSelection()
                && board.getPieceAt(row, col) == null
                && isLegalDestination(row, col);
    }

    private boolean isLegalCapture(int row, int col) {
        return hasSelection()
                && board.getPieceAt(row, col) != null
                && isLegalDestination(row, col);
    }

    private void handleSquareClick(int row, int col) {
        if (game.isGameOver()) {
            return;
        }

        Piece clickedPiece = board.getPieceAt(row, col);

        if (isCurrentPlayersPiece(clickedPiece)) {
            changeSelection(row, col);
        } else if (hasSelection() && isLegalDestination(row, col)) {
            playSelectedMoveTo(row, col);
        }
        // Otherwise the click is not useful: ignore it and keep the current selection.

        drawBoard();
    }

    private void playSelectedMoveTo(int row, int col) {
        PieceType promotion = null;
        if (game.isPromotionMove(selectedRow, selectedCol, row)) {
            promotion = askPromotionChoice();
        }

        game.makeMove(selectedRow, selectedCol, row, col, promotion);
        clearSelection();
        onGameChanged.run();
    }

    private PieceType askPromotionChoice() {
        ChoiceDialog<String> dialog =
                new ChoiceDialog<>("Queen", "Queen", "Rook", "Bishop", "Knight");
        dialog.setTitle("Pawn Promotion");
        dialog.setHeaderText("Your pawn reached the last row!");
        dialog.setContentText("Promote to:");
        dialog.initOwner(getScene().getWindow());

        String choice = dialog.showAndWait().orElse("Queen");
        return switch (choice) {
            case "Rook" -> PieceType.ROOK;
            case "Bishop" -> PieceType.BISHOP;
            case "Knight" -> PieceType.KNIGHT;
            default -> PieceType.QUEEN;
        };
    }

    private boolean isCurrentPlayersPiece(Piece piece) {
        return piece != null && piece.color() == game.getCurrentTurn();
    }

    private boolean hasSelection() {
        return selectedRow != NO_SELECTION;
    }

    private void changeSelection(int row, int col) {
        if (row == selectedRow && col == selectedCol) {
            clearSelection();
        } else {
            select(row, col);
        }
    }

    private void select(int row, int col) {
        selectedRow = row;
        selectedCol = col;
    }

    private void clearSelection() {
        selectedRow = NO_SELECTION;
        selectedCol = NO_SELECTION;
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