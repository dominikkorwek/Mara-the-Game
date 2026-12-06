package CoordinateToDraw.Entities.Moving.Monsters;

import CoordinateToDraw.Entities.Entity;
import CoordinateToDraw.Objects.assets.Pickable.CoinObject;
import CoordinateToDraw.Objects.assets.Pickable.HeartObject;
import StatusEffect.HealthBar;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import org.example.gra.GameScene;

public class Slime extends Monster{
    public Slime(GameScene scene, int TileX, int TileY) {
        this(scene, TileX, TileY, 3, 3);
    }

    protected Slime(GameScene scene, int TileX, int TileY, int speed, int maxHP) {
        super(scene, TileX, TileY,new Rectangle(),speed,null,true,0,maxHP);
        aggresive = true;
        chaseRange = 6;
        giveUpRange = 10;

        colisionRectange = new Rectangle((double) res /20, res/1.5, res-4, res-35);
        effects.add(new HealthBar(this));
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
        dyingImage1 = setupPNG("Monsters/Slime_down");
        dyingImage2 = setupPNG("Monsters/Slime_dying1");
        dyingImage3 = setupPNG("Monsters/Slime_dying2");
    }

    @Override
    public void handleEntityInteraction(Entity entity) {
        super.handleEntityInteraction(entity);

        if (entity instanceof Player player && canHurt())
            player.hitBy(this, 1);
    }

    public boolean canHurt() {
        return aggresive && !dying && !isStunned();
    }

    @Override
    protected void setDrop() {
        if (random.nextInt(100) < 30) {
            HeartObject h = new HeartObject((double) worldX /res + 0.4, (double) worldY /res + 0.2, scene);
            dropItems.add(h);
        }
        if (random.nextInt(100) < 40) {
            CoinObject c = new CoinObject((double) worldX /res + 0.3, (double) worldY /res + 0.3, scene);
            dropItems.add(c);
        }
    }

    @Override
    public void loseHP(int damage) {
        super.loseHP(damage);
        scene.generateParticles(this, Color.rgb(1,200,1));
    }
}
