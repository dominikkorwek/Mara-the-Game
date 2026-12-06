package CoordinateToDraw.Entities.Moving.NPC;

import CoordinateToDraw.Coordinate;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import org.example.gra.GameScene;

public class RescuedCat extends Coordinate {
    private final Image image;
    private double progress = 0;
    private int tick;

    public RescuedCat(GameScene scene, double TileX, double TileY, int variant) {
        super((int) (TileX * res), (int) (TileY * res), scene, new Rectangle());
        image = setupPNG("Monsters/Kitten" + variant);
        tick = variant * 17;
    }

    public void fade(double p) {
        progress = Math.max(0, Math.min(1, p));
    }

    @Override
    public void draw(GraphicsContext g) {
        tick++;
        double bob = Math.sin(tick * 0.12) * 2;
        double sx = worldX - scene.getScreenX(), sy = worldY - scene.getScreenY() - progress * 40 + bob;
        if (progress > 0) {
            g.setFill(Color.rgb(255, 245, 190, 0.35 * (1 - progress)));
            g.fillOval(sx - 10, sy - 6, res + 20, res + 20);
        }
        g.setGlobalAlpha(1 - progress);
        g.drawImage(image, sx, sy, res, res);
        g.setGlobalAlpha(1.0);
        if (progress > 0) {
            g.setFill(Color.rgb(255, 250, 200, 1 - progress));
            for (int i = 0; i < 5; i++)
                g.fillRect(sx + 6 + i * 8 + Math.sin(tick * 0.2 + i) * 4, sy + 8 + (i * 13 + tick) % 40, 3, 3);
        }
    }
}
