package CoordinateToDraw.Entities.Moving.Monsters;

import CoordinateToDraw.Entities.*;
import CoordinateToDraw.Entities.Moving.MovingEntity;
import CoordinateToDraw.Entities.Projectives.Projectives;
import CoordinateToDraw.Objects.assets.Pickable.PickableObject;
import CoordinateToDraw.Weapons.Weapon;
import StatusEffect.DefaultEffect;
import enums.DirectionEnum;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.shape.Rectangle;
import org.example.gra.GameScene;

import java.util.ArrayList;

public abstract class Monster extends MovingEntity implements EntityInteract, WeaponInteract, ProjectiveInteract, Updatealbe {
    protected int health, maxHealth;
    protected int mana, maxMana;
    protected boolean aggresive;
    protected boolean attacking = false;
    protected boolean dying = false;
    protected final ArrayList<DefaultEffect> effects = new ArrayList<>();
    protected final ArrayList<PickableObject> dropItems = new ArrayList<>();
    protected Weapon weapon;
    private int interval = 0;
    protected Image dyingImage, dyingImage1,dyingImage2,dyingImage3;

    protected int chaseRange = 0;
    protected int giveUpRange = 0;
    private boolean chasing = false;

    protected int knockbackSpeed = 6;
    private DirectionEnum knockbackDirection = DirectionEnum.DOWN;
    private int knockbackFrames = 0;
    private int stunFrames = 0;
    protected int hurtFrames = 0;
    private static final int HURT_BLINK_TIME = 24;

    public Monster(GameScene scene, int TileX, int TileY, Rectangle colision,int speed,Weapon weapon,boolean aggresive, int maxMana,int maxHP) {
        super(scene, TileX*res, TileY*res,colision,speed);
        this.weapon = weapon;
        this.aggresive = aggresive;
        health = maxHealth = maxHP;
        mana = this.maxMana = maxMana;
    }

    public void update(){
        scene.interactWithEffects(effects);

        if (hurtFrames > 0)
            hurtFrames--;

        if (dying){
            dying();
            return;
        }
        if (updateKnockback())
            return;
        move();
    }

    public void knockBack(DirectionEnum dir, int frames, int stun) {
        knockbackDirection = dir;
        knockbackFrames = frames;
        stunFrames = stun;
    }

    protected boolean updateKnockback() {
        if (knockbackFrames > 0) {
            knockbackFrames--;
            int dx = 0, dy = 0;
            switch (knockbackDirection) {
                case UP -> dy = -knockbackSpeed;
                case DOWN -> dy = knockbackSpeed;
                case LEFT -> dx = -knockbackSpeed;
                case RIGHT -> dx = knockbackSpeed;
            }
            if (!tryMove(dx, dy))
                knockbackFrames = 0;
            staying = true;
            return true;
        }
        if (stunFrames > 0) {
            stunFrames--;
            staying = true;
            return true;
        }
        return false;
    }

    public boolean isStunned() {
        return knockbackFrames > 0 || stunFrames > 0;
    }

    protected static DirectionEnum directionFromTo(Entity from, Entity to) {
        int dx = centerX(to) - centerX(from);
        int dy = centerY(to) - centerY(from);
        if (Math.abs(dx) > Math.abs(dy)) return dx < 0 ? DirectionEnum.LEFT : DirectionEnum.RIGHT;
        return dy < 0 ? DirectionEnum.UP : DirectionEnum.DOWN;
    }

    @Override
    protected boolean chooseDirection() {
        if (!aggresive || chaseRange <= 0)
            return false;

        Player p = scene.getPlayer();
        int playerCol = centerX(p) / res, playerRow = centerY(p) / res;
        int myCol = centerX(this) / res, myRow = centerY(this) / res;
        int distance = Math.abs(playerCol - myCol) + Math.abs(playerRow - myRow);

        if (!chasing && distance <= chaseRange) chasing = true;
        else if (chasing && distance > giveUpRange) chasing = false;

        if (!chasing)
            return false;

        if (followPath(playerCol, playerRow))
            return true;

        if (playerCol == myCol && playerRow == myRow) {
            int dx = centerX(p) - centerX(this);
            int dy = centerY(p) - centerY(this);
            if (Math.abs(dx) > Math.abs(dy)) direction = dx < 0 ? DirectionEnum.LEFT : DirectionEnum.RIGHT;
            else direction = dy < 0 ? DirectionEnum.UP : DirectionEnum.DOWN;
            staying = false;
            return true;
        }
        return false;
    }

