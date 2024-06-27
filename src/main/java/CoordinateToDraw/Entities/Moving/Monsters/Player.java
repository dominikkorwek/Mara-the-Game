package CoordinateToDraw.Entities.Moving.Monsters;


import CoordinateToDraw.Entities.InventoryHandling;
import CoordinateToDraw.Objects.assets.Pickable.PawObject;
import CoordinateToDraw.Objects.assets.Pickable.PickableObject;
import CoordinateToDraw.Weapons.Paws;
import CoordinateToDraw.Weapons.Sword;
import KeyEventHandlers.KeyMovingHandler;
import StatusEffect.DefaultEffect;
import StatusEffect.Invincible;
import enums.DirectionEnum;
import enums.GameStates;
import enums.Resolutions;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.shape.Rectangle;
import org.example.gra.GameScene;

import java.util.ArrayList;


public class Player extends Monster implements InventoryHandling {
    private final KeyMovingHandler moving;
    private final int screenX, screenY;
    private final ArrayList<PickableObject> inventory = new ArrayList<>();
    public boolean invincible = false;
    private int interval;
    private int coins;

    public Player(KeyMovingHandler moving, GameScene scene) {
        super(scene,0,0,new Rectangle(), 4, null,false,2,6);
        this.moving = moving;
        //weapon = new Paws(this, scene);
        weapon = new Sword(this,scene);
        inventory.add(new PawObject(scene));

        screenX = (Resolutions.Width.getValue()/2 - res);
        screenY = (Resolutions.Height.getValue()/2 - res);

        worldX = scene.getWorldRow()/2 -2* res;
        worldY = scene.getWorldCol()/2 - 2* res;
        speed = 4;
        coins = 0;

        colisionRectange = new Rectangle((double) res /3, (double) res /2,
                (double) res/3, (double) res/2);
    }


    public void update(){
        int MAXinterval = 60;
        if (interval++ == MAXinterval) {
            addMana(1);
            interval = 0;
        }
        double X = moving.getMoveVector()[1];
        double Y = moving.getMoveVector()[0];
        if (X != 0 && Y != 0) {
            X *= Math.sqrt(2)/1.5;
            Y *= Math.sqrt(2)/1.5;
        }
        
        if (attacking) {
            attacking();

        }else {
            worldX -= (int) (X * speed);
            worldY -= (int) (Y * speed);

            staying = true;
            if (moving.getMoveVector()[1] == -1) {
                direction = DirectionEnum.RIGHT;
                staying = false;
            } else if (moving.getMoveVector()[1] == 1) {
                direction = DirectionEnum.LEFT;
                staying = false;
            }

            if (moving.getMoveVector()[0] == -1) {
                direction = DirectionEnum.DOWN;
                staying = false;
            } else if (moving.getMoveVector()[0] == 1) {
                direction = DirectionEnum.UP;
                staying = false;
            }
        }
        scene.checkTileCollision(this);
        scene.checkEntityCollision(this);
        scene.checkObjectCollision(this);

        scene.interactWithEffects(effects);


        if (colision){
            staying = true;
            worldX += (int) (X * speed);
            worldY += (int) (Y * speed);
            colision = false;
        }
        scene.updateScreenParameters(worldX - screenX,worldY - screenY);
    }

    @Override
    protected void setDrop() {
    }

    @Override
    public void draw(GraphicsContext g){
        setDirection();
        if (attacking)
            weapon.draw(g);

        g.drawImage(actualImage, screenX, screenY,res,res);
        for (DefaultEffect e : effects)
            e.draw(g, screenX,screenY);
    }


    @Override
    public void loseHP(int damage) {
        if (!invincible) {
            super.loseHP(damage);
            effects.add(new Invincible(this));

            if (health <= 0){
                scene.gameState = GameStates.DEATHSTATE;
            }
        }
    }

    @Override
    public void getImages() {
        up = setupGIF("Player/up");
        down = setupGIF("Player/down");
        left = setupGIF("Player/left");
        right = setupGIF("Player/right");

        stay_down = setupPNG("Player/down");
        stay_up = setupPNG("Player/up");
        stay_left = setupPNG("Player/left");
        stay_right = setupPNG("Player/right");
    }
    public void addCoin(int c){
        coins += c;
    }

    public ArrayList<PickableObject> getInventory() {
        return inventory;
    }
    public int getCoins() {
        return coins;
    }
    public void setWorldX(int x) {
        worldX = x;
    }
    public void setWorldY(int y) {
        worldY = y;
    }
}
