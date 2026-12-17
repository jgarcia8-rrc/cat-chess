package com.catches.ui;

import com.catches.logic.Game;
import com.catches.model.PieceColor;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

public class MainView extends BorderPane {

    private static final double WINDOW_PADDING = 20;
    private static final double TITLE_FONT_SIZE = 36;
    private static final double STATUS_FONT_SIZE = 18;

    private final Game game;
    private final Label statusLabel;

    public MainView() {
        game = new Game();
        statusLabel = new Label();
        updateStatus();

        setPadding(new Insets(WINDOW_PADDING));
        setTop(createTitleArea());
        setCenter(new BoardView(game, this::updateStatus));
        setRight(createControlsArea());
        setBottom(createStatusArea());
    }

    private void updateStatus() {
        statusLabel.setText(getStatusMessage());
    }

    private String getStatusMessage() {
        PieceColor turn = game.getCurrentTurn();
        return switch (game.getStatus()) {
            case IN_PROGRESS -> colorName(turn) + " to move";
            case CHECK -> colorName(turn) + " is in check";
            case CHECKMATE -> "Checkmate! " + colorName(turn.opposite()) + " wins";
            case STALEMATE -> "Stalemate - the game is a draw";
            case DRAW_INSUFFICIENT_MATERIAL -> "Draw - not enough pieces left to checkmate";
            case DRAW_REPETITION -> "Draw - the same position happened three times";
            case DRAW_FIFTY_MOVE -> "Draw - 50 moves without a capture or pawn move";
        };
    }

    private String colorName(PieceColor color) {
        return color == PieceColor.WHITE ? "White" : "Black";
    }

    private HBox createTitleArea() {
        Label titleLabel = new Label("Cat-Ches");
        titleLabel.setFont(Font.font(TITLE_FONT_SIZE));

        HBox titleArea = new HBox(titleLabel);
        titleArea.setAlignment(Pos.CENTER);
        titleArea.setPadding(new Insets(0, 0, WINDOW_PADDING, 0));
        return titleArea;
    }

    private VBox createControlsArea() {
        Button newGameButton = new Button("New Game");
        newGameButton.setOnAction(event ->
                statusLabel.setText("New Game clicked (not wired up yet)"));

        VBox controlsArea = new VBox(newGameButton);
        controlsArea.setAlignment(Pos.TOP_CENTER);
        controlsArea.setPadding(new Insets(0, 0, 0, WINDOW_PADDING));
        return controlsArea;
    }

    private HBox createStatusArea() {
        statusLabel.setFont(Font.font(STATUS_FONT_SIZE));

        HBox statusArea = new HBox(statusLabel);
        statusArea.setAlignment(Pos.CENTER);
        statusArea.setPadding(new Insets(WINDOW_PADDING, 0, 0, 0));
        return statusArea;
    }
}