package CoordinateToDraw.Entities.Projectives;

import CoordinateToDraw.Entities.Entity;
import CoordinateToDraw.Entities.Moving.Monsters.Monster;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import org.example.gra.GameScene;

public class FireBall extends Projectives{


    public FireBall(Monster user, GameScene scene) {
        super(user, scene,new Rectangle(),6,1,50,1);

        colisionRectange = switch (user.getDirection()){
            case UP -> new Rectangle( res /4.0, res/5.33, res/1.8, res/1.8);
            case DOWN -> new Rectangle(res/4.0, res/2.67, res/1.8, res/1.8);
            case LEFT -> new Rectangle(res/5.33, res/4.0, res/1.8, res/1.8);
            case RIGHT -> new Rectangle(res/2.67, res/4.0, res/1.8, res/1.8);
        };
    }

    @Override
    public void uponHit(Entity entity) {
        scene.generateParticles(entity, Color.rgb(180,80,0));
    }

    @Override
    public void getImages() {
        up = setupGIF("Projectives/FireballUp");
        down = setupGIF("Projectives/FireballDown");
        left = setupGIF("Projectives/FireballLeft");
        right = setupGIF("Projectives/FireballRight");
    }

}
