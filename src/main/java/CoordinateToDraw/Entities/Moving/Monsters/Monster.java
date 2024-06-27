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


    public Monster(GameScene scene, int TileX, int TileY, Rectangle colision,int speed,Weapon weapon,boolean aggresive, int maxMana,int maxHP) {
        super(scene, TileX*res, TileY*res,colision,speed);
        this.weapon = weapon;
        this.aggresive = aggresive;
        health = maxHealth = maxHP;
        mana = this.maxMana = maxMana;
    }

    public void update(){
        scene.interactWithEffects(effects);

        if (dying){
            dying();
            return;
        }
        move();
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
    }

    public void handleProjectiveInteraction(Projectives projectives) {
        loseHP(projectives.getDamage());
        addEffects(projectives.getEffects());
        projectives.uponHit(this);
    }

    public void handleEntityInteraction(Entity entity){
        if (entity.isColisionWithEntities() && isColisionWithEntities()){
            entity.setColision(true);
            setColision(true);
        }
    }

    @Override
    protected  void toDraw(GraphicsContext g,int ScreenX, int ScreenY){
        setDirection();
        if (attacking)
            weapon.draw(g);

        g.drawImage(actualImage, ScreenX, ScreenY, res, res);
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

    public void loseHP(int damage){
        if (dying)
            return;

        health -= damage;

        if (health <= 0) {
            dying = true;
            interval = 0;
        }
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
}
