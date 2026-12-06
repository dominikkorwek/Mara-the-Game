package Sound;

import enums.MusicPaths;
import javafx.application.Platform;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

public class SoundManager {
    public static final int VOLUME_STEP = 10;

    private static int volumePercent = 30;

    Media worldSound;
    MediaPlayer musicPlayer;

    public SoundManager(){
        worldSound = new Media(MusicPaths.WORLDMUSIC1.getPath());
        musicPlayer = new MediaPlayer(worldSound);
        musicPlayer.setOnReady(() -> System.out.println("Media is ready."));
        musicPlayer.setOnPlaying(() -> System.out.println("Playback has started."));
        musicPlayer.setOnError(() -> System.out.println(STR."Error with media: \{musicPlayer.getError().getMessage()}"));
    }

    private static double volume() {
        return volumePercent / 100.0;
    }

    public void playSound(String path) {
        Platform.runLater(() -> {
            Media media = new Media(path);
            MediaPlayer player = new MediaPlayer(media);
            player.setVolume(volume());
            player.setOnEndOfMedia(player::dispose);
            player.play();
        });
    }

    public void playWorldMusic() {
        Platform.runLater(() -> {
            if (musicPlayer == null)
                return;
            musicPlayer.setVolume(volume()/2);
            musicPlayer.setCycleCount(MediaPlayer.INDEFINITE);
            musicPlayer.play();
        });
    }

    public void changeVolume(int delta) {
        volumePercent = Math.clamp(volumePercent + delta, 0, 100);
        if (musicPlayer != null)
            musicPlayer.setVolume(volume()/2);
    }

    public int getVolumePercent() {
        return volumePercent;
    }

    public void stopPlaying(){
        if (musicPlayer != null) {
            musicPlayer.stop();
            musicPlayer.dispose();
            musicPlayer = null;
        }
    }
}
