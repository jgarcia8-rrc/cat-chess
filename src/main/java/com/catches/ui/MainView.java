package com.catches.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

public class MainView extends BorderPane {

    private static final double BOARD_AREA_SIZE = 560;
    private static final double WINDOW_PADDING = 20;
    private static final double TITLE_FONT_SIZE = 36;
    private static final double STATUS_FONT_SIZE = 18;

    private final Label statusLabel;

    public MainView() {
        statusLabel = new Label("White to move");

        setPadding(new Insets(WINDOW_PADDING));
        setTop(createTitleArea());
        setCenter(createBoardArea());
        setRight(createControlsArea());
        setBottom(createStatusArea());
    }

    private HBox createTitleArea() {
        Label titleLabel = new Label("Cat-Chess");
        titleLabel.setFont(Font.font(TITLE_FONT_SIZE));

        HBox titleArea = new HBox(titleLabel);
        titleArea.setAlignment(Pos.CENTER);
        titleArea.setPadding(new Insets(0, 0, WINDOW_PADDING, 0));
        return titleArea;
    }

    private StackPane createBoardArea() {
        Label placeholder = new Label("Chess board goes here");

        StackPane boardArea = new StackPane(placeholder);
        boardArea.setMinSize(BOARD_AREA_SIZE, BOARD_AREA_SIZE);
        boardArea.setPrefSize(BOARD_AREA_SIZE, BOARD_AREA_SIZE);
        boardArea.setMaxSize(BOARD_AREA_SIZE, BOARD_AREA_SIZE);
        boardArea.setStyle(
                "-fx-background-color: #e8d9b5;"
                + "-fx-border-color: #5a3e2b;"
                + "-fx-border-width: 3;");
        return boardArea;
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