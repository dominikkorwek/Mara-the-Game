package CoordinateToDraw.Entities.Moving.NPC;

import CoordinateToDraw.Coordinate;
import CoordinateToDraw.Entities.Entity;
import CoordinateToDraw.Entities.EntityInteract;
import CoordinateToDraw.Entities.Moving.Monsters.Player;
import CoordinateToDraw.Entities.Moving.MovingEntity;
import CoordinateToDraw.Entities.Updatealbe;
import enums.DirectionEnum;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.shape.Rectangle;
import org.example.gra.GameScene;

import java.util.ArrayList;

public abstract class NPC extends MovingEntity implements EntityInteract, Updatealbe {
    protected ArrayList<String> dialogues = new ArrayList<>();
    protected Rectangle interactionRectangle;
    protected double prevClose;

    public NPC(GameScene scene, int TileX, int TileY, Rectangle colision,int speed) {
        super(scene,TileX*res, TileY*res,colision, speed);

        setDialogue();
    }
    protected abstract void setDialogue();

    protected void speak(){
        Player p= scene.getPlayer();
        double howClose =Math.sqrt(Math.pow(p.getWorldX() - worldX,2) + Math.pow(p.getWorldY() - worldY,2));

        if (howClose < prevClose) {
            direction = switch (p.getDirection()) {
                case DirectionEnum.UP -> DirectionEnum.DOWN;
                case DirectionEnum.DOWN -> DirectionEnum.UP;
                case DirectionEnum.LEFT -> DirectionEnum.RIGHT;
                case DirectionEnum.RIGHT -> DirectionEnum.LEFT;
            };
            prevClose = howClose;
        }
        staying = true;
        inArea();
        assert actualImage != null;
    }

    @Override
    protected void toDraw(GraphicsContext g, int ScreenX, int ScreenY) {
        setDirection();
        g.drawImage(actualImage, ScreenX, ScreenY, res, res);
    }

    @Override
    public void update() {
        ArrayList<Coordinate> cor = scene.checkAreaCollision(this);
        if (cor.contains(scene.getPlayer())) {
            speak();
        }
        else prevClose = Double.MAX_VALUE;
    }

    public void handleEntityInteraction(Entity entity){
        if (entity.isColisionWithEntities() && isColisionWithEntities()){
            entity.setColision(true);
            setColision(true);
        }
    }

    protected abstract void inArea();
    public Rectangle getInteract() {
        return interactionRectangle;
    }
}

