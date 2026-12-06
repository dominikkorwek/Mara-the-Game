package CoordinateToDraw.Entities.Projectives;

import CoordinateToDraw.Entities.Entity;
import CoordinateToDraw.Entities.Moving.Monsters.Monster;
import enums.DirectionEnum;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import org.example.gra.GameScene;

public class FireBall extends Projectives{
    private static final int DAMAGE = 2;
    private static final int TIME_TO_VANISH = 40;
    private static final int SPEED = 8;
    public static final int MANA_COST = 1;

    public FireBall(Monster user, GameScene scene) {
        this(user, scene, user.getDirection());
    }

    public FireBall(Monster user, GameScene scene, DirectionEnum dir) {
        super(user, scene,new Rectangle(),DAMAGE,TIME_TO_VANISH,SPEED,MANA_COST, dir);

        colisionRectange = switch (dir){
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
