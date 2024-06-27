package CoordinateToDraw.Particles;

import CoordinateToDraw.Coordinate;
import CoordinateToDraw.Entities.Entity;
import CoordinateToDraw.Entities.Updatealbe;
import enums.Resolutions;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import org.example.gra.GameScene;

public class Particle extends Coordinate implements Updatealbe {
    private final Color color;
    private final int size;
    private final double speed;
    private final int MAXInterval;
    private int vx, vy;
    private int interval = 0;

    public Particle(GameScene scene, Color color, Entity ent, int vx, int vy) {
        super(ent.getWorldX() + res/2, ent.getWorldY() + res/2, scene, new Rectangle());
        this.color = color;
        size = res/5;
        speed = 0.5;
        MAXInterval = 15;
        this.vx = vx;
        this.vy = vy;
    }

    public void update(){
        worldX += (int) (vx * speed);
        worldY -= (int) (vy-- * speed);

        if (interval++ > MAXInterval)
            scene.getTrash().add(this);
    }

    @Override
    public void draw(GraphicsContext g) {

        int ScreenX = worldX - scene.getScreenX();
        int ScreenY = worldY - scene.getScreenY();

        if (worldX >= scene.getScreenX() - res &&
                worldX <= scene.getScreenX() + Resolutions.Width.getValue() &&
                worldY>= scene.getScreenY() - res&&
                worldY <= scene.getScreenY() + Resolutions.Height.getValue()) {
            g.setFill(color);
            g.fillRect(ScreenX,ScreenY,size,size);
        }

    }
}
