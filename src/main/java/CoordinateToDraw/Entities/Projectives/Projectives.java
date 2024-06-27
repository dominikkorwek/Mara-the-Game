package CoordinateToDraw.Entities.Projectives;

import CoordinateToDraw.Entities.*;
import CoordinateToDraw.Entities.Moving.Monsters.Monster;
import CoordinateToDraw.Weapons.Weapon;
import StatusEffect.DefaultEffect;
import enums.DirectionEnum;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.shape.Rectangle;
import org.example.gra.GameScene;

import java.util.ArrayList;

public abstract class Projectives extends Entity implements EntityInteract, ProjectiveInteract, WeaponInteract, Updatealbe {
    protected String name;
    protected int damage;
    public  int manaUsage;
    protected Entity user;
    protected int timeToVanish;

    public Projectives(Entity user, GameScene scene, Rectangle colision, int dmg,int timeToVanish,int speed, int manaUsage) {
        super( scene, user.getWorldX(), user.getWorldY(),colision,speed);
        damage = dmg;
        this.timeToVanish = timeToVanish;
        staying = false;
        this.manaUsage = manaUsage;
        this.user = user;
        scene.getCoordinates().add(this);
        direction = user.getDirection();

        actualImage = switch (user.getDirection()){
            case UP -> up;
            case DOWN -> down;
            case LEFT -> left;
            case RIGHT -> right;
        };
    }

    public void update(){
        if (timeToVanish-- <=0){
            scene.getTrash().add(this);
        }

        switch (direction){
            case DirectionEnum.DOWN -> worldY += speed;
            case DirectionEnum.UP -> worldY -= speed;
            case DirectionEnum.LEFT -> worldX -= speed;
            case DirectionEnum.RIGHT -> worldX += speed;
        }

        scene.checkProcjectiveCollision(this);
    }

    @Override
    protected void toDraw(GraphicsContext g, int ScreenX, int ScreenY) {
        g.drawImage(actualImage,ScreenX,ScreenY,res,res);
    }

    @Override
    public void handleWeaponInteraction(Weapon weapon) {
        scene.delete(this);
        timeToVanish = 0;
    }

    @Override
    public void handleEntityInteraction(Entity entity) {
        if (entity == user ||( entity instanceof Monster && ((Monster) entity).getHealth()<=0))
            return;

        scene.delete(this);
        timeToVanish = 0;
    }

    public int getDamage() {
        return damage;
    }
    public ArrayList<DefaultEffect> getEffects(){
        return new ArrayList<>();
    }

    public abstract void uponHit(Entity entity);

    @Override
    public void handleProjectiveInteraction(Projectives projectives) {
        scene.delete(this);
        timeToVanish = 0;
    }
}
