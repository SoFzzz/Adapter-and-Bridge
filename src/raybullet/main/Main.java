package raybullet.main;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import raybullet.abstraction.MediaPlayer;
import raybullet.abstraction.StandardPlayer;
import raybullet.adapter.JavaFXAdapter;
import raybullet.implementation.IMediaEngine;
import raybullet.model.MediaFile;

import java.io.File;

public class Main extends Application {

    private MediaPlayer currentPlayer;
    private StackPane mediaContainer;
    private Label trackNameLabel;
    private TextField filepathField;

    @Override
    public void start(Stage primaryStage) {
        // Main Background
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #1B1B28;"); 

        // 1. Top Bar: File Loading
        HBox topBar = createTopBar(primaryStage);
        root.setTop(topBar);

        // 2. Center: Media View Area (Video rendering)
        mediaContainer = new StackPane();
        mediaContainer.setStyle("-fx-background-color: #0A0A0F;"); // Darker black for video area
        Label placeholder = new Label("Sin archivo cargado");
        placeholder.setStyle("-fx-text-fill: #555566; -fx-font-size: 16px;");
        mediaContainer.getChildren().add(placeholder);
        root.setCenter(mediaContainer);

        // 3. Bottom: Media Controls
        VBox bottomControls = createBottomControls();
        root.setBottom(bottomControls);

        Scene scene = new Scene(root, 900, 650);
        primaryStage.setTitle("Reproductor Multimedia - RayBullet");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private HBox createTopBar(Stage stage) {
        HBox topBar = new HBox(10);
        topBar.setPadding(new Insets(15, 20, 15, 20));
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setStyle("-fx-background-color: #1B1B28; -fx-border-color: #2D2D40; -fx-border-width: 0 0 1 0;");

        Label badge = new Label("JavaFX Engine");
        badge.setStyle("-fx-background-color: #388E3C; -fx-text-fill: white; -fx-padding: 4 10; -fx-background-radius: 12; -fx-font-weight: bold; -fx-font-size: 11px;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        filepathField = new TextField();
        filepathField.setPromptText("Buscar archivo...");
        filepathField.setPrefWidth(250);
        filepathField.setEditable(false);
        filepathField.setStyle("-fx-background-color: #2A2A3A; -fx-text-fill: white; -fx-border-color: #3E3E5C; -fx-border-radius: 5; -fx-background-radius: 5;");

        Button loadBtn = new Button("Cargar");
        loadBtn.setStyle("-fx-background-color: #5e548e; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5; -fx-cursor: hand;");
        loadBtn.setOnAction(e -> {
            FileChooser chooser = new FileChooser();
            chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Media Files", "*.mp3", "*.mp4", "*.wav"));
            File file = chooser.showOpenDialog(stage);
            if(file != null) {
                filepathField.setText(file.getAbsolutePath());
            }
        });

        topBar.getChildren().addAll(badge, spacer, filepathField, loadBtn);
        return topBar;
    }

    private VBox createBottomControls() {
        VBox bottomControls = new VBox(15);
        bottomControls.setPadding(new Insets(20));
        bottomControls.setStyle("-fx-background-color: #222233; -fx-border-color: #2D2D40; -fx-border-width: 1 0 0 0;");

        // Progress Bar (Mocked for visual, actual sync requires JavaFX MediaPlayer events)
        Slider progressBar = new Slider();
        progressBar.setStyle("-fx-control-inner-background: #2D2D40; -fx-accent: #867AE9;");

        // Track Name
        trackNameLabel = new Label("Ningún archivo");
        trackNameLabel.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold;");
        HBox trackContainer = new HBox(trackNameLabel);
        trackContainer.setAlignment(Pos.CENTER);

        // Buttons
        HBox buttonsBox = new HBox(20);
        buttonsBox.setAlignment(Pos.CENTER);

        Button stopBtn = createCircleButton("⬛", 40, "#3E3E5C");
        Button playBtn = createCircleButton("▶", 60, "#5e548e");
        
        playBtn.setOnAction(e -> performPlay());
        stopBtn.setOnAction(e -> performStop());

        buttonsBox.getChildren().addAll(stopBtn, playBtn);

        bottomControls.getChildren().addAll(progressBar, trackContainer, buttonsBox);
        return bottomControls;
    }

    private Button createCircleButton(String text, int size, String bgColor) {
        Button btn = new Button(text);
        btn.setMinSize(size, size);
        btn.setMaxSize(size, size);
        btn.setStyle(
            "-fx-background-radius: 50em; " +
            "-fx-min-width: " + size + "px; " +
            "-fx-min-height: " + size + "px; " +
            "-fx-max-width: " + size + "px; " +
            "-fx-max-height: " + size + "px; " +
            "-fx-background-color: " + bgColor + "; " +
            "-fx-text-fill: white; " +
            "-fx-font-size: " + (size/2.5) + "px; " +
            "-fx-cursor: hand;"
        );
        return btn;
    }

    private IMediaEngine createSelectedEngine() {
        // Bridge Pattern: Creating the Implementation (Adapter)
        return new JavaFXAdapter(mediaContainer);
    }

    private void performPlay() {
        String filepath = filepathField.getText();

        if (filepath == null || filepath.isEmpty() || filepath.equals("Buscar archivo...")) {
            System.err.println("Please select a file first.");
            return;
        }

        performStop();

        File file = new File(filepath);
        trackNameLabel.setText(file.getName());

        String format = "";
        int dotIndex = file.getName().lastIndexOf(".");
        if (dotIndex > 0) format = file.getName().substring(dotIndex + 1);

        MediaFile mediaFile = new MediaFile(filepath, format, 0);
        IMediaEngine engine = createSelectedEngine();

        // Bridge Pattern: Instantiating the Abstraction
        currentPlayer = new StandardPlayer(engine);
        currentPlayer.play(mediaFile);
    }

    private void performStop() {
        if (currentPlayer != null) {
            currentPlayer.stop();
            currentPlayer = null;
            trackNameLabel.setText("Ningún archivo");
            mediaContainer.getChildren().clear();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
