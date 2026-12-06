package CoordinateToDraw.Entities.Moving.Monsters;

import CoordinateToDraw.Entities.InventoryHandling;
import CoordinateToDraw.Entities.Projectives.FireBall;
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
    private boolean hasLaser = false;
    private int interval;
    private int coins;

    public Player(KeyMovingHandler moving, GameScene scene) {
        super(scene,0,0,new Rectangle(), 4, null,false,2,6);
        this.moving = moving;

        weapon = new Sword(this,scene);
        inventory.add(new PawObject(scene));

        screenX = (Resolutions.Width.getValue()/2 - res);
        screenY = (Resolutions.Height.getValue()/2 - res);

        worldX = scene.getWorldRow()/2 -2* res;
        worldY = scene.getWorldCol()/2 - 2* res;
        speed = 4;
        knockbackSpeed = 7;
        coins = 0;

        colisionRectange = new Rectangle((double) res /3, (double) res /2,
                (double) res/3, (double) res/2);
    }

    private static final int FIREBALL_COOLDOWN = 30;
    private int fireBallCooldown = 0;

    private static final int MANA_REGEN_FRAMES = 300;

    private static final int ATTACK_PAUSE = 12;
    private int attackCooldown = 0;

    @Override
    public void setAttacking(boolean value) {
        if (value) {
            if (attacking || attackCooldown > 0)
                return;
            attackCooldown = weapon.getDurability() + 2 + ATTACK_PAUSE;
        }
        attacking = value;
    }

    public void restoreState(int x, int y, DirectionEnum dir, int hp, int maxHp, int mana, int maxMana,
                             int coins, boolean laser) {
        worldX = x;
        worldY = y;
        direction = dir;
        health = hp;
        maxHealth = maxHp;
        this.mana = mana;
        this.maxMana = maxMana;
        this.coins = coins;
        hasLaser = laser;
    }

    public boolean hasLaser() {
        return hasLaser;
    }

    public void setHasLaser(boolean value) {
        hasLaser = value;
    }

    public void shootFireBall() {
        if (attacking || fireBallCooldown > 0 || mana < FireBall.MANA_COST)
            return;

        mana -= FireBall.MANA_COST;
        fireBallCooldown = FIREBALL_COOLDOWN;
        scene.getCoordinates().add(new FireBall(this, scene));
    }

    public void update(){
        if (fireBallCooldown > 0)
            fireBallCooldown--;
        if (attackCooldown > 0)
            attackCooldown--;

        if (mana >= maxMana)
            interval = 0;
        else if (++interval >= MANA_REGEN_FRAMES) {
            addMana(1);
            interval = 0;
        }
        if (attacking)
            attacking();

        if (!updateKnockback())
            moveFromKeys();

        scene.interactWithEffects(effects);
        scene.updateScreenParameters(worldX - screenX,worldY - screenY);
    }

    private void moveFromKeys() {
        int[] v = moving.getMoveVector();
        double X = v[1];
        double Y = v[0];
        if (X != 0 && Y != 0) {
            X *= Math.sqrt(2)/1.5;
            Y *= Math.sqrt(2)/1.5;
        }

        if (attacking) {
            staying = true;
            return;
        }
        if (v[1] == -1) direction = DirectionEnum.RIGHT;
        else if (v[1] == 1) direction = DirectionEnum.LEFT;
        if (v[0] == -1) direction = DirectionEnum.DOWN;
        else if (v[0] == 1) direction = DirectionEnum.UP;
        staying = v[0] == 0 && v[1] == 0;

        int startX = worldX, startY = worldY;
        tryMove(-(int) (X * speed), 0);
        tryMove(0, -(int) (Y * speed));

        colision = false;
        scene.checkObjectCollision(this);
        if (colision) {
            worldX = startX;
            worldY = startY;
            colision = false;
        }
    }

    @Override
    protected void setDrop() {
    }

    @Override
    public void handleEntityInteraction(CoordinateToDraw.Entities.Entity entity) {
        super.handleEntityInteraction(entity);

        if (entity instanceof Slime slime && slime.canHurt())
            hitBy(slime, 1);
    }

    public void hitBy(Monster attacker, int damage) {
        if (invincible)
            return;

        loseHP(damage);
        DirectionEnum away = directionFromTo(attacker, this);
        knockBack(away, 7, 0);
        attacker.knockBack(opposite(away), 4, 45);
    }

    private static DirectionEnum opposite(DirectionEnum d) {
        return switch (d) {
            case UP -> DirectionEnum.DOWN;
            case DOWN -> DirectionEnum.UP;
            case LEFT -> DirectionEnum.RIGHT;
            case RIGHT -> DirectionEnum.LEFT;
        };
    }

    @Override
    public void draw(GraphicsContext g){
        setDirection();
        if (attacking)
            weapon.draw(g);

        int sx = worldX - scene.getScreenX(), sy = worldY - scene.getScreenY();
        g.drawImage(actualImage, sx, sy,res,res);
        for (DefaultEffect e : effects)
            e.draw(g, sx, sy);
    }

    @Override
    public void loseHP(int damage) {
        if (!invincible)
            takeDamage(damage);
    }

    private void takeDamage(int damage) {
        super.loseHP(damage);
        effects.removeIf(e -> e instanceof Invincible);
        effects.add(new Invincible(this));

        if (health <= 0){
            scene.gameState = GameStates.DEATHSTATE;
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