    protected static int centerX(Entity e) {
        return e.getWorldX() + (int) (e.getColisionRectange().getX() + e.getColisionRectange().getWidth() / 2);
    }
    protected static int centerY(Entity e) {
        return e.getWorldY() + (int) (e.getColisionRectange().getY() + e.getColisionRectange().getHeight() / 2);
    }

    protected void attacking(){
        int MAXinterval = weapon.getDurability();
        weapon.update();
        if(interval++ > MAXinterval) {
            interval = 0;
            attacking = false;
            weapon.reset();
        }
    }

    public void handleWeaponInteraction(Weapon weapon) {
        loseHP(weapon.getDamage());
        addEffects(weapon.getEffects());

        knockBack(weapon.getOwner().getDirection(), 8, 30);
    }

    public void handleProjectiveInteraction(Projectives projectives) {
        takeProjectileDamage(projectileDamage(projectives));
        addEffects(projectives.getEffects());
        projectives.uponHit(this);
        knockBack(projectives.getDirection(), 5, 20);
    }

    public void handleEntityInteraction(Entity entity){
        if (entity.isColisionWithEntities() && isColisionWithEntities())
            entity.setColision(true);
    }

    @Override
    protected  void toDraw(GraphicsContext g,int ScreenX, int ScreenY){
        setDirection();
        if (attacking)
            weapon.draw(g);

        boolean blink = hurtFrames > 0 && (hurtFrames / 4) % 2 == 0;
        if (blink) g.setGlobalAlpha(0.35);
        g.drawImage(actualImage, ScreenX, ScreenY, res, res);
        if (blink) g.setGlobalAlpha(1.0);
        for (DefaultEffect e : effects)
            e.draw(g,ScreenX,ScreenY);
    }

    public void dying(){
        int MAXinterval = 30;
        colision = false;
        staying = true;
        aggresive = false;

        if (++interval > MAXinterval){
            interval = 0;
            scene.getTrash().add(this);
            setDrop();
            dropItems();
            onDeath();
        }

        if (interval<10) {
            dyingImage = dyingImage1;
            return;
        }
        if (interval<20){
            dyingImage = dyingImage2;
            return;
        }
        dyingImage = dyingImage3;
    }

    protected void onDeath(){
    }

    protected void dropItems(){
        for (PickableObject o : dropItems)
            scene.getCoordinates().add(o);
    }

    @Override
    protected void setDirection() {
        super.setDirection();
        if (dying)
            actualImage = dyingImage;
    }

    protected int projectileDamage(Projectives p) {
        int d = p.getDamage();
        if (!(this instanceof Player) && p.getUser() instanceof Monster && !(p.getUser() instanceof Player))
            return Math.max(1, d / 2);
        return d;
    }

    protected void takeProjectileDamage(int damage){
        loseHP(damage);
    }

    public void loseHP(int damage){
        if (dying)
            return;

        health -= damage;
        hurtFrames = HURT_BLINK_TIME;

        if (health <= 0) {
            dying = true;
            interval = 0;
        }
    }

    public void increaseMaxMana(int m) {
        maxMana += m;
        mana += m;
    }

    public void increaseMaxHealth(int hp) {
        maxHealth += hp;
        health += hp;
    }

    public void addMana(int m) {
        mana += m;
        if (mana > maxMana)
            mana = maxMana;
    }
    public void heal(int HP){
        health += HP;
        if (health > maxHealth){
            health = maxHealth;
        }
    }

    protected abstract void setDrop();

    public int getHealth() {
        return health;
    }
    public int getMaxHealth() {
        return maxHealth;
    }
    public void setHealth(int h) {
        health = h;
    }

    public int getMana() {
        return mana;
    }
    public int getMaxMana() {
        return maxMana;
    }
    public void setAttacking(boolean attacking) {
        this.attacking = attacking;
    }
    public void addEffects(ArrayList<DefaultEffect> e){
        effects.addAll(e);
    }
    public Weapon getWeapon() {
        return weapon;
    }
    public void setWeapon(Weapon weapon) {
        this.weapon = weapon;
    }
    public boolean isAttacking() {
        return attacking;
    }
    public boolean isAggresive() {
        return aggresive;
    }
}
