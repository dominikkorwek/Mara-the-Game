package enums;

import java.nio.file.Paths;

public enum MusicPaths {
    WORLDMUSIC1("src/main/resources/soundEffects/worldmusic1.wav"),
    PICKUPITEMS("src/main/resources/soundEffects/item_pickup.wav"),
    DOOROPEN("src/main/resources/soundEffects/door_open.wav"),
    CHESTOPEN("src/main/resources/soundEffects/chest_open.wav"),
    DENIED("src/main/resources/soundEffects/denied.wav");

    private final String path;

    MusicPaths(String path){
        this.path = Paths.get(path).toUri().toString();
    }
    public String getPath(){
        return path;
    }
}
