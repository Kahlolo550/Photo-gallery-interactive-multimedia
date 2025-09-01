package com.example.demo5;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.List;

public class HelloApplication extends Application {

    private static final double THUMB_W   = 150;
    private static final double THUMB_H   = 100;
    private static final double FULL_W    = 600;
    private static final double FULL_H    = 300;

    private final List<String> imageFiles = List.of(
            "i1.jpeg", "i2.jpeg", "i3.jpeg",
            "i4.jpeg", "i5.jpeg", "i6.jpeg"
    );

    private GridPane thumbnailGrid;
    private BorderPane fullViewPane;
    private ImageView  fullImageView;
    private Button     prevButton;
    private Button     nextButton;
    private Button     backButton;
    private int        currentIndex = -1;

    @Override
    public void start(Stage stage) {
        Label titleLabel = new Label("Image Gallery");
        titleLabel.setId("titleLabel");

        thumbnailGrid = createThumbnailGrid();
        fullViewPane  = createFullViewPane();
        fullViewPane.setVisible(false);

        VBox box = new VBox(20);
        box.setPadding(new Insets(20));
        box.setId("root");
        box.getChildren().addAll(titleLabel, thumbnailGrid);
        VBox.setMargin(fullViewPane, new Insets(10, 0, 0, 0));
        box.getChildren().add(fullViewPane);

        Scene scene = new Scene(box, FULL_W + 200, FULL_H + 200);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());

        stage.setScene(scene);
        stage.setTitle("Image Gallery");
        stage.show();
    }

    private GridPane createThumbnailGrid() {
        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(20);
        grid.setVgap(20);
        grid.setId("thumbnailGrid");

        int col = 0, row = 0;
        for (String file : imageFiles) {
            String url = getClass().getResource("/media/" + file).toExternalForm();
            ImageView thumb = new ImageView(new Image(url, THUMB_W, THUMB_H, false, false));
            thumb.setFitWidth(THUMB_W);
            thumb.setFitHeight(THUMB_H);
            thumb.getStyleClass().add("thumbnail");
            thumb.setOnMouseClicked(e -> showFullImage(file));
            grid.add(thumb, col, row);
            col = (col + 1) % 3;
            if (col == 0) row++;
        }
        return grid;
    }

    private BorderPane createFullViewPane() {
        fullImageView = new ImageView();
        fullImageView.setFitWidth(FULL_W);
        fullImageView.setFitHeight(FULL_H);
        fullImageView.setPreserveRatio(false);

        prevButton = makeNavButton("Previous");
        nextButton = makeNavButton("Next");
        backButton = makeNavButton("Back to Gallery");

        prevButton.setOnAction(e -> navigate(-1));
        nextButton.setOnAction(e -> navigate(1));
        backButton.setOnAction(e -> handleBack());

        HBox navBox = new HBox(10, prevButton, backButton, nextButton);
        navBox.setAlignment(Pos.CENTER);
        navBox.setPadding(new Insets(10));
        navBox.setId("navBox");

        StackPane centerPane = new StackPane(fullImageView);
        centerPane.setAlignment(Pos.CENTER);
        centerPane.setId("centerPane");

        BorderPane pane = new BorderPane(centerPane);
        pane.setBottom(navBox);
        pane.setId("fullViewPane");
        return pane;
    }

    private Button makeNavButton(String text) {
        Button btn = new Button(text);
        btn.getStyleClass().add("nav-button");
        return btn;
    }

    private void showFullImage(String filename) {
        currentIndex = imageFiles.indexOf(filename);
        String url = getClass().getResource("/media/" + filename).toExternalForm();
        fullImageView.setImage(new Image(url));
        prevButton.setDisable(currentIndex == 0);
        nextButton.setDisable(currentIndex == imageFiles.size() - 1);
        thumbnailGrid.setVisible(false);
        fullViewPane.setVisible(true);
    }

    private void navigate(int offset) {
        int idx = currentIndex + offset;
        if (idx >= 0 && idx < imageFiles.size()) {
            showFullImage(imageFiles.get(idx));
        }
    }

    private void handleBack() {
        fullViewPane.setVisible(false);
        thumbnailGrid.setVisible(true);
    }

    public static void main(String[] args) {
        launch();
    }
}
