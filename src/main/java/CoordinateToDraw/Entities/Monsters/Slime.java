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
        up = setupGIF("Monsters/Slime");
        down = setupGIF("Monsters/Slime");
        left = setupGIF("Monsters/Slime");
        right = setupGIF("Monsters/Slime");
        stay_down = setupPNG("Monsters/Slime_down");
        stay_up = setupPNG("Monsters/Slime_down");
        stay_left = setupPNG("Monsters/Slime_down");
        stay_right = setupPNG("Monsters/Slime_down");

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
