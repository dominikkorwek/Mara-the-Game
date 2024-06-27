package CoordinateToDraw.Weapons;

import CoordinateToDraw.Coordinate;
import CoordinateToDraw.Entities.Moving.Monsters.Monster;
import StatusEffect.DefaultEffect;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.shape.Rectangle;
import org.example.gra.GameScene;

import java.util.ArrayList;


public abstract class Weapon extends Coordinate {
    protected Monster entity;
    protected Image up, down, left, right, actImage, imageInInventory;
    protected final int damage;
    private int index;
    private final String name;
    protected int durability;
    protected final ArrayList<DefaultEffect> effects = new ArrayList<>();
    private int interval = 0;

    public Weapon(Monster entity, GameScene scene, int damage, String name, int durability) {
        super(entity.getWorldX(), entity.getWorldY(), scene,new Rectangle());
        this.entity = entity;
        this.durability = durability;
        this.damage = damage;
        this.name = name;
        getImages();
    }

    protected abstract void getImages();

    public void update(){
        setDirection();
        if (interval++ < 1)
            scene.checkWeaponCollision(this,entity);
    }

    protected abstract void setDirection();

    @Override
    public void draw(GraphicsContext g) {
        int sceneX = worldX - scene.getScreenX();
        int sceneY = worldY - scene.getScreenY();

        g.drawImage(actImage,sceneX,sceneY,res,res);
    }
    public void reset(){
        index = -1;
        interval = 0;
    }
    public Image getImageInInventory() {
        return imageInInventory;
    }
    public String getName() {
        return name;
    }
    public int getDurability() {
        return durability;
    }
    public int getDamage() {
        return damage;
    }
    public ArrayList<DefaultEffect> getEffects() {
        return effects;
    }
    public boolean required(Object obj) {
        if (!(obj instanceof Weapon))
            return false;
        return name.equals(((Weapon) obj).name);
    }
}
