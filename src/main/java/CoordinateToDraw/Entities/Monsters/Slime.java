package CoordinateToDraw.Entities.Monsters;

import CoordinateToDraw.Entities.Entity;
import CoordinateToDraw.Entities.Player;
import enums.Resolutions;
import javafx.scene.image.Image;
import javafx.scene.shape.Rectangle;
import org.example.gra.GameScene;

import java.util.Objects;

public class Slime extends Entity {
    public Slime(GameScene scene, int TileX, int TileY) {
        super(true, scene, TileX, TileY);
    }

    @Override
    public void getImages() {
        up = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/Monsters/Slime.gif")));
        down = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/Monsters/Slime.gif")));
        left = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/Monsters/Slime.gif")));
        right = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/Monsters/Slime.gif")));
        stay_down = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/Monsters/Slime_down.png")));
        stay_up = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/Monsters/Slime_down.png")));
        stay_left = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/Monsters/Slime_down.png")));
        stay_right = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/Monsters/Slime_down.png")));

    }


    @Override
    public void setValues() {
        this.speed = 3;
        this.health = 3;
        this.aggresive = true;
        entityColision = new Rectangle(2,40, Resolutions.TileSize.getValue()-4, Resolutions.TileSize.getValue()-45);
    }

    @Override
    public void handleEntityInteraction(Entity entity) {
        if (entity instanceof Player){
            entity.loseHP(1);
        }
    }
}
