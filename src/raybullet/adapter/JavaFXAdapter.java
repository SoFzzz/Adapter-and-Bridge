package raybullet.adapter;

import javafx.application.Platform;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.scene.layout.StackPane;
import raybullet.implementation.IMediaEngine;
import raybullet.model.MediaFile;

import java.io.File;

public class JavaFXAdapter implements IMediaEngine {

    private MediaPlayer javafxPlayer;
    private StackPane mediaContainer;

    public JavaFXAdapter(StackPane mediaContainer) {
        this.mediaContainer = mediaContainer;
    }

    @Override
    public void startPlayback(MediaFile file) {
        if (javafxPlayer != null) {
            javafxPlayer.stop();
            javafxPlayer.dispose();
        }

        try {
            File localFile = new File(file.getFilename());
            if (!localFile.exists()) {
                System.err.println("File not found: " + localFile.getAbsolutePath());
                return;
            }

            Media media = new Media(localFile.toURI().toString());
            javafxPlayer = new MediaPlayer(media);

            // Setting up the MediaView to show video in the StackPane
            MediaView mediaView = new MediaView(javafxPlayer);
            mediaView.setPreserveRatio(true);
            
            // Bind video size to container size
            mediaView.fitWidthProperty().bind(mediaContainer.widthProperty());
            mediaView.fitHeightProperty().bind(mediaContainer.heightProperty());

            Platform.runLater(() -> {
                mediaContainer.getChildren().clear();
                mediaContainer.getChildren().add(mediaView);
            });

            javafxPlayer.play();
            System.out.println("JavaFX Media Engine started playback of: " + file.getFilename());

        } catch (Exception e) {
            System.err.println("Error initializing JavaFX player: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void stopPlayback() {
        if (javafxPlayer != null) {
            javafxPlayer.stop();
            javafxPlayer.dispose();
            javafxPlayer = null;
            System.out.println("JavaFX Media Engine stopped playback.");
        }
    }
}
