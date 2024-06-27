package Sound;

import enums.MusicPaths;
import javafx.application.Platform;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;


public class SoundManager {
    Media worldSound;
    MediaPlayer musicPlayer;
    public double volume = 0.3;

    public SoundManager(){
        worldSound = new Media(MusicPaths.WORLDMUSIC1.getPath());
        musicPlayer = new MediaPlayer(worldSound);
        musicPlayer.setOnReady(() -> System.out.println("Media is ready."));
        musicPlayer.setOnPlaying(() -> System.out.println("Playback has started."));
        musicPlayer.setOnError(() -> System.out.println(STR."Error with media: \{musicPlayer.getError().getMessage()}"));

    }

    public void playSound(String path) {
        Platform.runLater(() -> {
            Media media = new Media(path);
            MediaPlayer player = new MediaPlayer(media);
            player.setVolume(volume);
            player.setOnEndOfMedia(player::dispose);
            player.play();
        });
    }

    public void playWorldMusic() {
        if (musicPlayer != null) {
            Platform.runLater(() -> {
                musicPlayer.setVolume(volume/2);
                musicPlayer.setCycleCount(MediaPlayer.INDEFINITE);
                musicPlayer.play();
            });
        }
    }

    public void stopPlaying(){
        musicPlayer.dispose();
    }
}
