package CoordinateToDraw.Weapons;

import CoordinateToDraw.Coordinate;
import CoordinateToDraw.Entities.Moving.Monsters.Monster;
import StatusEffect.DefaultEffect;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Rectangle;
import org.example.gra.GameScene;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public abstract class Weapon extends Coordinate {
    protected Monster entity;
    protected Image up, down, left, right, actImage, imageInInventory;
    protected final int damage;
    private final String name;
    protected int durability;
    protected final ArrayList<DefaultEffect> effects = new ArrayList<>();

    private final Set<Coordinate> hitThisSwing = new HashSet<>();

    public Weapon(Monster entity, GameScene scene, int damage, String name, int durability) {
        super(entity.getWorldX(), entity.getWorldY(), scene,new Rectangle());
        this.entity = entity;
        this.durability = durability;
        this.damage = damage;
        this.name = name;
        getImages();
    }

    protected abstract void getImages();

    private int frame = 0;

    public void update(){
        setDirection();
        frame++;

        double p = progress();
        if (p >= 0.15 && p <= 0.8)
            scene.checkWeaponCollision(this,entity);
    }

    protected double progress(){
        return Math.min(1.0, frame / (durability + 2.0));
    }

    public boolean registerHit(Coordinate target){
        return hitThisSwing.add(target);
    }

    public Monster getOwner() {
        return entity;
    }

    protected abstract void setDirection();

    @Override
    public void draw(GraphicsContext g) {
        if (up == null)
            return;

        double facing = switch (entity.getDirection()){
            case UP -> 0;
            case RIGHT -> 90;
            case DOWN -> 180;
            case LEFT -> -90;
        };
        double eased = 1 - Math.pow(1 - progress(), 2);
        double angle = facing - 75 + 150 * eased;

        double pivotX = pivotX();
        double pivotY = pivotY();

        g.save();
        g.translate(pivotX, pivotY);

        double sweep = 150 * eased;
        g.setStroke(Color.rgb(255,255,255,0.45 * (1 - progress())));
        g.setLineWidth(8);
        double r = res * 0.95 * scale();

        g.strokeArc(-r, -r, 2*r, 2*r, 90 - (facing - 75), -sweep, ArcType.OPEN);

        g.rotate(angle);
        g.drawImage(up, -res*scale()/2.0, -res*scale()*1.2, res*scale(), res*scale());
        g.restore();
    }

    protected double pivotX() {
        return entity.getWorldX() - scene.getScreenX() + res/2.0;
    }

    protected double pivotY() {
        return entity.getWorldY() - scene.getScreenY() + res*0.62;
    }

    protected double scale() {
        return 1;
    }

    public void reset(){
        frame = 0;
        hitThisSwing.clear();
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
