package CoordinateToDraw.Entities;

import CoordinateToDraw.Coordinate;
import StatusEffect.DefaultEffect;
import enums.DirectionEnum;
import enums.Resolutions;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.shape.Rectangle;
import org.example.gra.GameScene;
import java.util.ArrayList;

public abstract class Entity  extends Coordinate {
    protected int speed;
    protected Image up , down , left, right, stay_left , stay_right, stay_down, stay_up;
    protected Image up_attack, down_attack, left_attack, right_attack;
    public Image actualImage;
    protected boolean staying = true;
    protected DirectionEnum direction = DirectionEnum.DOWN;
    protected Rectangle entityColision;
    protected boolean Colision = false;
    private final boolean ColisionWithOtherEntities;
    private int interval = 0;
    protected ArrayList<String> dialogues = new ArrayList<>();
    protected int dialogueIndex = 0;
    protected int health;
    protected boolean aggresive = false;
    protected boolean attacking = false;
    protected final ArrayList<DefaultEffect> effects = new ArrayList<>();



    public Entity(boolean colisionWithOtherEntities, GameScene scene,int TileX, int TileY){
        super(TileX,TileY,scene);
        ColisionWithOtherEntities = colisionWithOtherEntities;
        setValues();
        getImages();
    }

    public abstract void getImages();

    public void update(){
        int MAXinterval = 40;
        if(interval++ > MAXinterval) {
            action();
            interval = 0;
        }

        if(staying)
            return;

        int prefWorldX = worldX, prefWorldY = worldY;
        switch (direction){
            case DirectionEnum.DOWN -> worldY += speed;
            case DirectionEnum.UP -> worldY -= speed;
            case DirectionEnum.LEFT -> worldX -= speed;
            case DirectionEnum.RIGHT -> worldX += speed;
        }

        scene.checkTileCollision(this);
        int entityIndex = scene.checkEntityCollision(this);
        scene.interactWithEntity(this, entityIndex);
        scene.interactWithEffects(effects);

        if (Colision){
            staying = true;
            worldX = prefWorldX;
            worldY = prefWorldY;
            Colision = false;
        }
    }
    public void action(){
        if(random.nextInt(100) < 25) {
            return;
        }

        if(random.nextInt(100) < 40) {
            staying = true;
            return;
        }

        staying = false;
        direction = DirectionEnum.values()[random.nextInt(DirectionEnum.values().length)];
    }
    protected void speak(){
        direction = switch (scene.getPlayer().direction){
            case DirectionEnum.UP -> DirectionEnum.DOWN;
            case DirectionEnum.DOWN -> DirectionEnum.UP;
            case DirectionEnum.LEFT -> DirectionEnum.RIGHT;
            case DirectionEnum.RIGHT -> DirectionEnum.LEFT;
        };
        staying = true;
    }
    public abstract void setValues();


    public void draw(GraphicsContext g) {
        int ScreenX = worldX - scene.getScreenX();
        int ScreenY = worldY - scene.getScreenY();

        if (worldX >= scene.getScreenX() - Resolutions.TileSize.getValue() &&
                worldX <= scene.getScreenX() + Resolutions.Width.getValue() &&
                worldY>= scene.getScreenY() - Resolutions.TileSize.getValue()&&
                worldY <= scene.getScreenY() + Resolutions.Height.getValue()) {
            setDirection();
            g.drawImage(actualImage, ScreenX, ScreenY, Resolutions.TileSize.getValue(), Resolutions.TileSize.getValue());
            for (DefaultEffect e : effects)
                e.draw(g,ScreenX,ScreenY);
        }
    }
    protected void attacking(){
        int MAXinterval = 30;
        if(interval++ > MAXinterval) {
            interval = 0;
            attacking = false;
        }
    }

    protected void setDirection(){
        if(attacking) {
            actualImage = switch (direction) {
                case DirectionEnum.DOWN -> down_attack;
                case DirectionEnum.UP -> up_attack;
                case DirectionEnum.LEFT -> left_attack;
                case DirectionEnum.RIGHT -> right_attack;
            };
        }
        else if(staying) {
            actualImage = switch (direction) {
                case DirectionEnum.DOWN -> stay_down;
                case DirectionEnum.UP -> stay_up;
                case DirectionEnum.LEFT -> stay_left;
                case DirectionEnum.RIGHT -> stay_right;
            };
        }
        else{
            actualImage = switch (direction) {
                case DirectionEnum.DOWN -> down;
                case DirectionEnum.UP -> up;
                case DirectionEnum.LEFT -> left;
                case DirectionEnum.RIGHT -> right;
            };
        }
    }
    public abstract void handleEntityInteraction(Entity entity);

    public void loseHP(int damage){
        health -= damage;
    }

    public void heal(int HP){
        health += HP;
    }

    public void setColision(boolean colision) {Colision |= colision;}
    public void setSpeed(int speed){
        this.speed += speed;
    }
    public Rectangle getEntityColision() {
        return entityColision;
    }
    public DirectionEnum getDirection() {
        return direction;
    }

    public int getHealth() {
        return health;
    }

    public void setAttacking(boolean attacking) {
        this.attacking = attacking;
    }

    public boolean ColisionWithOtherEntities() {
        return ColisionWithOtherEntities;
    }

}
