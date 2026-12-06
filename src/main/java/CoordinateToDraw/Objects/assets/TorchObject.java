package CoordinateToDraw.Objects.assets;

import CoordinateToDraw.Entities.Entity;
import CoordinateToDraw.Objects.DefaultObject;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import org.example.gra.GameScene;

public class TorchObject extends DefaultObject {
    private int tick;

    public TorchObject(int TileX, int TileY, GameScene scene) {
        super(TileX, TileY, scene, setupGIF("Objects/torch"), new Rectangle(0, 0, res, res));
        tick = (TileX * 7 + TileY * 13) % 60;
    }

    @Override
    public void draw(GraphicsContext g) {
        int sx = worldX - scene.getScreenX(), sy = worldY - scene.getScreenY();
        if (sx < -res * 3 || sy < -res * 3 || sx > 960 + res * 2 || sy > 576 + res * 2)
            return;
        tick++;
        double pulse = 0.5 + 0.5 * Math.sin(tick * 0.17) * Math.cos(tick * 0.05);
        g.setFill(Color.rgb(255, 150, 40, 0.07 + 0.04 * pulse));
        g.fillOval(sx - res * 1.4, sy - res * 1.2, res * 3.8, res * 3.4);
        g.setFill(Color.rgb(255, 190, 80, 0.10 + 0.05 * pulse));
        g.fillOval(sx - res * 0.5, sy - res * 0.4, res * 2.0, res * 1.8);
        g.drawImage(image, sx, sy, res, res);
    }

    @Override
    public void handleObjectInteraction(Entity entity) {
    }
}
