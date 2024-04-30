package CoordinateToDraw.Entities;

import KeyEventHandlers.KeyMovingHandler;
import StatusEffect.DefaultEffect;
import StatusEffect.Invincible;
import enums.DirectionEnum;
import enums.Resolutions;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.shape.Rectangle;
import org.example.gra.GameScene;
import CoordinateToDraw.Objects.DefaultObject;

import java.util.ArrayList;
import java.util.Objects;


public class Player extends Entity{
    private final KeyMovingHandler moving;
    private final int screenX, screenY;
    private final ArrayList<DefaultObject> inventory = new ArrayList<>();
    public boolean invincible = false;

    public Player(KeyMovingHandler moving, GameScene scene) {
        super(true,scene,0,0);
        this.moving = moving;

        screenX = (Resolutions.Width.getValue()/2 - Resolutions.TileSize.getValue());
        screenY = (Resolutions.Height.getValue()/2 - Resolutions.TileSize.getValue());
    }

    public void setValues(){
        this.worldX = scene.getWorldRow()/2 -2* Resolutions.TileSize.getValue();
        this.worldY = scene.getWorldCol()/2 - 2* Resolutions.TileSize.getValue();
        this.speed = 4;
        this.health = 5;
        entityColision = new Rectangle(15,28,
                (double) Resolutions.TileSize.getValue() - 30, (double) Resolutions.TileSize.getValue()/2);
    }
    public void update(){
        worldX -= moving.getMoveVector()[1] * speed;
        worldY -= moving.getMoveVector()[0] * speed;

        staying = true;
        if (moving.getMoveVector()[1] == -1) {
            direction = DirectionEnum.RIGHT;
            staying = false;
        }
        else if (moving.getMoveVector()[1] == 1) {
            direction = DirectionEnum.LEFT;
            staying = false;
        }

        if (moving.getMoveVector()[0] == -1) {
            direction = DirectionEnum.DOWN;
            staying = false;
        }
        else if (moving.getMoveVector()[0] == 1) {
            direction = DirectionEnum.UP;
            staying = false;
        }

        scene.checkTileCollision(this);
        int entityIndex = scene.checkEntityCollision(this);
        int objectIndex = scene.checkObjectCollision(this,true);
        scene.interactWithObject(this, objectIndex);
        scene.interactWithEntity(this, entityIndex);
        scene.interactWithEffects(effects);

        if (Colision){
            staying = true;
            worldX += moving.getMoveVector()[1] * speed;
            worldY += moving.getMoveVector()[0] * speed;
            Colision = false;
        }
        scene.updateScreenParameters(worldX - screenX,worldY - screenY);
    }

    @Override
    public void action() {
        //Todo
    }

    @Override
    public void draw(GraphicsContext g){
        setDirection();
        System.out.println("p" + worldX + " " + worldY);
        g.drawImage(actualImage, screenX, screenY,Resolutions.TileSize.getValue(),Resolutions.TileSize.getValue());
        for (DefaultEffect e : effects)
            e.draw(g, screenX,screenY);
    }

    @Override
    public void handleEntityInteraction(Entity entity) {
        if (entity.aggresive)
            loseHP(1);
    }

    @Override
    public void loseHP(int damage) {
        if (!invincible) {
            super.loseHP(damage);
            effects.add(new Invincible(this));
        }
    }

    @Override
    public void getImages() {
        up = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/Player/up.gif")));
        down = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/Player/down.gif")));
        left = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/Player/left.gif")));
        right = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/Player/right.gif")));
        stay_down = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/Player/down.png")));
        stay_up = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/Player/up.png")));
        stay_left = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/Player/left.png")));
        stay_right = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/Player/right.png")));
    }

    public ArrayList<DefaultObject> getInventory() {
        return inventory;
    }
}
